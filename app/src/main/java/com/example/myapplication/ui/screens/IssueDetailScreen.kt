package com.example.myapplication.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.myapplication.model.IssueStatus
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueDetailScreen(
    viewModel: MainViewModel,
    issueId: String,
    onBack: () -> Unit
) {
    var issue by remember { mutableStateOf<Issue?>(null) }
    LaunchedEffect(issueId) {
        issue = viewModel.getIssueById(issueId)
    }

    val currentIssue = issue ?: return

    Scaffold(
        containerColor = TechBackground,
        topBar = {
            TopAppBar(
                title = { Text("Issue Details", fontWeight = FontWeight.Bold) },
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Issue Title & Category
            Text(
                text = currentIssue.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Surface(
                color = TechCyan.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = currentIssue.category,
                    color = TechCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Status Timeline
            Text(
                text = "Track Progress",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            StatusStepper(currentStatus = currentIssue.status)

            Spacer(modifier = Modifier.height(32.dp))

            // Description
            Text(
                text = "Description",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = currentIssue.description,
                color = Color.White.copy(alpha = 0.7f),
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun StatusStepper(currentStatus: IssueStatus) {
    val statuses = IssueStatus.entries
    val currentIndex = statuses.indexOf(currentStatus)

    Column(modifier = Modifier.fillMaxWidth()) {
        statuses.forEachIndexed { index, status ->
            val isActive = index <= currentIndex
            val isLast = index == statuses.size - 1

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(32.dp)
                ) {
                    val indicatorColor by animateColorAsState(
                        if (isActive) TechBlue else Color.White.copy(alpha = 0.2f),
                        label = "color"
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(indicatorColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < currentIndex) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else if (index == currentIndex) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }

                    if (!isLast) {
                        val lineColor by animateColorAsState(
                            if (index < currentIndex) TechBlue else Color.White.copy(alpha = 0.1f),
                            label = "lineColor"
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(lineColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier
                        .padding(bottom = if (isLast) 0.dp else 24.dp)
                        .align(Alignment.CenterVertically)
                ) {
                    Text(
                        text = status.label,
                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.4f),
                        fontWeight = if (index == currentIndex) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 16.sp
                    )
                    if (index == currentIndex) {
                        Text(
                            text = "Currently in this stage",
                            color = TechCyan,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
