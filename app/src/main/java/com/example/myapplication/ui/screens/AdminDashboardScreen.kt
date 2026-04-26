package com.example.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.Issue
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val issues by viewModel.issues.collectAsState()
    val isProcessing by viewModel.isProcessingML.collectAsState()
    
    val categoryStats = issues.groupBy { it.category }
        .mapValues { it.value.size }

    Scaffold(
        containerColor = TechBackground,
        topBar = {
            TopAppBar(
                title = { Text("Command Center", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TechBackground,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.runMLPrioritization() },
                containerColor = TechCyan,
                contentColor = Color.Black,
                expanded = !isProcessing,
                icon = { 
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.AutoGraph, contentDescription = null)
                    }
                },
                text = { Text(if (isProcessing) "ANALYZING..." else "RUN ML PRIORITY") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Real-time Analytics",
                    style = MaterialTheme.typography.titleLarge,
                    color = TechCyan,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DynamicStatCard("ACTIVE ISSUES", "${issues.size}", TechBlue, Modifier.weight(1f))
                    DynamicStatCard("AVG PRIORITY", String.format(Locale.getDefault(), "%.1f", if (issues.isEmpty()) 0.0 else issues.map { it.priority }.average()), TechAmber, Modifier.weight(1f))
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    "Category Distribution",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                CategoryChart(categoryStats)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    "Priority Heatmap",
                    style = MaterialTheme.typography.titleLarge,
                    color = TechCyan,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Critical Issue List (Sorted by Priority & Votes)
            items(issues.sortedByDescending { it.priority * 10 + it.votes }) { issue ->
                CriticalIssueCard(issue)
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
fun DynamicStatCard(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TechSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = accentColor)
        }
    }
}

@Composable
fun CategoryChart(stats: Map<String, Int>) {
    val maxVal = (stats.values.maxOrNull() ?: 1).toFloat()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TechSurface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            stats.forEach { (cat, count) ->
                val progress = count / maxVal
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing), label = ""
                )
                
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Text("$count", color = TechCyan, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = TechCyan,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                }
            }
        }
    }
}

@Composable
fun CriticalIssueCard(issue: Issue) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TechSurface.copy(alpha = 0.7f)),
        border = if (issue.priority >= 4) BorderStroke(1.dp, TechError.copy(alpha = 0.5f)) else null
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (issue.priority >= 4) TechError else TechSuccess)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(issue.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(issue.category, color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${issue.votes} Votes", color = TechCyan, fontWeight = FontWeight.Bold)
                Text("P${issue.priority}", color = if (issue.priority >= 4) TechError else TechAmber, fontWeight = FontWeight.Bold)
            }
        }
    }
}
