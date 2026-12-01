package pe.edu.rutautp.android.domain.routing

data class RouteRequest(val origin: String, val destination: String)
data class RouteOption(val id: String, val title: String, val durationMinutes: Int, val distanceMeters: Int)

interface RouteRepository {
    suspend fun plan(request: RouteRequest): List<RouteOption>
}

/** Android consumes shared decisions through UniFFI while keeping platform routing outside Rust. */
fun interface WalkingRecommendationPolicy {
    fun shouldRecommendWalking(distanceMeters: Double): Boolean
}
