package com.example.learnexplicitintent

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.learnexplicitintent.ui.theme.LearnExplicitIntentTheme

class MainActivity : ComponentActivity() {

    private val chatHistory = mutableStateListOf<Message>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)

        setContent {
            LearnExplicitIntentTheme {
                MainScreen(chatHistory = chatHistory) { message ->
                    chatHistory.add(message)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.getParcelableArrayListExtra<Message>(CHAT_HISTORY)?.let {
            chatHistory.clear()
            chatHistory.addAll(it)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun MainScreen(
        chatHistory: List<Message>,
        onMessageSent: (Message) -> Unit
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(id = R.string.user_1)) },
                    actions = {
                        Button(onClick = {
                            val intent = Intent(this@MainActivity, SecondActivity::class.java).apply {
                                putParcelableArrayListExtra(CHAT_HISTORY, ArrayList(chatHistory))
                            }
                            startActivity(intent)
                        }) {
                            Text(stringResource(id = R.string.switch_to_user_2))
                        }
                    }
                )
            }
        ) {
            paddingValues ->
            ChatScreen(
                modifier = Modifier.padding(paddingValues),
                userName = USER_1,
                messages = chatHistory,
                onSendMessage = onMessageSent
            )
        }
    }

    companion object {
        const val CHAT_HISTORY = "chat_history"
        const val USER_1 = "User 1"
    }
}

@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    userName: String,
    messages: List<Message>,
    onSendMessage: (Message) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            reverseLayout = true
        ) {
            items(messages.reversed()) {
                message ->
                MessageBubble(message = message, currentUsername = userName)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(id = R.string.type_a_message)) },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (text.isNotBlank()) {
                    onSendMessage(Message(text, userName))
                    text = ""
                }
            }) {
                Text(stringResource(id = R.string.send))
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message, currentUsername: String) {
    val isCurrentUser = message.sender == currentUsername
    val alignment = if (isCurrentUser) Alignment.CenterEnd else Alignment.CenterStart
    val backgroundColor = if (isCurrentUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.align(alignment),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(backgroundColor)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column {
                    Text(
                        text = message.sender,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = message.text,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
