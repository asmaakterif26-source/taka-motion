package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.TakaMotionApp
import java.io.File

class MainActivity : ComponentActivity() {

    private var hasCrashRecoveryLog by mutableStateOf(false)
    private var resumeTriggerCount by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val crashFile = File(filesDir, "last_crash.log")
        hasCrashRecoveryLog = crashFile.exists()

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                crashFile.writeText(
                    "${System.currentTimeMillis()}\n${throwable.stackTraceToString().take(4000)}"
                )
            }
            previousHandler?.uncaughtException(thread, throwable)
        }

        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTriggerCount++
            }
        })

        setContent {
            TakaMotionApp(
                resumeTriggerCount = resumeTriggerCount,
                hasCrashRecoveryBanner = hasCrashRecoveryLog,
                onDismissCrashRecovery = {
                    runCatching { crashFile.delete() }
                    hasCrashRecoveryLog = false
                },
                onPinSecurityChanged = { pinEnabled ->
                    if (pinEnabled) {
                        window.setFlags(
                            WindowManager.LayoutParams.FLAG_SECURE,
                            WindowManager.LayoutParams.FLAG_SECURE
                        )
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }
            )
        }
    }
}
