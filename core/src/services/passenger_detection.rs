use std::sync::{Arc, Mutex};

use crate::models::{
    DetectedMotionActivity, PassengerDetectionDecision, PassengerDetectionSample,
    PassengerDetectionState, PassengerDetectionThresholds,
};

#[derive(Clone, Debug)]
struct EngineState {
    state: PassengerDetectionState,
    boarding_evidence_count: u32,
    alighting_evidence_count: u32,
    last_processed_timestamp: Option<f64>,
    evidence_route_id: Option<String>,
}

impl Default for EngineState {
    fn default() -> Self {
        Self {
            state: PassengerDetectionState::Idle,
            boarding_evidence_count: 0,
            alighting_evidence_count: 0,
            last_processed_timestamp: None,
            evidence_route_id: None,
        }
    }
}

/// Instancia independiente por sesión de detección.
#[derive(uniffi::Object)]
pub struct PassengerDetectionEngine {
    thresholds: PassengerDetectionThresholds,
    inner: Mutex<EngineState>,
}

#[uniffi::export]
impl PassengerDetectionEngine {
    #[uniffi::constructor]
    pub fn new(thresholds: Option<PassengerDetectionThresholds>) -> Arc<Self> {
        Arc::new(Self {
            thresholds: thresholds.unwrap_or_default(),
            inner: Mutex::new(EngineState::default()),
        })
    }

    /// Procesa una muestra; `now` es la hora Unix del llamador para que el
    /// resultado sea reproducible entre Swift, Kotlin y las pruebas.
    pub fn process(
        &self,
        sample: PassengerDetectionSample,
        route_id: Option<String>,
        now: f64,
    ) -> PassengerDetectionDecision {
        let mut state = self.inner.lock().unwrap_or_else(|error| error.into_inner());
        self.process_locked(&mut state, sample, route_id.as_deref(), now)
    }

    pub fn state(&self) -> PassengerDetectionState {
        self.inner
            .lock()
            .unwrap_or_else(|error| error.into_inner())
            .state
    }

    /// Copia la evidencia en una instancia que puede evolucionar por separado.
    pub fn duplicate(&self) -> Arc<Self> {
        let state = self.inner.lock().unwrap_or_else(|error| error.into_inner());
        Arc::new(Self {
            thresholds: self.thresholds,
            inner: Mutex::new(state.clone()),
        })
    }

    pub fn reset(&self) {
        *self.inner.lock().unwrap_or_else(|error| error.into_inner()) = EngineState::default();
    }
}

impl PassengerDetectionEngine {
    fn process_locked(
        &self,
        engine: &mut EngineState,
        sample: PassengerDetectionSample,
        route_id: Option<&str>,
        now: f64,
    ) -> PassengerDetectionDecision {
        if !sample.timestamp.is_finite() {
            return decision(engine.state, false, false, false);
        }
        if engine
            .last_processed_timestamp
            .is_some_and(|last| sample.timestamp <= last)
        {
            return decision(engine.state, false, false, false);
        }

        let thresholds = self.thresholds;
        if !now.is_finite()
            || now - sample.timestamp > thresholds.maximum_sample_age
            || sample.timestamp - now > thresholds.maximum_future_skew
        {
            return decision(engine.state, false, false, false);
        }

        if engine
            .last_processed_timestamp
            .is_some_and(|last| sample.timestamp - last > thresholds.maximum_evidence_interval)
        {
            discard_candidate_evidence(engine);
        }
        engine.last_processed_timestamp = Some(sample.timestamp);

        if !sample.horizontal_accuracy.is_finite()
            || sample.horizontal_accuracy < 0.0
            || sample.horizontal_accuracy > thresholds.maximum_accuracy
        {
            discard_candidate_evidence(engine);
            return decision(engine.state, false, false, false);
        }

        let near_route = sample.distance_to_route <= thresholds.maximum_distance_to_route;
        let heading_aligned = sample.heading_difference <= thresholds.maximum_heading_difference;
        let near_stop = sample.distance_to_nearest_stop <= thresholds.maximum_distance_to_stop;
        let vehicle_speed = sample.speed >= thresholds.minimum_vehicle_speed
            && sample.speed <= thresholds.maximum_vehicle_speed;
        let compatible_vehicle_activity = matches!(
            sample.motion_activity,
            DetectedMotionActivity::Automotive | DetectedMotionActivity::Unknown
        );
        let vehicle_evidence =
            near_route && heading_aligned && vehicle_speed && compatible_vehicle_activity;
        let walking_evidence = matches!(
            sample.motion_activity,
            DetectedMotionActivity::Walking | DetectedMotionActivity::Running
        );
        let approaching_stop = near_stop
            && matches!(
                sample.motion_activity,
                DetectedMotionActivity::Walking | DetectedMotionActivity::Stationary
            );

        let mut confirmed_boarding = false;
        let mut confirmed_alighting = false;

        match engine.state {
            PassengerDetectionState::Idle => {
                if vehicle_evidence {
                    engine.boarding_evidence_count = 1;
                    engine.evidence_route_id = route_id.map(str::to_owned);
                    engine.state = PassengerDetectionState::BoardingCandidate;
                } else if approaching_stop {
                    engine.state = PassengerDetectionState::ApproachingStop;
                }
            }
            PassengerDetectionState::ApproachingStop => {
                if vehicle_evidence {
                    engine.boarding_evidence_count = 1;
                    engine.evidence_route_id = route_id.map(str::to_owned);
                    engine.state = PassengerDetectionState::BoardingCandidate;
                } else if !near_stop {
                    engine.state = PassengerDetectionState::Idle;
                }
            }
            PassengerDetectionState::BoardingCandidate => {
                if vehicle_evidence {
                    if engine.evidence_route_id.as_deref() == route_id {
                        engine.boarding_evidence_count += 1;
                    } else {
                        engine.boarding_evidence_count = 1;
                        engine.evidence_route_id = route_id.map(str::to_owned);
                    }
                    if engine.boarding_evidence_count >= thresholds.boarding_evidence_required {
                        engine.state = PassengerDetectionState::Onboard;
                        engine.boarding_evidence_count = 0;
                        engine.evidence_route_id = None;
                        confirmed_boarding = true;
                    }
                } else {
                    engine.boarding_evidence_count = 0;
                    engine.evidence_route_id = None;
                    engine.state = if approaching_stop {
                        PassengerDetectionState::ApproachingStop
                    } else {
                        PassengerDetectionState::Idle
                    };
                }
            }
            PassengerDetectionState::Onboard => {
                if walking_evidence {
                    engine.alighting_evidence_count = 1;
                    engine.state = PassengerDetectionState::AlightingCandidate;
                }
            }
            PassengerDetectionState::AlightingCandidate => {
                if vehicle_evidence {
                    engine.alighting_evidence_count = 0;
                    engine.state = PassengerDetectionState::Onboard;
                } else if walking_evidence {
                    engine.alighting_evidence_count += 1;
                    if engine.alighting_evidence_count >= thresholds.alighting_evidence_required {
                        engine.state = PassengerDetectionState::Idle;
                        engine.alighting_evidence_count = 0;
                        confirmed_alighting = true;
                    }
                } else {
                    engine.alighting_evidence_count = 0;
                    engine.state = PassengerDetectionState::Onboard;
                }
            }
        }

        decision(
            engine.state,
            engine.state == PassengerDetectionState::Onboard,
            confirmed_boarding,
            confirmed_alighting,
        )
    }
}

fn discard_candidate_evidence(engine: &mut EngineState) {
    engine.boarding_evidence_count = 0;
    engine.alighting_evidence_count = 0;
    engine.evidence_route_id = None;
    if engine.state == PassengerDetectionState::BoardingCandidate {
        engine.state = PassengerDetectionState::Idle;
    }
}

fn decision(
    state: PassengerDetectionState,
    should_publish: bool,
    did_confirm_boarding: bool,
    did_confirm_alighting: bool,
) -> PassengerDetectionDecision {
    PassengerDetectionDecision {
        state,
        should_publish,
        did_confirm_boarding,
        did_confirm_alighting,
    }
}
