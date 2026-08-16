package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.data.local.ActivationManager
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.DeviceMode
import com.example.ui.screens.DeviceSelectionDialog
import com.example.ui.screens.MainTvApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val activationManager = ActivationManager(applicationContext)

        setContent {
            MyApplicationTheme {
                val isActivated by activationManager.isActivated.collectAsState()
                val hasSelectedDevice by activationManager.hasSelectedDeviceMode.collectAsState()
                val currentDeviceModeStr by activationManager.deviceMode.collectAsState()

                if (!hasSelectedDevice) {
                    DeviceSelectionDialog(
                        currentSelection = if (currentDeviceModeStr == "PHONE_MOBILE") DeviceMode.PHONE_MOBILE else DeviceMode.TV_SCREEN,
                        onConfirm = { chosenMode ->
                            activationManager.saveDeviceMode(chosenMode == DeviceMode.TV_SCREEN)
                        }
                    )
                } else {
                    Crossfade(
                        targetState = isActivated,
                        animationSpec = tween(400),
                        label = "activation_transition",
                        modifier = Modifier.fillMaxSize()
                    ) { activated ->
                        if (activated) {
                            MainTvApp(
                                activationManager = activationManager,
                                onDeactivate = {
                                    // Returns to activation screen
                                }
                            )
                        } else {
                            ActivationScreen(
                                onActivationSuccess = { code, plan ->
                                    activationManager.saveActivation(code, plan)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
