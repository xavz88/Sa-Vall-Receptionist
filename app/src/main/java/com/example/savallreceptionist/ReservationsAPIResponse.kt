import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ApiResponse(
    val success: Boolean,
    val data: List<Reservation>,
    val count: Int,
    val total: Int
)

@JsonClass(generateAdapter = true)
data class Reservation(
    @Json(name = "propertyID") val propertyId: String,
    @Json(name = "reservationID") val reservationId: String,
    val dateCreated: String,
    val dateModified: String,
    val status: String,
    @Json(name = "guestID") val guestId: String,
    val profileID: String?,
    val guestName: String,
    val startDate: String,
    val endDate: String,
    val adults: String,
    val children: String,
    val balance: Float,
    val sourceID: String?,
    val sourceName: String?,
    val thirdPartyIdentifier: String?,
    val allotmentBlockCode: String?,
    val origin: String?,
    val guestList: Map<String, Guest>
)

@JsonClass(generateAdapter = true)
data class Guest(
    val guestName: String,
    val guestFirstName: String,
    val guestLastName: String,
    val guestGender: String?,
    val guestEmail: String?,
    val guestPhone: String?,
    val guestCellPhone: String?,
    val guestAddress: String?,
    val guestAddress2: String?,
    val guestCity: String?,
    val guestState: String?,
    val guestCountry: String?,
    val guestZip: String?,
    val guestBirthdate: String?,
    val guestDocumentType: String?,
    val guestDocumentNumber: String?,
    val guestDocumentIssueDate: String?,
    val guestDocumentIssuingCountry: String?,
    val guestDocumentExpirationDate: String?,
    val taxID: String?,
    val companyTaxID: String?,
    val companyName: String?,
    val subReservationID: String?,
    val startDate: String?,
    val endDate: String?,
    val assignedRoom: Boolean,
    val isAnonymized: Boolean,
    val rooms: List<Room>,
    val roomID: String?,
    val roomName: String?,
    val roomTypeName: String?,
    val isMainGuest: Boolean
)

@JsonClass(generateAdapter = true)
data class Room(
    @Json(name = "roomID") val roomId: String,
    val roomName: String,
    val roomTypeName: String,
    val roomCheckIn: String,
    val roomCheckOut: String,
    val roomTypeID: Int,
    val roomTypeNameShort: String?,
    val rateID: Int,
    val ratePlanName: String?,
    val roomStatus: String,
    val subReservationID: String?
)
