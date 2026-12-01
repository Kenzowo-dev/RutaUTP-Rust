//! Núcleo de negocio compartido de RutaUTP.
//!
//! Las reglas neutrales de plataforma se exponen a Swift y Kotlin mediante UniFFI.

uniffi::setup_scaffolding!();

pub mod errors;
pub mod models;
pub mod repositories;
pub mod routing;
pub mod services;
pub mod utils;

#[uniffi::export]
pub fn core_version() -> String {
    env!("CARGO_PKG_VERSION").to_owned()
}

pub use models::{
    DetectedMotionActivity, PassengerDetectionDecision, PassengerDetectionSample,
    PassengerDetectionState, PassengerDetectionThresholds,
};
pub use routing::should_recommend_walking;
pub use services::PassengerDetectionEngine;
