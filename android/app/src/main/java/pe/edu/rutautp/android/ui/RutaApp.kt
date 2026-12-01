package pe.edu.rutautp.android.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pe.edu.rutautp.android.R
import pe.edu.rutautp.android.platform.maps.GoogleMapsSurface
import pe.edu.rutautp.android.ui.theme.RutaSpacing
import pe.edu.rutautp.android.ui.theme.RutaSize

@Composable
fun RutaApp(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.Map) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val expanded = maxWidth >= 600.dp
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
            ),
            bottomBar = {
                if (!expanded) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppDestination.entries.forEach { item ->
                            NavigationBarItem(
                                selected = destination == item,
                                onClick = { destination = item },
                                icon = { DestinationIcon(item) },
                                label = { Text(destinationLabel(item)) },
                            )
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { contentPadding ->
            Row(Modifier.fillMaxSize().padding(contentPadding)) {
                if (expanded) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(Modifier.height(RutaSize.navigationTopSpace.dp))
                        AppDestination.entries.forEach { item ->
                            NavigationRailItem(
                                selected = destination == item,
                                onClick = { destination = item },
                                icon = { DestinationIcon(item) },
                                label = { Text(destinationLabel(item)) },
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxSize()) {
                    when (destination) {
                        AppDestination.Map -> MapScreen(onOpenRoutes = { destination = AppDestination.Routes })
                        AppDestination.Routes -> RoutesScreen()
                        AppDestination.Safety -> SafetyScreen()
                        AppDestination.Profile -> ProfileScreen(darkTheme, onDarkThemeChange)
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationIcon(destination: AppDestination) {
    val image = when (destination) {
        AppDestination.Map -> Icons.Outlined.Map
        AppDestination.Routes -> Icons.Outlined.AltRoute
        AppDestination.Safety -> Icons.Outlined.Shield
        AppDestination.Profile -> Icons.Outlined.PersonOutline
    }
    Icon(image, contentDescription = null)
}

@Composable
private fun destinationLabel(destination: AppDestination): String = when (destination) {
    AppDestination.Map -> stringResource(R.string.tab_map)
    AppDestination.Routes -> stringResource(R.string.tab_routes)
    AppDestination.Safety -> stringResource(R.string.tab_safety)
    AppDestination.Profile -> stringResource(R.string.tab_profile)
}

@Composable
private fun MapScreen(onOpenRoutes: () -> Unit) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = RutaSpacing.lg.dp),
        verticalArrangement = Arrangement.spacedBy(RutaSpacing.md.dp),
    ) {
        Spacer(Modifier.height(RutaSpacing.xs.dp))
        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(
            onClick = onOpenRoutes,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().shadow(RutaSize.searchElevation.dp, MaterialTheme.shapes.medium),
        ) {
            Row(Modifier.fillMaxWidth().padding(RutaSpacing.md.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(RutaSpacing.sm.dp))
                Text(stringResource(R.string.search_route), modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineMedium)
            }
        }
        MapPreview(hasLocationPermission)
        SectionHeading(stringResource(R.string.nearby_title))
        if (hasLocationPermission) {
            InfoCard(
                icon = { Icon(Icons.Outlined.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                title = stringResource(R.string.location_granted),
                body = stringResource(R.string.nearby_body),
            )
        } else {
            StateMessage(
                state = ScreenState.PermissionDenied,
                body = stringResource(R.string.location_permission_body),
                onRequestPermission = {
                    locationPermission.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                },
            )
        }
        Spacer(Modifier.height(RutaSpacing.md.dp))
    }
}

@Composable
private fun MapPreview(hasLocationPermission: Boolean) {
    val road = MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
    val park = MaterialTheme.colorScheme.secondary.copy(alpha = 0.13f)
    val route = MaterialTheme.colorScheme.primary
    val mapSurface = MaterialTheme.colorScheme.surface
    val tertiary = MaterialTheme.colorScheme.tertiary
    val previewDescription = stringResource(
        if (pe.edu.rutautp.android.BuildConfig.MAPS_API_KEY_CONFIGURED) R.string.map_city_description else R.string.map_preview,
    )
    val mapLabel = stringResource(
        if (pe.edu.rutautp.android.BuildConfig.MAPS_API_KEY_CONFIGURED) R.string.map_city_label else R.string.map_preview_label,
    )
    Card(
        modifier = Modifier.fillMaxWidth().height(RutaSize.mapPreviewHeight.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(Modifier.fillMaxSize().semantics { contentDescription = previewDescription }) {
            if (pe.edu.rutautp.android.BuildConfig.MAPS_API_KEY_CONFIGURED) {
                GoogleMapsSurface(hasLocationPermission, Modifier.fillMaxSize())
            } else Canvas(Modifier.fillMaxSize()) {
                drawCircle(park, radius = size.minDimension * 0.19f, center = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.72f))
                drawCircle(park, radius = size.minDimension * 0.14f, center = androidx.compose.ui.geometry.Offset(size.width * 0.83f, size.height * 0.24f))
                val roads = listOf(
                    listOf(0.04f to 0.16f, 0.36f to 0.22f, 0.64f to 0.12f, 1.0f to 0.24f),
                    listOf(0.0f to 0.78f, 0.27f to 0.65f, 0.56f to 0.73f, 1.0f to 0.58f),
                    listOf(0.24f to 0.0f, 0.31f to 0.34f, 0.24f to 0.62f, 0.38f to 1.0f),
                    listOf(0.76f to 0.0f, 0.67f to 0.36f, 0.73f to 0.7f, 0.61f to 1.0f),
                )
                roads.forEach { points ->
                    val path = Path().apply {
                        points.forEachIndexed { index, point ->
                            val x = size.width * point.first
                            val y = size.height * point.second
                            if (index == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(path, road, style = Stroke(width = RutaSize.mapRoadOuter.dp.toPx()))
                    drawPath(path, mapSurface, style = Stroke(width = RutaSize.mapRoadInner.dp.toPx()))
                }
                val routePath = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.48f)
                    lineTo(size.width * 0.34f, size.height * 0.53f)
                    lineTo(size.width * 0.48f, size.height * 0.36f)
                    lineTo(size.width * 0.68f, size.height * 0.4f)
                    lineTo(size.width * 0.84f, size.height * 0.31f)
                }
                drawPath(routePath, route, style = Stroke(width = RutaSize.routeStroke.dp.toPx()))
                drawCircle(mapSurface, radius = RutaSize.mapOriginHalo.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.48f))
                drawCircle(route, radius = RutaSize.mapOrigin.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.48f))
                drawCircle(mapSurface, radius = RutaSize.mapDestinationHalo.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.31f))
                drawCircle(tertiary, radius = RutaSize.mapDestination.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.31f))
            }
            Text(
                mapLabel,
                Modifier.align(Alignment.BottomStart).padding(RutaSpacing.sm.dp)
                    .clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                    .padding(horizontal = RutaSpacing.sm.dp, vertical = RutaSpacing.xs.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RoutesScreen() {
    var origin by rememberSaveable { mutableStateOf("") }
    var destination by rememberSaveable { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(RutaSpacing.lg.dp),
        verticalArrangement = Arrangement.spacedBy(RutaSpacing.md.dp),
    ) {
        Spacer(Modifier.height(RutaSpacing.xs.dp))
        SectionHeading(stringResource(R.string.route_title))
        OutlinedTextField(
            value = origin,
            onValueChange = { origin = it },
            label = { Text(stringResource(R.string.origin_label)) },
            leadingIcon = { Icon(Icons.Outlined.MyLocation, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it },
            label = { Text(stringResource(R.string.destination_label)) },
            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        FilledTonalButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.tab_routes))
        }
        StateMessage(state = ScreenState.Empty, body = stringResource(R.string.routes_empty))
    }
}

@Composable
private fun StateMessage(
    state: ScreenState<*>,
    body: String? = null,
    onRetry: (() -> Unit)? = null,
    onRequestPermission: (() -> Unit)? = null,
) {
    val (title, description) = when (state) {
        ScreenState.Ideal -> stringResource(R.string.status_ideal) to body
        ScreenState.Loading -> stringResource(R.string.loading) to body
        is ScreenState.Success<*> -> stringResource(R.string.status_success) to (body ?: stringResource(R.string.status_success_body))
        ScreenState.Empty -> stringResource(R.string.foundation_label) to (body ?: stringResource(R.string.status_empty))
        is ScreenState.Error -> stringResource(R.string.error_title) to (body ?: state.message ?: stringResource(R.string.status_error_body))
        ScreenState.Offline -> stringResource(R.string.offline_title) to (body ?: stringResource(R.string.offline_body))
        ScreenState.PermissionDenied -> stringResource(R.string.location_permission_title) to body
    }
    InfoCard(
        icon = {
            if (state == ScreenState.Loading) {
                CircularProgressIndicator(Modifier.size(RutaSize.statusIndicator.dp), strokeWidth = RutaSize.statusStroke.dp)
            } else {
                Icon(
                    when (state) {
                        ScreenState.PermissionDenied -> Icons.Outlined.MyLocation
                        ScreenState.Offline -> Icons.Outlined.Map
                        else -> Icons.Outlined.AltRoute
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
        title = title,
        body = description.orEmpty(),
        action = when (state) {
            ScreenState.PermissionDenied -> onRequestPermission?.let {
                { Button(onClick = it) { Text(stringResource(R.string.allow_location)) } }
            }
            is ScreenState.Error -> onRetry?.let {
                { Button(onClick = it) { Text(stringResource(R.string.retry)) } }
            }
            else -> null
        },
    )
}

@Composable
private fun SafetyScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(RutaSpacing.lg.dp),
        verticalArrangement = Arrangement.spacedBy(RutaSpacing.md.dp),
    ) {
        Spacer(Modifier.height(RutaSpacing.xs.dp))
        SectionHeading(stringResource(R.string.safety_title))
        InfoCard(
            icon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = stringResource(R.string.foundation_label),
            body = stringResource(R.string.safety_body),
        )
    }
}

@Composable
private fun ProfileScreen(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(RutaSpacing.lg.dp),
        verticalArrangement = Arrangement.spacedBy(RutaSpacing.md.dp),
    ) {
        Spacer(Modifier.height(RutaSpacing.xs.dp))
        SectionHeading(stringResource(R.string.profile_title))
        Text(stringResource(R.string.profile_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(RutaSpacing.md.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RutaSpacing.md.dp),
            ) {
                Text(stringResource(R.string.dark_theme), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
            }
        }
        InfoCard(
            icon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = stringResource(R.string.foundation_label),
            body = stringResource(R.string.foundation_body),
        )
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
}

@Composable
private fun InfoCard(
    icon: @Composable () -> Unit,
    title: String,
    body: String,
    action: (@Composable () -> Unit)? = null,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            Modifier.fillMaxWidth().padding(RutaSpacing.md.dp),
            verticalArrangement = Arrangement.spacedBy(RutaSpacing.sm.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RutaSpacing.sm.dp)) {
                Box(Modifier.size(RutaSize.leadingIconContainer.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) { icon() }
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            action?.invoke()
        }
    }
}
