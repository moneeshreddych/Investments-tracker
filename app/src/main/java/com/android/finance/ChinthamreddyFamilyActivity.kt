package com.android.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.android.finance.ui.theme.FinanceTheme
import java.util.UUID
import kotlin.math.roundToInt

data class FamilyMember(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val dob: String,
    val dod: String? = null,
    val photoUrl: String? = null,
    val position: Offset,
    val parentId: String? = null
)

class ChinthamreddyFamilyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinanceTheme {
                FamilyTreeScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyTreeScreen(onBack: () -> Unit) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showAddDialog by remember { mutableStateOf<FamilyMember?>(null) }
    var showRootDialog by remember { mutableStateOf(false) }

    val familyList = remember {
        mutableStateListOf<FamilyMember>()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chinthamreddy's Lineage", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { if (familyList.isEmpty()) showRootDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Root Member")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A1A),
                    titleContentColor = Color(0xFFD4AF37),
                    actionIconContentColor = Color(0xFFD4AF37)
                )
            )
        },
        containerColor = Color(0xFF0F0F0F)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.2f, 4f)
                        offset += pan
                    }
                }
        ) {
            if (familyList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Tap + to start the Chinthamreddy Lineage",
                        color = Color(0xFFD4AF37).copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Connections
                Canvas(modifier = Modifier.fillMaxSize()) {
                    familyList.forEach { member ->
                        if (member.parentId != null) {
                            val parent = familyList.find { it.id == member.parentId }
                            if (parent != null) {
                                drawLine(
                                    color = Color(0xFFD4AF37).copy(alpha = 0.6f),
                                    start = parent.position,
                                    end = member.position,
                                    strokeWidth = 3.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                                )
                            }
                        }
                    }
                }
                
                // Member Nodes
                familyList.forEach { member ->
                    FamilyMemberNode(
                        member = member,
                        onAddChild = { showAddDialog = it }
                    )
                }
            }
        }

        if (showRootDialog) {
            AddMemberDialog(
                title = "Start Lineage",
                onDismiss = { showRootDialog = false },
                onSave = { name, dob ->
                    familyList.add(
                        FamilyMember(
                            id = "root",
                            name = name,
                            dob = dob,
                            position = Offset(0f, 0f)
                        )
                    )
                    showRootDialog = false
                }
            )
        }

        if (showAddDialog != null) {
            val parent = showAddDialog!!
            AddMemberDialog(
                title = "Add Child for ${parent.name}",
                onDismiss = { showAddDialog = null },
                onSave = { name, dob ->
                    val siblingCount = familyList.count { it.parentId == parent.id }
                    // Dynamic arrangement: spread children horizontally
                    val offsetStep = 350f
                    val startX = parent.position.x - (siblingCount * offsetStep / 2f)
                    val newX = startX + (siblingCount * offsetStep)
                    val newY = parent.position.y + 400f
                    
                    familyList.add(
                        FamilyMember(
                            name = name,
                            dob = dob,
                            position = Offset(newX, newY),
                            parentId = parent.id
                        )
                    )
                    showAddDialog = null
                }
            )
        }
    }
}

@Composable
fun FamilyMemberNode(member: FamilyMember, onAddChild: (FamilyMember) -> Unit) {
    Box(
        modifier = Modifier.offset {
            IntOffset(member.position.x.roundToInt(), member.position.y.roundToInt())
        },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OrnatePhotoFrame(
                photoUrl = member.photoUrl,
                name = member.name,
                onAddClick = { onAddChild(member) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = member.name,
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(shadow = Shadow(Color.Black, offset = Offset(2f, 2f), blurRadius = 4f))
            )
            Text(
                text = "${member.dob} ${if (member.dod != null) "- ${member.dod}" else ""}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun OrnatePhotoFrame(photoUrl: String?, name: String, onAddClick: () -> Unit) {
    val goldGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF9E498), Color(0xFFD4AF37), Color(0xFF8B6B23))
    )

    Box(contentAlignment = Alignment.Center) {
        // External Ornate Carvings (Simplified via Canvas)
        Canvas(modifier = Modifier.size(180.dp, 220.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            
            // Draw decorative scrolls at top, bottom, left, right
            val ornateColor = Color(0xFFD4AF37)
            val strokeWidth = 3.dp.toPx()

            // Top Ornate
            drawPath(
                path = Path().apply {
                    moveTo(center.x - 40f, 30f)
                    quadraticTo(center.x, -10f, center.x + 40f, 30f)
                    lineTo(center.x, 50f)
                    close()
                },
                color = ornateColor
            )
            
            // Side Scrolls
            drawArc(
                color = ornateColor,
                startAngle = 150f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(5f, center.y - 40f),
                size = androidx.compose.ui.geometry.Size(30.dp.toPx(), 80.dp.toPx()),
                style = Stroke(strokeWidth)
            )
            drawArc(
                color = ornateColor,
                startAngle = -30f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(size.width - 35.dp.toPx(), center.y - 40f),
                size = androidx.compose.ui.geometry.Size(30.dp.toPx(), 80.dp.toPx()),
                style = Stroke(strokeWidth)
            )
        }

        // Main Oval Frame
        Box(
            modifier = Modifier
                .size(130.dp, 170.dp)
                .clip(OvalShape)
                .background(goldGradient)
                .border(6.dp, goldGradient, OvalShape)
                .padding(4.dp)
                .border(2.dp, Color.White.copy(alpha = 0.3f), OvalShape),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = photoUrl ?: "https://api.dicebear.com/7.x/initials/svg?seed=$name",
                contentDescription = name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(OvalShape)
                    .background(Color(0xFF2A2A2A)),
                contentScale = ContentScale.Crop
            )
            
            // Diamond decorations inside frame
            DiamondDecoration(Modifier.align(Alignment.TopCenter).offset(y = (-4).dp))
            DiamondDecoration(Modifier.align(Alignment.BottomCenter).offset(y = 4.dp))
            DiamondDecoration(Modifier.align(Alignment.CenterStart).offset(x = (-4).dp))
            DiamondDecoration(Modifier.align(Alignment.CenterEnd).offset(x = 4.dp))
        }

        // Add Button
        IconButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 10.dp)
                .size(40.dp)
                .background(goldGradient, CircleShape)
                .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add Child", tint = Color.Black)
        }
    }
}

@Composable
fun DiamondDecoration(modifier: Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .graphicsLayer(rotationZ = 45f)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFB9F2FF), Color(0xFFD4AF37))
                ),
                shape = RoundedCornerShape(2.dp)
            )
            .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
    )
}

@Composable
fun AddMemberDialog(title: String, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Color(0xFFD4AF37)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Year of Birth") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, dob) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))
            ) {
                Text("Add to Lineage", color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        },
        containerColor = Color(0xFF1A1A1A)
    )
}

val OvalShape = GenericShape { size, _ ->
    addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
}
