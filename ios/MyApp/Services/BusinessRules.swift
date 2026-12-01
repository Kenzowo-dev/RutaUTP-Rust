import Foundation

/// Adaptador de reglas neutrales implementadas en el core Rust.
enum BusinessRules {
    static func convieneCaminar(distanceMeters: Double) -> Bool {
        shouldRecommendWalking(distanceMeters: distanceMeters)
    }
}
