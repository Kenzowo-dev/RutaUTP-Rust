//! Reglas de selección de transporte compartidas entre plataformas.

/// Indica cuándo la distancia directa hace preferible caminar al transporte.
/// Distancias negativas y no finitas se consideran inválidas.
#[uniffi::export]
pub fn should_recommend_walking(distance_meters: f64) -> bool {
    distance_meters.is_finite() && (0.0..=1_000.0).contains(&distance_meters)
}
