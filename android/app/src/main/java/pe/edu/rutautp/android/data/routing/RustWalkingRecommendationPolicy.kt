package pe.edu.rutautp.android.data.routing

import pe.edu.rutautp.android.domain.routing.WalkingRecommendationPolicy
import uniffi.rutautp_core.shouldRecommendWalking as rustShouldRecommendWalking

class RustWalkingRecommendationPolicy : WalkingRecommendationPolicy {
    override fun shouldRecommendWalking(distanceMeters: Double): Boolean =
        rustShouldRecommendWalking(distanceMeters)
}
