package com.example.kidroots.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kidroots.viewmodel.AuthState
import com.example.kidroots.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel = viewModel(),
    onNavigateToRole: (String) -> Unit
) {
    var isSignup by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("parent") }

    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            val user = (authState as AuthState.Success).user
            onNavigateToRole(user.role)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(400.dp)
                .padding(24.dp)
                .shadow(elevation = 20.dp, shape = RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(32.dp)
        ) {
            Text(
                text = "KidRoots",
                color = Color(0xFF6B6BD6),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isSignup) "Create Account" else "Welcome Back",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A2E)
            )
            Text(
                text = if (isSignup) "Join KidRoots to support your child's growth journey" else "Sign in to continue to your dashboard",
                fontSize = 14.sp,
                color = Color(0xFF888888)
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (isSignup) {
                InputField(label = "Full Name", value = name, onValueChange = { name = it }, placeholder = "Enter your full name")
                Spacer(modifier = Modifier.height(16.dp))
            }

            InputField(label = "Email", value = email, onValueChange = { email = it }, placeholder = "your@email.com", keyboardType = KeyboardType.Email)
            Spacer(modifier = Modifier.height(16.dp))
            
            InputField(label = "Password", value = password, onValueChange = { password = it }, placeholder = "Min 6 characters", isPassword = true)
            Spacer(modifier = Modifier.height(16.dp))

            if (isSignup) {
                Text("I am a...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF555555))
                Spacer(modifier = Modifier.height(8.dp))
                RoleSelectionRow(selectedRole, onRoleSelect = { selectedRole = it })
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (authState is AuthState.Error) {
                Text(
                    text = (authState as AuthState.Error).message,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(Color(0xFFFFF0F0), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                )
            }

            val isSubmitting = authState is AuthState.Loading
            Button(
                onClick = {
                    if (isSignup) {
                        authViewModel.signup(email, password, name, selectedRole)
                    } else {
                        authViewModel.login(email, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(colors = listOf(Color(0xFF6B6BD6), Color(0xFF8B5CF6))),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSubmitting) "Please wait..." else if (isSignup) "Create Account" else "Sign In",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = if (isSignup) "Already have an account? Sign in" else "New here? Create account",
                color = Color(0xFF6B6BD6),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        isSignup = !isSignup
                        authViewModel.resetState()
                    }
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    Column {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF555555))
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFAFAFA),
                unfocusedContainerColor = Color(0xFFFAFAFA),
                focusedBorderColor = Color(0xFF6B6BD6),
                unfocusedBorderColor = Color(0xFFE0E0E0)
            )
        )
    }
}

@Composable
fun RoleSelectionRow(selectedRole: String, onRoleSelect: (String) -> Unit) {
    val roles = listOf(
        Pair("parent", "Parent \uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67"),
        Pair("child", "Child \uD83E\uDDF2"),
        Pair("expert", "Expert \uD83E\uDE7A")
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        roles.forEach { (value, label) ->
            val isSelected = selectedRole == value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(2.dp, if (isSelected) Color(0xFF6B6BD6) else Color(0xFFE0E0E0), RoundedCornerShape(10.dp))
                    .background(if (isSelected) Color(0xFFF0EFFF) else Color.White)
                    .clickable { onRoleSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Color(0xFF6B6BD6) else Color(0xFF666666),
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
