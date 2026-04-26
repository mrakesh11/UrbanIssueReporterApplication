package com.example.myapplication.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.myapplication.R
import com.example.myapplication.model.Issue
import com.example.myapplication.ui.components.UrbanEyeLoader
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel
import com.google.android.gms.location.*
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import java.util.Locale

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    onReportIssue: (Double, Double) -> Unit,
    onViewIssueDetails: (String) -> Unit
) {
    val context = LocalContext.current
    val issues by viewModel.issues.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isMLProcessing by viewModel.isProcessingML.collectAsState()
    
    var userLocation by remember { mutableStateOf(GeoPoint(12.8237, 80.0401)) }
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }
    var isFirstFix by remember { mutableStateOf(true) }
    
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    DisposableEffect(hasLocationPermission) {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    val newPoint = GeoPoint(location.latitude, location.longitude)
                    userLocation = newPoint
                    if (isFirstFix) {
                        mapViewRef.value?.controller?.animateTo(newPoint)
                        isFirstFix = false
                    }
                }
            }
        }

        if (hasLocationPermission) {
            locationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }

        onDispose {
            locationClient.removeLocationUpdates(locationCallback)
        }
    }

    var selectedIssueId by remember { mutableStateOf<String?>(null) }
    val selectedIssue = issues.find { it.id == selectedIssueId }
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var tappedLocation by remember { mutableStateOf<GeoPoint?>(null) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    val scanY = remember { Animatable(0f) }
    LaunchedEffect(isMLProcessing) {
        if (isMLProcessing) {
            scanY.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            scanY.snapTo(0f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(16.0)
                    controller.setCenter(userLocation)
                    
                    // Futuristic Dark Mode Filter for Map
                    val inverseMatrix = ColorMatrix(floatArrayOf(
                        -1.0f, 0.0f, 0.0f, 0.0f, 255.0f,
                        0.0f, -1.0f, 0.0f, 0.0f, 255.0f,
                        0.0f, 0.0f, -1.0f, 0.0f, 255.0f,
                        0.0f, 0.0f, 0.0f, 1.0f, 0.0f
                    ))
                    val destinationMatrix = ColorMatrix()
                    destinationMatrix.setSaturation(0.2f)
                    destinationMatrix.postConcat(inverseMatrix)
                    overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(destinationMatrix))
                    
                    mapViewRef.value = this
                    
                    overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                            val dist = userLocation.distanceToAsDouble(p)
                            if (dist <= 5000.0) {
                                tappedLocation = p
                                return true
                            }
                            return false
                        }
                        override fun longPressHelper(p: GeoPoint): Boolean = false
                    }))
                }
            },
            update = { mapView ->
                val eventsOverlay = mapView.overlays.find { it is MapEventsOverlay }
                mapView.overlays.clear()
                eventsOverlay?.let { mapView.overlays.add(it) }
                
                val userMarker = Marker(mapView).apply {
                    position = userLocation
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "Live Location"
                    icon = context.getDrawable(org.osmdroid.library.R.drawable.person)
                }
                mapView.overlays.add(userMarker)

                val radiusOverlay = Polygon(mapView).apply {
                    points = Polygon.pointsAsCircle(userLocation, 5000.0)
                    fillPaint.color = AndroidColor.argb((pulseAlpha * 255).toInt(), 0, 184, 212)
                    outlinePaint.color = AndroidColor.argb(100, 0, 184, 212)
                    outlinePaint.strokeWidth = 2f
                }
                mapView.overlays.add(radiusOverlay)

                issues.forEach { issue ->
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(issue.latitude, issue.longitude)
                        title = issue.title
                        icon = context.getDrawable(R.drawable.ic_issue_marker)?.apply {
                            val tintColor = when {
                                issue.priority >= 4 -> AndroidColor.RED
                                issue.priority >= 3 -> AndroidColor.rgb(255, 171, 0)
                                else -> AndroidColor.GREEN
                            }
                            setTint(tintColor)
                        }
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { _, _ ->
                            selectedIssueId = issue.id
                            showBottomSheet = true
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        )

        // ML Scanning Visual Effect
        if (isMLProcessing) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .offset(y = (LocalContext.current.resources.displayMetrics.heightPixels / LocalContext.current.resources.displayMetrics.density * scanY.value).dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, TechCyan, Color.Transparent)))
                )
            }
        }

        // Top Search Bar & ML Status
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = TechBackground.copy(alpha = 0.9f)),
                elevation = CardDefaults.cardElevation(8.dp),
                border = BorderStroke(1.dp, TechCyan.copy(alpha = 0.3f))
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TechCyan)
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search issues...", color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // ML Prioritize Button
            Surface(
                color = if (isMLProcessing) TechCyan.copy(alpha = 0.2f) else UrbanTertiary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isMLProcessing) TechCyan else UrbanTertiary),
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { viewModel.runMLPrioritization() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    if (isMLProcessing) UrbanEyeLoader(modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(if (isMLProcessing) 8.dp else 0.dp))
                    Text(text = if (isMLProcessing) "SCANNING..." else "ML PRIORITY", style = MaterialTheme.typography.labelSmall, color = if (isMLProcessing) TechCyan else UrbanTertiary, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 100.dp), horizontalAlignment = Alignment.End) {
            SmallFloatingActionButton(
                onClick = { mapViewRef.value?.controller?.animateTo(userLocation) },
                containerColor = TechSurface,
                contentColor = TechCyan,
                shape = CircleShape
            ) { Icon(Icons.Default.MyLocation, contentDescription = null) }
            Spacer(modifier = Modifier.height(16.dp))
            FloatingActionButton(onClick = { onReportIssue(userLocation.latitude, userLocation.longitude) }, containerColor = TechBlue, contentColor = Color.White, shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }

        tappedLocation?.let { p ->
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)).clickable { tappedLocation = null }, contentAlignment = Alignment.Center) {
                Card(modifier = Modifier.padding(32.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = TechSurface)) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        UrbanEyeLoader(modifier = Modifier.size(80.dp))
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Location Locked", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Report at: ${String.format(Locale.getDefault(), "%.4f", p.latitude)}, ${String.format(Locale.getDefault(), "%.4f", p.longitude)}?", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(vertical = 8.dp))
                        Spacer(modifier = Modifier.height(24.dp))
                        Row {
                            TextButton(onClick = { tappedLocation = null }, modifier = Modifier.weight(1f)) { Text("CANCEL", color = Color.Gray) }
                            Button(onClick = { val lat = p.latitude; val lng = p.longitude; tappedLocation = null; onReportIssue(lat, lng) }, modifier = Modifier.weight(1.5f), colors = ButtonDefaults.buttonColors(containerColor = TechCyan), shape = RoundedCornerShape(12.dp)) {
                                Text("REPORT HERE", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showBottomSheet && selectedIssue != null) {
            ModalBottomSheet(onDismissRequest = { showBottomSheet = false }, sheetState = sheetState, containerColor = TechSurface) {
                ColorfulIssueDetailContent(
                    issue = selectedIssue,
                    isNearby = userLocation.distanceToAsDouble(GeoPoint(selectedIssue.latitude, selectedIssue.longitude)) <= 5000.0,
                    hasVoted = selectedIssue.votedUserIds.contains(currentUser?.id),
                    onVote = { viewModel.voteIssue(selectedIssue.id, userLocation.latitude, userLocation.longitude) },
                    onFullDetails = { 
                        showBottomSheet = false
                        onViewIssueDetails(selectedIssue.id)
                    }
                )
            }
        }
    }
}

@Composable
fun ColorfulIssueDetailContent(issue: Issue, isNearby: Boolean, hasVoted: Boolean, onVote: () -> Unit, onFullDetails: () -> Unit) {
    val priorityColor = when {
        issue.priority >= 4 -> TechError
        issue.priority >= 3 -> TechAmber
        else -> TechSuccess
    }
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
        Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(brush = Brush.verticalGradient(listOf(priorityColor.copy(alpha = 0.8f), TechSurface))).padding(24.dp), contentAlignment = Alignment.BottomStart) {
            Column {
                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))) {
                    Text(text = issue.category.uppercase(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp)); Text(text = issue.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = TechCyan, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp)); Text("Description", color = TechCyan, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp)); Text(text = issue.description, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f), lineHeight = 24.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TextButton(
                onClick = onFullDetails,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("View Timeline & Full Details", color = TechCyan, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp).padding(start = 4.dp), tint = TechCyan)
            }

            Spacer(modifier = Modifier.height(16.dp)); HorizontalDivider(color = Color.White.copy(alpha = 0.1f)); Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${issue.votes}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp)); Text("Votes", color = Color.White.copy(alpha = 0.5f))
                    }
                    val statusText = when {
                        hasVoted -> "VOTED"
                        isNearby -> "IN RANGE"
                        else -> "OUT OF RANGE"
                    }
                    Text(text = statusText, color = if (hasVoted) TechSuccess else if (isNearby) TechCyan else Color.Gray, fontWeight = FontWeight.Bold)
                }
                Button(onClick = onVote, enabled = isNearby && !hasVoted, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = TechCyan, contentColor = Color.Black)) {
                    Icon(if (hasVoted) Icons.Default.Check else Icons.Default.ThumbUp, null)
                    Spacer(modifier = Modifier.width(8.dp)); Text(if (hasVoted) "DONE" else "VOTE", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
