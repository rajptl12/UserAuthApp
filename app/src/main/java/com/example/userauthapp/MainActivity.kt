@file:OptIn(ExperimentalAnimationApi::class)

package com.example.userauthapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.userauthapp.ui.screens.LoginScreen
import com.example.userauthapp.ui.screens.SignUpScreen
import com.example.userauthapp.ui.theme.UserAuthAppTheme
import com.example.userauthapp.viewmodel.AuthViewModel
import androidx.compose.animation.ExperimentalAnimationApi

import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UserAuthAppTheme {
                val viewModel: AuthViewModel = viewModel()
                var currentScreen by remember { mutableStateOf("loading") }
                var loggedInUser by remember { mutableStateOf("") }

                // Observe remember-me and current user state
                val rememberMe by viewModel.rememberMe.collectAsState()
                val currentUser by viewModel.currentUser.collectAsState()

                // Decide start screen based on remember-me
                LaunchedEffect(rememberMe, currentUser) {
                    delay(600) // optional small splash delay
                    currentScreen = if (rememberMe && currentUser != null) {
                        loggedInUser = currentUser!!
                        "welcome"
                    } else {
                        "login"
                    }
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally { fullWidth -> fullWidth } + fadeIn(animationSpec = tween(300)) with
                                    slideOutHorizontally { fullWidth -> -fullWidth } + fadeOut(animationSpec = tween(300))
                        },
                        label = "screenTransition"
                    ) { screen ->
                        when (screen) {
                            "loading" -> LoadingScreen()

                            "login" -> LoginScreen(
                                viewModel = viewModel,
                                onNavigateToSignUp = { currentScreen = "signup" },
                                onLoginSuccess = {
                                    loggedInUser = it
                                    currentScreen = "welcome"
                                }
                            )

                            "signup" -> SignUpScreen(
                                viewModel = viewModel,
                                onNavigateToLogin = { currentScreen = "login" }
                            )

                            "welcome" -> WelcomeScreen(
                                username = loggedInUser,
                                onLogout = {
                                    viewModel.logout()
                                    loggedInUser = ""
                                    currentScreen = "login"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f)

    Button(
        onClick = {
            pressed = true
            onClick()
        },
        modifier = modifier.scale(scale),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(text, color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
fun WelcomeScreen(username: String, onLogout: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = username,
                    transitionSpec = { fadeIn(animationSpec = tween(500)) with fadeOut(animationSpec = tween(500)) }
                ) { name ->
                    Text(
                        text = "🎉 Welcome, $name! 🎉",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedButton(
                    text = "Logout",
                    onClick = { onLogout() }
                )
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}
