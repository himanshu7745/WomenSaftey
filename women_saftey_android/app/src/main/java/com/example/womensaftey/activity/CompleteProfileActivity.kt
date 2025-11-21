package com.example.womensaftey.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.womensaftey.ui.theme.WomenSafteyTheme
import com.example.womensaftey.network.RetrofitClient
import com.example.womensaftey.network.DataStoreManager
import com.example.womensaftey.network.ApiService
import kotlinx.coroutines.*


class CompleteProfileActivity : ComponentActivity() {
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

        var name by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf<String?>(null) }

        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        // Read phone from DataStore (saved during OTP verification)
        val phoneFlow = dataStore.accessToken
        var phone by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            dataStore.accessToken.collect { /* ignore */ }
            dataStore.refreshToken.collect { /* ignore */ }
        }

        LaunchedEffect(Unit) {
            dataStore.userPhone.collect { saved ->
                if (!saved.isNullOrEmpty()) {
                    phone = saved
                }
            }
        }

        val popinsFamily = FontFamily(
            Font(R.font.popins_medium, FontWeight.Medium),
            Font(R.font.popins_regular, FontWeight.Normal),
            Font(R.font.popins_italic, FontWeight.SemiBold, FontStyle.Italic),
            Font(R.font.popins_light, FontWeight.Medium)
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Profile") },
                    colors = TopAppBarDefaults.topAppBarColors(),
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
                    Text("Complete Profile", fontSize = 20.sp, fontFamily = popinsFamily)

                    Spacer(Modifier.padding(12.dp))

                    TextField(
                        value = name,
                        label = { Text("Enter Your Name") },
                        modifier = Modifier.fillMaxWidth(),
                        onValueChange = { name = it },
                        textStyle = TextStyle(fontSize = 15.sp, fontFamily = popinsFamily)
                    )

                    Spacer(Modifier.padding(12.dp))

                    Text("Choose Gender", fontSize = 15.sp, fontFamily = popinsFamily)

                    Spacer(Modifier.padding(8.dp))

                    SelectableChips(
                        onGenderSelected = { g -> gender = g }
                    )

                    Spacer(Modifier.padding(12.dp))

                    error?.let {
                        Text(it, color = Color.Red)
                    }

                    ElevatedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (name.isBlank()) {
                                error = "Enter name"
                                return@ElevatedButton
                            }
                            if (gender == null) {
                                error = "Select gender"
                                return@ElevatedButton
                            }

                            loading = true
                            error = null

                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val res = api.register(
                                        mapOf(
                                            "phone" to phone,
                                            "name" to name,
                                            "gender" to gender!!
                                        )
                                    )

                                    if (res.success) {
                                        withContext(Dispatchers.Main) {
                                            val intent = Intent(activity, CreatePasswordActivity::class.java)
                                            intent.putExtra("NAME", name)
                                            activity.startActivity(intent)
                                        }
                                    } else {
                                        withContext(Dispatchers.Main) {
                                            error = "Registration failed"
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(83, 15, 64)
                        )
                    ) {
                        Text(
                            text = if (loading) "Saving..." else "Continue",
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }


    @Composable
    fun SelectableChips(onGenderSelected: (String) -> Unit) {
        var selectedChip by remember { mutableStateOf<ChipType?>(null) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssistChipExample(
                text = "Male",
                icon = Icons.Default.AccountCircle,
                selected = selectedChip == ChipType.MALE,
                onSelected = {
                    selectedChip = ChipType.MALE
                    onGenderSelected("Male")
                }
            )

            AssistChipExample(
                text = "Female",
                icon = Icons.Default.Face,
                selected = selectedChip == ChipType.FEMALE,
                onSelected = {
                    selectedChip = ChipType.FEMALE
                    onGenderSelected("Female")
                }
            )

            AssistChipExample(
                text = "Others",
                icon = Icons.Default.AccountBox,
                selected = selectedChip == ChipType.OTHERS,
                onSelected = {
                    selectedChip = ChipType.OTHERS
                    onGenderSelected("Others")
                }
            )
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AssistChipExample(
        text: String,
        icon: ImageVector,
        selected: Boolean,
        onSelected: () -> Unit
    ) {

        FilterChip(
            onClick = {
                onSelected()
                      },
            label = {
                Text(text)
            },

            selected = selected,
            leadingIcon = if (selected) {
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Done icon",
                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                    )
                }
            } else {
                null
            },
        )
    }

    enum class ChipType {
        MALE, FEMALE, OTHERS
    }


}


