package com.educore.director

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.educore.director.ui.DirectorViewModel
import com.educore.director.ui.screens.DirectorLoginScreen
import com.educore.director.ui.screens.DirectorShell
import com.educore.director.ui.theme.DirectorTheme

class MainActivity : ComponentActivity() {
    private val vm: DirectorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val state by vm.uiState.collectAsState()

            LaunchedEffect(state.session.isAuthenticated, state.darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (state.session.isAuthenticated || state.darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            var lastBackMs by remember { mutableLongStateOf(0L) }
            BackHandler(enabled = true) {
                if (state.session.isAuthenticated && vm.handleBackPress()) return@BackHandler
                val now = System.currentTimeMillis()
                if (now - lastBackMs < 2000L) finish()
                else {
                    lastBackMs = now
                    Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }

            DirectorTheme(darkTheme = state.darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (!state.session.isAuthenticated) {
                        DirectorLoginScreen(state, vm)
                    } else {
                        DirectorShell(state, vm)
                    }
                }
            }
        }
    }
}
