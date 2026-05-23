package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.LiveClass
import com.example.ui.viewmodel.KingdomViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveClassesScreen(
    viewModel: KingdomViewModel,
    userEmail: String,
    modifier: Modifier = Modifier
) {
    val activeLiveClass by viewModel.activeLiveClass.collectAsState()
    val liveChatMessages by viewModel.liveChatFlow.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()
    
    val context = LocalContext.current
    var inputMessage by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var votedPollIdx by remember { mutableStateBy { -1 } }
    var handRaised by remember { mutableStateOf(false) }

    // Scroll to bottom of chat whenever messages list increments
    LaunchedEffect(liveChatMessages.size) {
        if (liveChatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(liveChatMessages.size - 1)
        }
    }

    if (isOfflineMode) {
        // RENDER OFFLINE EMPTY STATS BLOCK
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("no_live_session_view"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.TvOff,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Live Hub is Offline",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You are currently in Offline Mode. Live interactive masterclasses require a stable online network connection.\n\nDisable Offline Mode in your Saved Treasury to attend active lecture rooms and live chat with instructors!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else if (activeLiveClass == null) {
        // RENDER LIST OF ONLINE CLASSES
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("no_live_session_view"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.Tv,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Welcome to Live ClassRooms!",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select an ongoing stream on your Dashboard to join a live lecture with sliding whiteboards and rolling chats.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        val liveSession = activeLiveClass!!

        Column(
            modifier = modifier
                .fillMaxSize()
                .testTag("classroom_active_view")
        ) {
            // 1. Live Instructor Stream Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = liveSession.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            text = "${liveSession.tutor} • ${liveSession.subject}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                
                IconButton(
                    onClick = { viewModel.exitLiveClass() },
                    modifier = Modifier.testTag("exit_classroom_btn")
                ) {
                    Icon(Icons.Rounded.CallEnd, contentDescription = "Exit Board Room", tint = Color.Red)
                }
            }

            // 2. Interactive Whiteboard Screen Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(Color(0xFF0F172A)) // dark screen
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Whiteboard header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "👑 CONCEPT KINGDOM VIRTUAL STUDY-BOARD",
                            color = Color.Yellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.toggleMute() },
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Rounded.VolumeMute else Icons.Rounded.VolumeUp,
                                    contentDescription = "Mute session",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Simulated sliding diagram or equations
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1E293B),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "CONCEPT NOTE: GAUSSLAW INSIGHT",
                                    color = Color.Cyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "∮ E • dA = Qin / ε0 (Electric Flux)",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Electric flux depends ONLY on internally enclosed charge!",
                                    color = Color.White.copy(alpha = 0.3f),
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Active Controls Row (Raise Hand, Ask Poll)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { 
                                    handRaised = !handRaised
                                    val prompt = if (handRaised) "You raised your hand. Instructor has been signaled to unmute you." else "Hand lowered"
                                    Toast.makeText(context, prompt, Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (handRaised) MaterialTheme.colorScheme.tertiary else Color.White.copy(alpha = 0.2f),
                                    contentColor = if (handRaised) Color.Black else Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Rounded.PanTool, null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Raise Hand", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            "👩‍🎓 150+ Students Connected",
                            color = Color.Green,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. Doubt Solver Live Poll
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "💡 CLASSROOM LIVE POLL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Is the electric field zero inside a hollow conducting sphere with a charge Q on its outer container?",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Yes, Always", "No, depends on outer volume").forEachIndexed { idx, value ->
                            val isVoted = votedPollIdx == idx
                            ElevatedButton(
                                onClick = { 
                                    votedPollIdx = idx
                                    Toast.makeText(context, "Vote registered! Internal electric field is zero (Gauss Law).", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isVoted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(text = value, fontSize = 10.sp, color = if (isVoted) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // 4. Doubt Rolling Chats queue
            Text(
                text = "Live Student Doubts Chat",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(liveChatMessages) { msg ->
                    ChatBubble(msg)
                }
            }

            // 5. Input Field bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Ask a learning doubt to Dr. Vikram...", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("submit_doubt_field"),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (inputMessage.isNotBlank()) {
                            viewModel.sendLiveComment(inputMessage, userEmail)
                            inputMessage = ""
                        }
                    })
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputMessage.isNotBlank()) {
                            viewModel.sendLiveComment(inputMessage, userEmail)
                            inputMessage = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("send_doubt_btn")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Send doubt comment", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(msg: com.example.ui.viewmodel.LiveChatMessage) {
    val bubbleColor = when (msg.role) {
        "TEACHER" -> Color(0xFFFDE8E8) // Soft teacher reddish
        "MODERATOR" -> Color(0xFFFFF7ED) // Orange warning-mod
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    }

    val senderColor = when (msg.role) {
        "TEACHER" -> Color(0xFF9B1C1C)
        "MODERATOR" -> Color(0xFF9A3412)
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.role == "STUDENT") Arrangement.Start else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(bubbleColor)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = msg.sender,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = senderColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(senderColor.copy(alpha = 0.15f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = msg.role,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = senderColor
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = msg.timestamp, fontSize = 8.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = msg.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
fun <T> mutableStateBy(init: () -> T): MutableState<T> = mutableStateOf(init())
