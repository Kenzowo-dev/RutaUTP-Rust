import Foundation

/// Mantiene la API Swift existente y convierte sus modelos al core UniFFI.
/// Core Location, Core Motion y la publicación MQTT siguen fuera de Rust.
struct PassengerDetectionEngine {

    private let rustEngine: RustPassengerDetectionEngine
    private let now: () -> TimeInterval

    var state: PassengerDetectionState {
        switch rustEngine.state() {
        case .idle: .idle
        case .approachingStop: .approachingStop
        case .boardingCandidate: .boardingCandidate
        case .onboard: .onboard
        case .alightingCandidate: .alightingCandidate
        }
    }

    init(
        thresholds: PassengerDetectionThresholds = .default,
        now: @escaping () -> TimeInterval = { Date().timeIntervalSince1970 }
    ) {
        self.now = now
        let rustThresholds = RustPassengerDetectionThresholds(
            maximumAccuracy: thresholds.maximumAccuracy,
            maximumDistanceToRoute: thresholds.maximumDistanceToRoute,
            maximumHeadingDifference: thresholds.maximumHeadingDifference,
            maximumDistanceToStop: thresholds.maximumDistanceToStop,
            minimumVehicleSpeed: thresholds.minimumVehicleSpeed,
            maximumVehicleSpeed: thresholds.maximumVehicleSpeed,
            boardingEvidenceRequired: UInt32(max(0, thresholds.boardingEvidenceRequired)),
            alightingEvidenceRequired: UInt32(max(0, thresholds.alightingEvidenceRequired)),
            maximumEvidenceInterval: thresholds.maximumEvidenceInterval,
            maximumSampleAge: thresholds.maximumSampleAge,
            maximumFutureSkew: thresholds.maximumFutureSkew
        )
        rustEngine = RustPassengerDetectionEngine(thresholds: rustThresholds)
    }

    mutating func process(
        _ sample: PassengerDetectionSample,
        routeID: String? = nil
    ) -> PassengerDetectionDecision {
        let rustSample = RustPassengerDetectionSample(
            timestamp: sample.timestamp,
            speed: sample.speed,
            horizontalAccuracy: sample.horizontalAccuracy,
            distanceToRoute: sample.distanceToRoute,
            headingDifference: sample.headingDifference,
            distanceToNearestStop: sample.distanceToNearestStop,
            motionActivity: rustActivity(sample.motionActivity)
        )
        let decision = rustEngine.process(sample: rustSample, routeId: routeID, now: now())
        return PassengerDetectionDecision(
            state: swiftState(decision.state),
            shouldPublish: decision.shouldPublish,
            didConfirmBoarding: decision.didConfirmBoarding,
            didConfirmAlighting: decision.didConfirmAlighting
        )
    }

    mutating func reset() {
        rustEngine.reset()
    }

    private func rustActivity(_ activity: DetectedMotionActivity) -> RustDetectedMotionActivity {
        switch activity {
        case .stationary: .stationary
        case .walking: .walking
        case .running: .running
        case .automotive: .automotive
        case .cycling: .cycling
        case .unknown: .unknown
        }
    }

    private func swiftState(_ state: RustPassengerDetectionState) -> PassengerDetectionState {
        switch state {
        case .idle: .idle
        case .approachingStop: .approachingStop
        case .boardingCandidate: .boardingCandidate
        case .onboard: .onboard
        case .alightingCandidate: .alightingCandidate
        }
    }
}
