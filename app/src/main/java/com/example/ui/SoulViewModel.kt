package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultCatalog
import com.example.data.MembershipPackage
import com.example.data.OrderReceipt
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.StoreConfig
import com.example.data.StoreRepository
import com.example.data.TopUpOrder
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SoulViewModel(
    private val repository: StoreRepository,
    val currentUserId: String,
    val currentUserEmail: String,
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    private val _orderError = MutableStateFlow<String?>(null)
    val orderError: StateFlow<String?> = _orderError.asStateFlow()

    private val _adminBusy = MutableStateFlow(false)
    val adminBusy: StateFlow<Boolean> = _adminBusy.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _receiptModalState = MutableStateFlow<UiState<OrderReceipt?>?>(null)
    val receiptModalState: StateFlow<UiState<OrderReceipt?>?> = _receiptModalState.asStateFlow()

    val packagesState: StateFlow<UiState<List<MembershipPackage>>> = repository.observePackages()
        .map<List<MembershipPackage>, UiState<List<MembershipPackage>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing packages", rootError)
            emit(UiState.Success(DefaultCatalog.packages))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Success(DefaultCatalog.packages),
        )

    val storeConfigState: StateFlow<StoreConfig> = repository.observeStoreConfig()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing store config", firestoreError ?: error)
            emit(DefaultCatalog.storeConfig)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = DefaultCatalog.storeConfig,
        )

    val myOrdersState: StateFlow<UiState<List<TopUpOrder>>> = repository.observeMyOrders(currentUserId)
        .map<List<TopUpOrder>, UiState<List<TopUpOrder>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing my orders", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load orders"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val adminOrdersState: StateFlow<UiState<List<TopUpOrder>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeAllOrders()
                    .map<List<TopUpOrder>, UiState<List<TopUpOrder>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing admin orders", rootError)
                        emit(UiState.Error(rootError.localizedMessage ?: "Failed to load all orders"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    init {
        refreshAdminRole()
    }

    fun refreshAdminRole() {
        viewModelScope.launch {
            val admin = repository.checkIsAdmin()
            _isAdmin.value = admin
            if (admin) {
                // Ensure default LKR packages and payment config exist on first admin launch
                repository.seedDefaultsIfMissing()
            }
        }
    }

    fun submitOrder(
        orderRef: String,
        selectedPackage: MembershipPackage,
        playerUid: String,
        playerName: String,
        whatsappNumber: String,
        paymentMethod: PaymentMethod,
        paymentRef: String,
        receiptBase64: String?,
        receiptMimeType: String?,
        onSuccess: (TopUpOrder) -> Unit,
    ) {
        if (_isSubmittingOrder.value) return
        _isSubmittingOrder.value = true
        _orderError.value = null
        viewModelScope.launch {
            val result = repository.createOrder(
                orderRef = orderRef,
                selectedPackage = selectedPackage,
                playerUid = playerUid,
                playerName = playerName,
                whatsappNumber = whatsappNumber,
                paymentMethod = paymentMethod,
                paymentRef = paymentRef,
                receiptBase64 = receiptBase64,
                receiptMimeType = receiptMimeType,
            )
            _isSubmittingOrder.value = false
            result.fold(
                onSuccess = { order -> onSuccess(order) },
                onFailure = { error ->
                    _orderError.value = error.localizedMessage ?: "Could not submit order. Please try again."
                },
            )
        }
    }

    fun clearOrderError() {
        _orderError.value = null
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun openReceipt(orderId: String) {
        _receiptModalState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.getReceipt(orderId)
            result.fold(
                onSuccess = { receipt -> _receiptModalState.value = UiState.Success(receipt) },
                onFailure = { err ->
                    _receiptModalState.value = UiState.Error(err.localizedMessage ?: "Failed to load receipt")
                },
            )
        }
    }

    fun dismissReceipt() {
        _receiptModalState.value = null
    }

    fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        paymentVerified: Boolean,
        adminNote: String? = null,
        successMsg: String,
    ) {
        if (_adminBusy.value) return
        _adminBusy.value = true
        viewModelScope.launch {
            val result = repository.updateOrderStatus(orderId, newStatus, paymentVerified, adminNote)
            _adminBusy.value = false
            result.fold(
                onSuccess = { _toastMessage.value = successMsg },
                onFailure = { _toastMessage.value = it.localizedMessage ?: "Update failed" },
            )
        }
    }

    fun savePackage(pkg: MembershipPackage, successMsg: String) {
        if (_adminBusy.value) return
        _adminBusy.value = true
        viewModelScope.launch {
            val result = repository.savePackage(pkg)
            _adminBusy.value = false
            result.fold(
                onSuccess = { _toastMessage.value = successMsg },
                onFailure = { _toastMessage.value = it.localizedMessage ?: "Failed to save package" },
            )
        }
    }

    fun saveStoreConfig(config: StoreConfig, successMsg: String) {
        if (_adminBusy.value) return
        _adminBusy.value = true
        viewModelScope.launch {
            val result = repository.saveStoreConfig(config)
            _adminBusy.value = false
            result.fold(
                onSuccess = { _toastMessage.value = successMsg },
                onFailure = { _toastMessage.value = it.localizedMessage ?: "Failed to save settings" },
            )
        }
    }

    fun seedDefaults(successMsg: String) {
        if (_adminBusy.value) return
        _adminBusy.value = true
        viewModelScope.launch {
            val result = repository.seedDefaultsIfMissing()
            _adminBusy.value = false
            result.fold(
                onSuccess = { _toastMessage.value = successMsg },
                onFailure = { _toastMessage.value = it.localizedMessage ?: "Failed to initialize defaults" },
            )
        }
    }

    companion object {
        private const val TAG = "SoulViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
