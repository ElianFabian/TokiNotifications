package com.elianfabian.toki.sample

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Text
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.elianfabian.toki.Toki

private enum class Page { Playground, Composer, Inspector }

public class MainActivity : ComponentActivity() {
    private val model: PlaygroundViewModel by viewModels {
        viewModelFactory {
            initializer {
                PlaygroundViewModel(app = application, savedState = createSavedStateHandle(), toki = Toki.getInstance())
            }
        }
    }
    private var needsPermission by mutableStateOf(false)
    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        needsPermission = !granted
        model.permissionResult(granted)
    }

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sampleContext = applicationContext
        notificationWorker.execute { sampleContext.registerExternalSampleChannel() }
        enableEdgeToEdge()
        setContent {
            val selectedChat by model.selectedChat.collectAsStateWithLifecycle()
            val events by model.events.collectAsStateWithLifecycle(initialValue = "")
            var page by rememberSaveable { mutableStateOf(Page.Playground) }
            BackHandler(page != Page.Playground) { page = Page.Playground }
            SampleTheme {
                if (page == Page.Composer) {
                    val feedback by model.composerFeedback.collectAsStateWithLifecycle()
                    ComposerScreen(
                        feedback = feedback,
                        onPost = model::postCustomNotification,
                        onCancel = model::cancelCustomNotification,
                        onBack = { page = Page.Playground },
                    )
                } else if (page == Page.Inspector) {
                    val snapshot by model.inspector.collectAsStateWithLifecycle(initialValue = null)
                    val lookup by model.channelLookup.collectAsStateWithLifecycle()
                    LifecycleResumeEffect(Unit) {
                        model.refreshInspector()
                        onPauseOrDispose { }
                    }
                    InspectorScreen(
                        state = snapshot,
                        lookup = lookup,
                        onRefresh = model::refreshInspector,
                        onPost = model::postTestMessage,
                        onCancel = model::cancelEntry,
                        onLookup = model::lookupChannelOrGroup,
                        onSettings = ::openChannelNotificationSettings,
                        onAppSettings = ::openAppNotificationSettings,
                        onBack = { page = Page.Playground },
                    )
                } else PlaygroundScreen(
                    selectedChat = selectedChat,
                    events = events,
                    needsPermission = needsPermission,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onSelectChat = model::selectChat,
                    onPostChat = model::postChat,
                    onCancelChat = model::cancelChat,
                    onPostReminder = model::postReminder,
                    onClear = model::clearHistory,
                    onInspect = { page = Page.Inspector },
                    onCompose = { page = Page.Composer },
                    onPostBubble = model::postChatBubble,
                    onPostGroup = model::postGroupDemo,
                    onCancelGroup = model::cancelGroupDemo,
                )
            }
        }
    }

    protected override fun onResume() {
        super.onResume()
        needsPermission = Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    }

    private fun openAppNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= 26) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
        }
        openSettings(intent)
    }

    private fun openChannelNotificationSettings(channelId: String) {
        if (Build.VERSION.SDK_INT < 26) {
            openAppNotificationSettings()
            return
        }
        openSettings(
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                .putExtra(Settings.EXTRA_CHANNEL_ID, channelId),
        )
    }

    private fun openSettings(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Settings are unavailable", Toast.LENGTH_SHORT).show()
        }
    }
}

public class BubbleChatActivity : ComponentActivity() {
    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val chat = intent.getStringExtra(CHAT) ?: run {
            finish()
            return
        }
        setContent {
            SampleTheme {
                Screen("Chat with $chat") {
                    Text(BUBBLE_MESSAGE)
                }
            }
        }
    }
}

public class DetailActivity : ComponentActivity() {
    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val chat = intent.getStringExtra(CHAT) ?: run {
            finish()
            return
        }
        if (savedInstanceState == null) record("Opened chat $chat")
        setContent {
            SampleTheme { DetailScreen(chat, onBack = ::finish) }
        }
    }
}
