package pe.edu.rutautp.android.domain.saved

data class SavedPlace(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
)

/** Storage contract; an Android persistence implementation will own migrations and backup policy. */
interface SavedPlaceRepository {
    suspend fun getSavedPlaces(): List<SavedPlace>
    suspend fun save(place: SavedPlace)
    suspend fun remove(id: String)
}
