package pe.edu.rutautp.android.domain.location

import kotlinx.coroutines.flow.Flow

data class UserLocation(val latitude: Double, val longitude: Double, val accuracyMeters: Float)

/** Platform port: implement with Android location services behind runtime permission checks. */
interface LocationProvider {
    fun observeLocation(): Flow<UserLocation>
    suspend fun currentLocation(): UserLocation?
}
