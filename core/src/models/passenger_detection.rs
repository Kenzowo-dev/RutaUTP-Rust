//! Detección determinista de abordaje y descenso a partir de muestras nativas.
//!
//! Core Location y Core Motion producen las muestras en Swift; este módulo
//! aplica las reglas de dominio sin acceder a sensores ni publicar por MQTT.

#[derive(Clone, Copy, Debug, Eq, PartialEq, uniffi::Enum)]
pub enum PassengerDetectionState {
    Idle,
    ApproachingStop,
    BoardingCandidate,
    Onboard,
    AlightingCandidate,
}

#[derive(Clone, Copy, Debug, Eq, PartialEq, uniffi::Enum)]
pub enum DetectedMotionActivity {
    Stationary,
    Walking,
    Running,
    Automotive,
    Cycling,
    Unknown,
}

#[derive(Clone, Copy, Debug, uniffi::Record)]
pub struct PassengerDetectionSample {
    pub timestamp: f64,
    pub speed: f64,
    pub horizontal_accuracy: f64,
    pub distance_to_route: f64,
    pub heading_difference: f64,
    pub distance_to_nearest_stop: f64,
    pub motion_activity: DetectedMotionActivity,
}

#[derive(Clone, Copy, Debug, Eq, PartialEq, uniffi::Record)]
pub struct PassengerDetectionDecision {
    pub state: PassengerDetectionState,
    pub should_publish: bool,
    pub did_confirm_boarding: bool,
    pub did_confirm_alighting: bool,
}

#[derive(Clone, Copy, Debug, uniffi::Record)]
pub struct PassengerDetectionThresholds {
    pub maximum_accuracy: f64,
    pub maximum_distance_to_route: f64,
    pub maximum_heading_difference: f64,
    pub maximum_distance_to_stop: f64,
    pub minimum_vehicle_speed: f64,
    pub maximum_vehicle_speed: f64,
    pub boarding_evidence_required: u32,
    pub alighting_evidence_required: u32,
    pub maximum_evidence_interval: f64,
    pub maximum_sample_age: f64,
    pub maximum_future_skew: f64,
}

impl Default for PassengerDetectionThresholds {
    fn default() -> Self {
        Self {
            maximum_accuracy: 50.0,
            maximum_distance_to_route: 40.0,
            maximum_heading_difference: 45.0,
            maximum_distance_to_stop: 80.0,
            minimum_vehicle_speed: 4.0,
            maximum_vehicle_speed: 30.0,
            boarding_evidence_required: 3,
            alighting_evidence_required: 4,
            maximum_evidence_interval: 30.0,
            maximum_sample_age: 45.0,
            maximum_future_skew: 10.0,
        }
    }
}
