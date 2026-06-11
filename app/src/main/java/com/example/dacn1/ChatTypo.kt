package com.example.dacn1

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.dacn1.model.Conversation
import com.example.dacn1.viewmodel.ChatViewModel
import com.zegocloud.uikit.service.defines.ZegoUIKitUser
import com.zegocloud.uikit.prebuilt.call.invite.widget.ZegoSendCallInvitationButton

// 🔥 HÀM EXTENSION ĐỂ LẤY ACTIVITY AN TOÀN TRONG COMPOSE
fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun DraggableChatButton(
    chatViewModel: ChatViewModel,
    isPatient: Boolean
) {

    var isChatOpen by remember { mutableStateOf(false) }

    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val conversations by chatViewModel.conversations.collectAsState()
    val unreadCount = conversations.count {
        if (isPatient) it.unreadByPatient else it.unreadByDoctor
    }

    val selectedConversation by chatViewModel.selectedConversation.collectAsState()

    LaunchedEffect(selectedConversation) {
        if (selectedConversation != null) {
            isChatOpen = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {

        val screenWidth = constraints.maxWidth.toFloat()
        val screenHeight = constraints.maxHeight.toFloat()

        val buttonSize = 140f
        val margin = 40f

        LaunchedEffect(Unit) {
            chatViewModel.listenConversations(isPatient)

            offsetX = screenWidth - buttonSize - margin
            offsetY = screenHeight - buttonSize - 200f
        }

        if (isChatOpen) {
            ChatBox(
                chatViewModel = chatViewModel,
                isPatient = isPatient,
                onClose = { isChatOpen = false }
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
        ) {

            FloatingActionButton(
                onClick = { isChatOpen = !isChatOpen },
                modifier = Modifier.pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()

                        offsetX = (offsetX + dragAmount.x)
                            .coerceIn(0f, screenWidth - buttonSize)

                        offsetY = (offsetY + dragAmount.y)
                            .coerceIn(0f, screenHeight - buttonSize)
                    }
                },
                containerColor = Color(0xFF0084FF)
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
            }

            if (unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)
                        .background(Color.Red, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBox(
    chatViewModel: ChatViewModel,
    isPatient: Boolean,
    onClose: () -> Unit
) {

    val conversations by chatViewModel.conversations.collectAsState()
    val selectedConversation by chatViewModel.selectedConversation.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f)) // Trải nền đen trước
            .padding(bottom = 110.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClose() }
    ) {

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .width(320.dp)
                .height(420.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                // 🔥 CHẶN CLICK lọt xuống dưới khi bấm vào vùng trắng của khung chat
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {

            if (selectedConversation == null) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0084FF))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isPatient) "Danh sách Bác sĩ" else "Danh sách Bệnh nhân",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    // Nút X để đóng
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Đóng",
                            tint = Color.White
                        )
                    }
                }

                LazyColumn {
                    items(conversations) { convo ->
                        ChatUserItem(convo, isPatient) {
                            chatViewModel.selectConversation(convo)
                            chatViewModel.markAsRead(isPatient)
                        }
                    }
                }

            } else {
                ChatDetail(
                    conversation = selectedConversation!!,
                    chatViewModel = chatViewModel,
                    isPatient = isPatient,
                    // Nút Back quay về danh sách
                    onBack = {
                        chatViewModel.selectConversation(null)
                    }
                )
            }
        }
    }
}

@Composable
fun ChatDetail(
    conversation: Conversation,
    chatViewModel: ChatViewModel,
    isPatient: Boolean,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val messages by chatViewModel.messages.collectAsState()
    var message by remember { mutableStateOf("") }

    val myId = chatViewModel.getMyId()

    val receiverId = if (isPatient)
        conversation.doctorId
    else
        conversation.patientId

    Column(modifier = Modifier.fillMaxSize()) {

        // 🔥 HEADER CHI TIẾT CHAT
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0084FF))
                .padding(vertical = 4.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 🔥 NÚT BACK
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Text(
                text = if (isPatient)
                    conversation.doctorName ?: ""
                else
                    conversation.patientName ?: "",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )

            if (!isPatient) {
                val targetUserId = conversation.patientId ?: ""
                val targetUserName = conversation.patientName ?: "Bệnh nhân"

                if (targetUserId.isNotEmpty()) {
                    AndroidView(
                        factory = { ctx ->
                            ZegoSendCallInvitationButton(ctx).apply {
                                setIsVideoCall(true)
                                setInvitees(listOf(ZegoUIKitUser(targetUserId, targetUserName)))
                                setTimeout(20)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .padding(8.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(10.dp),
            reverseLayout = true
        ) {
            items(messages.reversed()) { msg ->
                ChatBubble(
                    text = msg.content,
                    isMe = msg.senderId == myId
                )
            }
        }

        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = message,
                textStyle = NormalText,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Nhập tin nhắn", style = NormalText) }
            )

            IconButton(
                onClick = {
                    if (receiverId.isNullOrEmpty()) return@IconButton

                    chatViewModel.sendMessage(
                        receiverId = receiverId,
                        content = message,
                        isPatient = isPatient
                    )

                    message = ""
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
            }
        }
    }
}

@Composable
fun ChatBubble(text: String, isMe: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .background(
                    if (isMe) Color(0xFF0084FF) else Color(0xFFEFEFEF),
                    RoundedCornerShape(16.dp)
                )
                .padding(10.dp)
        ) {
            Text(text, style = NormalText, color = if (isMe) Color.White else Color.Black)
        }
    }
}

@Composable
fun ChatUserItem(convo: Conversation, isPatient: Boolean, onClick: () -> Unit) {

    val hasUnread = if (isPatient)
        convo.unreadByPatient
    else
        convo.unreadByDoctor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(id = R.drawable.usercolor), // Đổi lại tên drawable nếu cần
            contentDescription = null,
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
        )

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {

            Text(
                text = if (isPatient)
                    convo.doctorName ?: ""
                else
                    convo.patientName ?: "",
                fontWeight = FontWeight.Bold,
                style = NormalText
            )

            Text(
                text = convo.lastMessage ?: "",
                color = Color.Gray,
                style = NormalText,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        if (hasUnread) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(Color.Red, CircleShape)
            )
        }
    }
}