package com.example.moodmusicapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SignUpScreen {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }
}
@Composable
fun SignUpScreen(onSignUpSuccess: () -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Create Account", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password (min 8 characters)") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null)
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        when {
                            username == "admin" -> {
                                errorMessage = "You can't sign up as admin."
                            }
                            username.isBlank() && password.isBlank() -> {
                                errorMessage = "Invalid signup, please try again!"
                            }
                            username.isBlank() -> {
                                errorMessage = "Username is required."
                            }
                            password.isBlank() -> {
                                errorMessage = "Enter password."
                            }
                            password.length < 8 -> {
                                errorMessage = "Password must be at least 8 characters."
                            }
                            else -> {
                                val sharedPref = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                                val usersJson = sharedPref.getString("users", "{}")
                                val usersObj = JSONObject(usersJson ?: "{}")

                                if (usersObj.has(username)) {
                                    errorMessage = "Username already exists!"
                                } else {
                                    usersObj.put(username, password)
                                    sharedPref.edit()
                                        .putString("users", usersObj.toString())
                                        .putString("username", username)
                                        .putString("password", password)
                                        .apply()

                                    Toast.makeText(context, "Sign Up Successful", Toast.LENGTH_SHORT).show()
                                    onSignUpSuccess()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Sign Up")
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onSignUpSuccess) {
                    Text("Already have an account? Log In")
                }
            }
        }
    }
}
