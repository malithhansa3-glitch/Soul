package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "malithhansa3@gmail.com"

enum class PaymentMethod(val wireValue: String) {
    EZ_CASH("EZ_CASH"),
    BANK_TRANSFER("BANK_TRANSFER");

    companion object {
        fun fromWire(raw: String): PaymentMethod =
            entries.firstOrNull { it.wireValue == raw } ?: EZ_CASH
    }
}

enum class OrderStatus(val wireValue: String) {
    PENDING_VERIFICATION("PENDING_VERIFICATION"),
    PROCESSING("PROCESSING"),
    APPROVED("APPROVED"),
    COMPLETED("COMPLETED"),
    REJECTED("REJECTED");

    companion object {
        fun fromWire(raw: String): OrderStatus =
            entries.firstOrNull { it.wireValue == raw } ?: PENDING_VERIFICATION
    }
}

@Keep
@IgnoreExtraProperties
data class MembershipPackage(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameSi: String = "",
    val priceLkr: Long = 0L,
    val descriptionEn: String = "",
    val descriptionSi: String = "",
    val badgeEn: String = "",
    val badgeSi: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StoreConfig(
    @DocumentId val id: String = "",
    val whatsappNumber: String = "94770000000",
    val ezCashNumber: String = "0770000000",
    val ezCashName: String = "Soul Top Up Store",
    val bankName: String = "Commercial Bank of Ceylon",
    val bankBranch: String = "Colombo Main",
    val bankAccountNumber: String = "8001234567",
    val bankAccountHolder: String = "Soul Top Up Store",
    val instructionsEn: String = "Pay the exact LKR amount using eZ Cash or Bank Transfer. Upload a clear receipt screenshot and tap Send Order to WhatsApp.",
    val instructionsSi: String = "eZ Cash හෝ බැංකු හුවමාරුව මගින් නිවැරදි LKR මුදල ගෙවන්න. රිසිට්පත උඩුගත කර WhatsApp වෙත ඇණවුම යවන්න.",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TopUpOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerEmail: String = "",
    val orderRef: String = "",
    val playerUid: String = "",
    val playerName: String = "",
    val whatsappNumber: String = "",
    val packageId: String = "",
    val packageNameEn: String = "",
    val packageNameSi: String = "",
    val amountLkr: Long = 0L,
    val paymentMethod: String = PaymentMethod.EZ_CASH.wireValue,
    val paymentRef: String = "",
    val hasReceipt: Boolean = false,
    val status: String = OrderStatus.PENDING_VERIFICATION.wireValue,
    val paymentVerified: Boolean = false,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: OrderStatus get() = OrderStatus.fromWire(status)
    val paymentMethodEnum: PaymentMethod get() = PaymentMethod.fromWire(paymentMethod)
}

@Keep
@IgnoreExtraProperties
data class OrderReceipt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderId: String = "",
    val imageBase64: String = "",
    val mimeType: String = "image/jpeg",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

object DefaultCatalog {
    val packages: List<MembershipPackage> = listOf(
        MembershipPackage(
            id = "weekly_lite",
            nameEn = "Weekly Lite",
            nameSi = "සතිපතා ලයිට්",
            priceLkr = 130L,
            descriptionEn = "7-day starter membership • Great daily diamond boost",
            descriptionSi = "දින 7 ආරම්භක සාමාජිකත්වය • දෛනික දියමන්ති වාසි",
            badgeEn = "STARTER",
            badgeSi = "ආරම්භක",
            sortOrder = 1L,
            active = true,
        ),
        MembershipPackage(
            id = "weekly",
            nameEn = "Weekly",
            nameSi = "සතිපතා",
            priceLkr = 570L,
            descriptionEn = "7-day full membership • Most popular among Sri Lankan squads",
            descriptionSi = "දින 7 පූර්ණ සාමාජිකත්වය • ජනප්‍රියම පැකේජය",
            badgeEn = "MOST POPULAR",
            badgeSi = "ජනප්‍රියම",
            sortOrder = 2L,
            active = true,
        ),
        MembershipPackage(
            id = "monthly",
            nameEn = "Monthly",
            nameSi = "මාසික",
            priceLkr = 2800L,
            descriptionEn = "30-day VIP membership • Maximum diamonds & exclusive rewards",
            descriptionSi = "දින 30 VIP සාමාජිකත්වය • උපරිම දියමන්ති සහ ත්‍යාග",
            badgeEn = "BEST VALUE",
            badgeSi = "හොඳම වටිනාකම",
            sortOrder = 3L,
            active = true,
        ),
    )

    val storeConfig: StoreConfig = StoreConfig(
        id = "store",
        whatsappNumber = "94770000000",
        ezCashNumber = "0770000000",
        ezCashName = "Soul Top Up Store",
        bankName = "Commercial Bank of Ceylon",
        bankBranch = "Colombo Main",
        bankAccountNumber = "8001234567",
        bankAccountHolder = "Soul Top Up Store",
        instructionsEn = "Transfer the exact LKR amount via eZ Cash or Bank Transfer. Keep your reference ID, upload the receipt screenshot below, and send the order to our WhatsApp.",
        instructionsSi = "eZ Cash හෝ බැංකු හුවමාරුව මගින් නිවැරදි LKR මුදල ගෙවන්න. යොමු අංකය සටහන් කර, රිසිට්පත උඩුගත කර WhatsApp වෙත ඇණවුම යවන්න.",
    )
}
