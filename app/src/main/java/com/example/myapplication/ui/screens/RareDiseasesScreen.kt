package com.example.myapplication.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.Issue
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel
import kotlinx.coroutines.launch

data class RareDiseaseInfo(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

val rareDiseasesList = listOf(
    RareDiseaseInfo("Hemophilia", "Genetic disorder that impairs the body's ability to make blood clots.", Icons.Default.Bloodtype, Color(0xFFFF5252)),
    RareDiseaseInfo("Cystic Fibrosis", "Affects the cells that produce mucus, sweat, and digestive juices.", Icons.Default.Air, Color(0xFF40C4FF)),
    RareDiseaseInfo("Duchenne MD", "Severe type of muscular dystrophy that causes muscle degeneration.", Icons.Default.Accessibility, Color(0xFF7C4DFF)),
    RareDiseaseInfo("ALS", "Progressive nervous system disease that affects nerve cells in the brain.", Icons.Default.Psychology, Color(0xFFFFAB40)),
    RareDiseaseInfo("Spinal Atrophy", "Genetic disorder characterized by weakness and wasting in muscles.", Icons.Default.Adb, Color(0xFF69F0AE))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RareDiseasesScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onReportRareDisease: () -> Unit
) {
    val issues by viewModel.issues.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val rareDiseaseReports = issues.filter { 
        it.category.contains("Rare Disease", ignoreCase = true) 
    }
    
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showAidSheet by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Public Support", "NGO & Gov")

    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Scaffold(
        containerColor = TechBackground,
        topBar = {
            Column {
                TopAppBar(
                    title = { 
                        Column {
                            Text("RareCare Support", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color.White)
                            Text("National Policy for Rare Diseases", fontSize = 12.sp, color = TechCyan, fontWeight = FontWeight.Bold)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TechBackground.copy(alpha = 0.9f),
                        titleContentColor = Color.White
                    )
                )
                
                // Integrated Search Bar in Top Bar
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = TechSurface.copy(alpha = 0.8f)),
                    border = BorderStroke(1.dp, TechCyan.copy(alpha = 0.2f))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TechCyan, modifier = Modifier.size(20.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text("Search medical aid...", color = Color.Gray, fontSize = 14.sp) },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAidSheet = true },
                containerColor = Color.Transparent,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .background(
                        brush = Brush.horizontalGradient(listOf(TechCyan, TechBlue)),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REQUEST AID", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .drawBehind {
                    val center1 = Offset(size.width * (0.5f + 0.3f * kotlin.math.cos(phase * 2 * Math.PI.toFloat())), 
                                        size.height * (0.5f + 0.3f * kotlin.math.sin(phase * 2 * Math.PI.toFloat())))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(TechCyan.copy(alpha = 0.1f), Color.Transparent),
                            center = center1,
                            radius = 800f
                        )
                    )
                }
        ) {
            Column {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = TechSurface.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = TechCyan,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = TechCyan
                            )
                        },
                        divider = {}
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { 
                                    Text(
                                        title, 
                                        fontWeight = if (selectedTab == index) FontWeight.Black else FontWeight.Bold,
                                        fontSize = 14.sp
                                    ) 
                                }
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (selectedTab == 1) {
                        item { FuturisticPolicyHeader() }
                        item {
                            Text(
                                "Partner NGOs",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(listOf("Smile Foundation", "Goonj", "GiveIndia", "Ketto Care")) { ngo ->
                                    NGOCard(ngo)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            "Disease Directory",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        LazyRow(
                            modifier = Modifier.padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(rareDiseasesList) { disease ->
                                DiseaseInfoCard(disease)
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activeCount = if (selectedTab == 0) rareDiseaseReports.size else rareDiseaseReports.size / 2
                            Text(
                                text = if (selectedTab == 0) "Crowdfunding Aid" else "NGO Verified Cases",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(
                                color = TechCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "$activeCount LIVE",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    color = TechCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    if (rareDiseaseReports.isEmpty()) {
                        item { EmptyRareAidState() }
                    } else {
                        val filteredReports = if (selectedTab == 0) {
                            rareDiseaseReports 
                        } else {
                            rareDiseaseReports.filterIndexed { index, _ -> index % 2 == 0 }
                        }
                        
                        items(filteredReports) { report ->
                            FuturisticAidCard(
                                report = report,
                                onVote = { viewModel.voteIssue(report.id, report.latitude, report.longitude) }
                            )
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }
        }

        if (showAidSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAidSheet = false },
                sheetState = sheetState,
                containerColor = TechSurface
            ) {
                AidOptionsContent(
                    onNewReport = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showAidSheet = false
                            onReportRareDisease()
                        }
                    },
                    onClose = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showAidSheet = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NGOCard(name: String) {
    Card(
        modifier = Modifier.size(140.dp, 80.dp),
        colors = CardDefaults.cardColors(containerColor = TechSurface.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, TechCyan.copy(alpha = 0.3f))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun FuturisticPolicyHeader() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TechSurface.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(TechCyan, TechBlue)))
    ) {
        Box(modifier = Modifier.padding(24.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(TechCyan.copy(alpha = 0.2f), CircleShape)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, null, tint = TechCyan, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text("Government Aid", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 20.sp)
                        Text("UP TO ₹50,00,000", color = TechCyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "One-time financial assistance is provided to patients through Centres of Excellence.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeaturePulseChip(Icons.Default.LocalHospital, "8 Centres")
                    FeaturePulseChip(Icons.Default.Groups, "NPRD 2021")
                }
            }
        }
    }
}

@Composable
fun DiseaseInfoCard(disease: RareDiseaseInfo) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .height(240.dp),
        colors = CardDefaults.cardColors(containerColor = TechSurface.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, disease.color.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Surface(
                color = disease.color.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(disease.icon, null, tint = disease.color, modifier = Modifier.padding(12.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(disease.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                disease.description,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                maxLines = 4,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun FeaturePulseChip(icon: ImageVector, label: String) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = TechCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FuturisticAidCard(report: Issue, onVote: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val cardAlpha by animateFloatAsState(if (expanded) 1f else 0.8f, label = "alpha")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = TechSurface.copy(alpha = cardAlpha)),
        shape = RoundedCornerShape(28.dp),
        border = if (expanded) BorderStroke(1.dp, TechCyan.copy(alpha = 0.5f)) else null
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(report.title, fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 19.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(TechCyan, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(report.id.take(8).uppercase(), color = TechCyan, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }
                
                Surface(
                    color = if (report.priority >= 4) TechError.copy(alpha = 0.15f) else TechSuccess.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (report.priority >= 4) TechError.copy(alpha = 0.5f) else TechSuccess.copy(alpha = 0.5f))
                ) {
                    Text(
                        if (report.priority >= 4) "CRITICAL" else "ACTIVE",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = if (report.priority >= 4) TechError else TechSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                report.description, 
                color = Color.White.copy(alpha = 0.8f), 
                fontSize = 15.sp, 
                maxLines = if (expanded) 20 else 2,
                lineHeight = 22.sp
            )
            
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, TechCyan.copy(alpha = 0.3f), Color.Transparent)))
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, null, tint = TechSuccess, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("KYC VERIFIED", color = TechSuccess, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                            Text("Centre: All India Institute (AIIMS)", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                        }
                        
                        Button(
                            onClick = onVote,
                            colors = ButtonDefaults.buttonColors(containerColor = TechCyan),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Favorite, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUPPORT (${report.votes})", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }
                }
            }
            
            if (!expanded) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.alpha(0.6f)) {
                    Icon(Icons.Default.KeyboardArrowDown, null, tint = TechCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("EXPAND DETAILS", color = TechCyan, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun EmptyRareAidState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.MedicalServices, null, tint = Color.White.copy(alpha = 0.1f), modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No active support requests.", color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Medium)
        Text("Be the first to help someone in need.", color = Color.White.copy(alpha = 0.3f), fontSize = 12.sp)
    }
}

@Composable
fun AidOptionsContent(onNewReport: () -> Unit, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            "Request Support",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            "Choose a path to receive medical assistance",
            color = TechCyan,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        AidOptionCard(
            title = "Government Financial Aid",
            desc = "Apply for ₹50 Lakhs assistance under NPRD 2021",
            icon = Icons.Default.Gavel,
            color = TechCyan,
            onClick = onNewReport
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        AidOptionCard(
            title = "Community Crowdfunding",
            desc = "Start a support campaign for immediate expenses",
            icon = Icons.Default.VolunteerActivism,
            color = TechAmber,
            onClick = onNewReport
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        AidOptionCard(
            title = "Medical Consultation",
            desc = "Connect with specialized Centres of Excellence",
            icon = Icons.Default.Medication,
            color = TechSuccess,
            onClick = onNewReport
        )
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun AidOptionCard(title: String, desc: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color)
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Text(desc, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(alpha = 0.3f))
        }
    }
}
