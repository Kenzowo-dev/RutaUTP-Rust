package pe.edu.rutautp.android.platform.maps

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

/** Google Maps SDK boundary, kept out of the route domain and screen state. */
@Composable
fun GoogleMapsSurface(hasLocationPermission: Boolean, modifier: Modifier = Modifier) {
    val trujillo = LatLng(-8.0934, -79.0269)
    val cameraPosition = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(trujillo, 12f)
    }
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPosition,
        properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
        uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false),
    )
}
