use rutautp_core::{
    DetectedMotionActivity, PassengerDetectionEngine, PassengerDetectionSample,
    PassengerDetectionState,
};

const NOW: f64 = 1_000.0;
fn engine() -> std::sync::Arc<PassengerDetectionEngine> {
    PassengerDetectionEngine::new(None)
}
fn sample(activity: DetectedMotionActivity, timestamp: f64) -> PassengerDetectionSample {
    PassengerDetectionSample {
        timestamp,
        speed: if activity == DetectedMotionActivity::Automotive {
            10.0
        } else {
            1.2
        },
        horizontal_accuracy: 5.0,
        distance_to_route: 10.0,
        heading_difference: 20.0,
        distance_to_nearest_stop: 15.0,
        motion_activity: activity,
    }
}
fn vehicle(t: f64) -> PassengerDetectionSample {
    sample(DetectedMotionActivity::Automotive, t)
}
fn process(
    e: &PassengerDetectionEngine,
    s: PassengerDetectionSample,
    route: Option<&str>,
) -> rutautp_core::PassengerDetectionDecision {
    e.process(s, route.map(str::to_owned), NOW)
}

#[test]
fn three_vehicle_samples_confirm_boarding_and_allow_publication() {
    let e = engine();
    process(&e, vehicle(998.0), None);
    process(&e, vehicle(999.0), None);
    let r = process(&e, vehicle(1000.0), None);
    assert_eq!(r.state, PassengerDetectionState::Onboard);
    assert!(r.should_publish);
    assert!(r.did_confirm_boarding);
    assert!(!r.did_confirm_alighting);
}
#[test]
fn changing_candidate_route_restarts_boarding_evidence() {
    let e = engine();
    process(&e, vehicle(998.0), Some("a"));
    process(&e, vehicle(999.0), Some("a"));
    assert!(!process(&e, vehicle(1000.0), Some("b")).did_confirm_boarding);
    process(&e, vehicle(1001.0), Some("b"));
    assert!(process(&e, vehicle(1002.0), Some("b")).did_confirm_boarding);
}
#[test]
fn duplicate_and_out_of_order_samples_do_not_add_evidence() {
    let e = engine();
    process(&e, vehicle(998.0), None);
    assert!(!process(&e, vehicle(998.0), None).should_publish);
    assert!(!process(&e, vehicle(997.0), None).did_confirm_boarding);
    assert!(!process(&e, vehicle(999.0), None).did_confirm_boarding);
    assert!(process(&e, vehicle(1000.0), None).did_confirm_boarding);
}
#[test]
fn four_walking_samples_confirm_alighting() {
    let e = engine();
    for t in [998.0, 999.0, 1000.0] {
        process(&e, vehicle(t), None);
    }
    let mut r = None;
    for t in [1001.0, 1002.0, 1003.0, 1004.0] {
        r = Some(process(
            &e,
            sample(DetectedMotionActivity::Walking, t),
            None,
        ));
    }
    let r = r.unwrap();
    assert_eq!(r.state, PassengerDetectionState::Idle);
    assert!(r.did_confirm_alighting);
    assert!(!r.should_publish);
}
#[test]
fn stale_future_and_non_finite_samples_are_ignored() {
    let e = engine();
    process(&e, vehicle(998.0), None);
    for t in [NOW - 46.0, NOW + 11.0, f64::NAN, f64::INFINITY] {
        let r = process(&e, vehicle(t), None);
        assert_eq!(r.state, PassengerDetectionState::BoardingCandidate);
        assert!(!r.should_publish);
    }
    assert!(!process(&e, vehicle(999.0), None).did_confirm_boarding);
    assert!(process(&e, vehicle(1000.0), None).did_confirm_boarding);
}
#[test]
fn inaccurate_location_breaks_boarding_sequence() {
    let e = engine();
    process(&e, vehicle(998.0), None);
    process(&e, vehicle(999.0), None);
    let mut bad = vehicle(1000.0);
    bad.horizontal_accuracy = 120.0;
    assert_eq!(process(&e, bad, None).state, PassengerDetectionState::Idle);
    process(&e, vehicle(1001.0), None);
    process(&e, vehicle(1002.0), None);
    assert!(process(&e, vehicle(1003.0), None).did_confirm_boarding);
}
