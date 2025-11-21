package com.example.womensaftey.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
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
import com.example.womensaftey.network.ApiService
import com.example.womensaftey.network.DataStoreManager
import com.example.womensaftey.network.RetrofitClient
import com.example.womensaftey.ui.theme.WomenSafteyTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var api: ApiService
    private lateinit var dataStore: DataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dataStore = DataStoreManager(this)
        api = RetrofitClient.getInstance(dataStore)

        setContent {
            WomenSafteyTheme {
                Surface(Modifier.fillMaxSize()) {
                    TopAppBarAndroid(api, dataStore)
                }
            }
        }
    }
}




@SuppressLint("NewApi")
@Composable
fun LoginForm(api: ApiService, dataStore: DataStoreManager) {

    val activity = LocalContext.current as Activity
    var phone by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column {

        TextField(
            value = phone,
            label = { Text("Mobile Number") },
            onValueChange = { phone = it },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(Modifier.height(12.dp))

        ElevatedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (phone.length < 10) {
                    error = "Enter valid mobile number"
                    return@ElevatedButton
                }

                loading = true
                error = null

                // Hit request-otp API
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val response = api.requestOtp(
                            mapOf("phone" to phone)
                        )

                        if (response.success) {
                            withContext(Dispatchers.Main) {
                                val intent = Intent(activity, OtpVerficationActivity::class.java)
                                intent.putExtra("NUMBER", phone)
                                activity.startActivity(intent)
                            }
                        } else {
                            error = "Server rejected OTP request"
                        }

                    } catch (e: Exception) {
                        error = "Network error: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            }
        ) {
            Text(if (loading) "Please wait..." else "Continue")
        }

        error?.let {
            Text(it, color = Color.Red)
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarAndroid(api: ApiService, dataStore: DataStoreManager) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Women Safety App") }) }
    ) {
        Column(modifier = Modifier.padding(it)) {
            Column(modifier = Modifier.padding(25.dp)) {
                Text("Sign up / Login")
                Text("Enter your Mobile Number")
                LoginForm(api, dataStore)
                HorizontalLayoutWithLinesAndText()
                GoogleSignInButton()
                termsAndConditions()
            }
        }
    }
}



@Composable
fun termsAndConditions(){
    val popinsFamily = FontFamily(
        Font(R.font.popins_medium, FontWeight.Medium),
        Font(R.font.popins_regular, FontWeight.Normal),
        Font(R.font.popins_italic, FontWeight.SemiBold, FontStyle.Italic),
        Font(R.font.popins_light, FontWeight.Medium)
    )
    Column(modifier = Modifier.fillMaxHeight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Text( textAlign = TextAlign.Center,text = "By continuing, you agree to our T&C and Privacy Policy", fontSize = 12.sp, fontFamily = popinsFamily, fontWeight = FontWeight.Medium, color = Color.Gray)

    }




}


@Composable
fun GoogleSignInButton() {
    val popinsFamily = FontFamily(
        Font(R.font.popins_medium, FontWeight.Medium),
        Font(R.font.popins_regular, FontWeight.Normal),
        Font(R.font.popins_italic, FontWeight.SemiBold, FontStyle.Italic),
        Font(R.font.popins_light, FontWeight.Medium)
    )
    FilledTonalButton(onClick = {}, modifier = Modifier.fillMaxWidth(1f)) {
        Icon(
            imageVector = ImageVector.vectorResource(id = R.drawable.baseline_fingerprint_24),
            modifier = Modifier.size(25.dp),
            contentDescription = "drawable icons",
            tint = Color.Unspecified
        )
        Text(modifier = Modifier.fillMaxWidth(1f), textAlign = TextAlign.Center,text = "Continue with Google", fontSize = 20.sp, fontFamily = popinsFamily, fontWeight = FontWeight.Medium, color = Color.DarkGray)

    }
}

@Composable
fun HorizontalLayoutWithLinesAndText() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // View Line 1
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(Color.Red)
        )

        // TextView
        Text(
            text = "OR",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(horizontal = 8.dp),
        )

        // View Line 2
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(Color.Black)
        )
    }
}
