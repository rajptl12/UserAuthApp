package com.example.userauthapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.tooling.parseSourceInformation
import androidx.compose.ui.draw.scale
import com.example.userauthapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToSignUp: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val userExists = viewModel.isUserRegistered()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Login",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password  },
            label = { Text("Password") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
            visualTransformation = if (parseSourceInformation()) (keyboardType. Password)
        )

        Spacer(modifier = Modifier.height(8.dp))


        AnimatedVisibility(
            visible = errorMessage.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedButton(
            text = "Login",
            onClick = {
                if (!userExists) {
                    errorMessage = "No user registered. Please sign up."
                    return@AnimatedButton
                }
                val success = viewModel.validateLogin(username, password)
                if (success) {
                    errorMessage = ""
                    onLoginSuccess(username)
                } else {
                    errorMessage = "Invalid username or password"
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))
        Spacer(modifier = Modifier.height (height= 8.dp))

        AnimatedButton(
            text = "Go to Sign Up",
            onClick = onNavigateToSignUp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ✅ FIXED AnimatedButton (no @Composable inside onClick)
@Composable
fun AnimatedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var clicked by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (clicked) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )

    val coroutineScope = rememberCoroutineScope()

    Button(
        onClick = {
            clicked = true
            onClick()
            coroutineScope.launch {
                kotlinx.coroutines.delay(150)
                clicked = false
            }
        },
        modifier = modifier.scale(scale)
    ) {
        Text(text)
    }
}
