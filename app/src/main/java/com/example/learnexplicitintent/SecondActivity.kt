package com.example.learnexplicitintent

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.learnexplicitintent.ui.theme.LearnExplicitIntentTheme

class SecondActivity : ComponentActivity() {

    private val chatHistory = mutableStateListOf<Message>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.getParcelableArrayListExtra<Message>(MainActivity.CHAT_HISTORY)?.let {
            chatHistory.addAll(it)
        }

        setContent {
            LearnExplicitIntentTheme {
                SecondScreen(chatHistory = chatHistory) { message ->
                    chatHistory.add(message)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun SecondScreen(
        chatHistory: List<Message>,
        onMessageSent: (Message) -> Unit
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(id = R.string.user_2)) },
                    actions = {
                        Button(onClick = {
                            val intent = Intent(this@SecondActivity, MainActivity::class.java).apply {
                                putParcelableArrayListExtra(MainActivity.CHAT_HISTORY, ArrayList(chatHistory))
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            startActivity(intent)
                        }) {
                            Text(stringResource(id = R.string.switch_to_user_1))
                        }
                    }
                )
            }
        ) { paddingValues ->
            ChatScreen(
                modifier = Modifier.padding(paddingValues),
                userName = USER_2,
                messages = chatHistory,
                onSendMessage = onMessageSent
            )
        }
    }

    companion object {
        const val USER_2 = "User 2"
    }
}
