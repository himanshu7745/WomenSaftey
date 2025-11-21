package com.example.womensaftey.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.womensaftey.R
import com.example.womensaftey.network.DataStoreManager
import com.example.womensaftey.network.RetrofitClient
import com.example.womensaftey.ui.theme.WomenSafteyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


class CreatePasswordActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WomenSafteyTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    TopAppBarAndroid()
                }
            }
        }
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TopAppBarAndroid() {
        val activity = LocalContext.current as Activity
        val context = LocalContext.current

        val dataStore = remember { DataStoreManager(context) }
        val api = remember { RetrofitClient.getInstance(dataStore) }

        var phone by remember { mutableStateOf("") }

        // Load phone from DataStore
        LaunchedEffect(Unit) {
            dataStore.userPhone.collect { saved ->
                if (!saved.isNullOrEmpty()) phone = saved
            }
        }

        var firstPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        val popinsFamily = FontFamily(
            Font(R.font.popins_medium, FontWeight.Medium),
            Font(R.font.popins_regular, FontWeight.Normal),
            Font(R.font.popins_italic, FontWeight.SemiBold, FontStyle.Italic),
            Font(R.font.popins_light, FontWeight.Medium)
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Password") },
                    navigationIcon = {
                        IconButton(onClick = { activity.finish() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) {
            Column(modifier = Modifier.padding(it)) {

                Column(
                    modifier = Modifier
                        .padding(25.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        "Create Password",
                        fontFamily = popinsFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.padding(12.dp))

                    TextField(
                        value = firstPassword,
                        label = { Text("Enter new password") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        onValueChange = { firstPassword = it },
                        textStyle = TextStyle(fontFamily = popinsFamily)
                    )

                    Spacer(Modifier.padding(12.dp))

                    TextField(
                        value = confirmPassword,
                        label = { Text("Re-enter password") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        onValueChange = { confirmPassword = it },
                        textStyle = TextStyle(fontFamily = popinsFamily)
                    )

                    Spacer(Modifier.padding(12.dp))

                    error?.let {
                        Text(it, color = Color.Red, fontFamily = popinsFamily)
                    }

                    ElevatedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (firstPassword.length < 6) {
                                error = "Password must be at least 6 characters"
                                return@ElevatedButton
                            }
                            if (firstPassword != confirmPassword) {
                                error = "Passwords do not match"
                                return@ElevatedButton
                            }

                            loading = true
                            error = null

                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val res = api.setPassword(
                                        mapOf(
                                            "phone" to phone,
                                            "password" to firstPassword
                                        )
                                    )

                                    if (res.success) {
                                        withContext(Dispatchers.Main) {
                                            val i = Intent(activity, DashboardActivity::class.java)
                                            activity.startActivity(i)
                                        }
                                    } else {
                                        withContext(Dispatchers.Main) {
                                            error = "Could not update password"
                                        }
                                    }

                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        error = "Error: ${e.message}"
                                    }
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(83, 15, 64))
                    ) {
                        Text(
                            text = if (loading) "Saving..." else "Continue",
                            fontSize = 22.sp,
                            color = Color.White,
                            fontFamily = popinsFamily
                        )
                    }
                }
            }
        }
    }

}

