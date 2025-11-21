// Source file provided by user: /mnt/data/4d4f4d33-4bda-4b46-a59f-18a6929bc70e.kt
// Fully integrated DashboardActivity with backend (Retrofit + DataStore)
package com.example.womensaftey.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import com.example.womensaftey.R
import com.example.womensaftey.ui.theme.WomenSafteyTheme
import com.example.womensaftey.data.Screen
import com.example.womensaftey.data.HelpLine
import com.example.womensaftey.network.RetrofitClient
import com.example.womensaftey.network.DataStoreManager
import com.example.womensaftey.network.ApiService

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("OPT_IN_IS_NOT_ENABLED")
class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WomenSafteyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CenterAlignedTopAppBarExample()
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CenterAlignedTopAppBarExample() {
        val activity = LocalContext.current as Activity
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        var showNotificationBottonSheet by remember { mutableStateOf(false) }

        val context = LocalContext.current
        val dataStore = remember { DataStoreManager(context) }
        val api = remember { RetrofitClient.getInstance(dataStore) }

        var userName by remember { mutableStateOf("") }
        var userGender by remember { mutableStateOf("") }
        var friends by remember { mutableStateOf(listOf<Map<String, Any>>()) }
        val recordings = remember { mutableStateListOf<Map<String, Any>>() }
        var fakeCallSettings by remember { mutableStateOf<Map<String, Any>>(emptyMap()) }

        // Load profile, friends, recordings and fakecall settings once
        LaunchedEffect(Unit) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val profile = api.getProfile()
                    withContext(Dispatchers.Main) {
                        userName = profile.name ?: ""
                        userGender = profile.gender ?: ""
                    }
                } catch (e: Exception) {
                    Log.e("Dashboard", "Profile error: ${e.message}")
                }

                try {
                    val friendsRes = api.getFriends()
                    withContext(Dispatchers.Main) { friends = friendsRes }
                } catch (e: Exception) {
                    Log.e("Dashboard", "Friends error: ${e.message}")
                }

                try {
                    val recs = api.getRecordings()
                    withContext(Dispatchers.Main) {
                        recordings.clear()
                        recordings.addAll(recs)
                    }
                } catch (e: Exception) {
                    Log.e("Dashboard", "Recordings error: ${e.message}")
                }

                try {
                    val fake = api.getFakeCall()
                    withContext(Dispatchers.Main) { fakeCallSettings = fake }
                } catch (e: Exception) {
                    Log.e("Dashboard", "Fakecall error: ${e.message}")
                }
            }
        }

        val notificationSheetContent = @Composable {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No Notification found",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        val navController = rememberNavController()
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.primary,
                    ),
                    title = {
                        Text(
                            "SafeHaven",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { /* profile or menu */ }) {
                            Icon(
                                imageVector = Icons.Outlined.Face,
                                contentDescription = "Localized description"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val intentUserProfileActivity = Intent(activity, UserProfileActivity::class.java)
                            startActivity(intentUserProfileActivity)
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Localized description"
                            )
                        }
                        IconButton(onClick = {
                            showNotificationBottonSheet = true
                        }) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = "Localized description"
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            bottomBar = {
                viewBottomBarDashboard(navController)
            },
        ) {
            Log.i("COMPOSE", "$it,_compose_toolbar")

            Column(modifier = Modifier.padding(it)) {
                Text(text = "Welcome ${if (userName.isNotEmpty()) userName else "user"}", modifier = Modifier.padding(12.dp))
                AppNavigation(navController,
                    friends = friends,
                    recordings = recordings,
                    fakeCallSettings = fakeCallSettings,
                    api = api,
                    dataStore = dataStore
                )
            }

            if (showNotificationBottonSheet) {
                ModalBottomSheet(
                    modifier = Modifier.fillMaxSize(),
                    onDismissRequest = { showNotificationBottonSheet = false },
                    sheetState = sheetState
                ) {
                    notificationSheetContent()
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AppNavigation(
        navController: NavHostController,
        friends: List<Map<String, Any>>,
        recordings: List<Map<String, Any>>,
        fakeCallSettings: Map<String, Any>,
        api: ApiService,
        dataStore: DataStoreManager
    ) {
        NavHost(navController, startDestination = Screen.TrackMe.route) {
            composable(Screen.TrackMe.route) { TrackMeScreen(api, dataStore, friends) }
            composable(Screen.Record.route) { RecordScreen(recordings, api) }
            composable(Screen.SOS.route) { SOSScreen(api) }
            composable(Screen.FakeCall.route) { FakeCallScreen(fakeCallSettings, api) }
            composable(Screen.Helpline.route) { HelplineScreen() }
        }
    }

    @Composable
    fun viewBottomBarDashboard(navController: NavController) {
        val items = listOf(
            Screen.TrackMe,
            Screen.Record,
            Screen.SOS,
            Screen.FakeCall,
            Screen.Helpline
        )

        NavigationBar(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            val navBackStackEntry by (navController as NavHostController).currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            items.forEach { screen ->
                NavigationBarItem(
                    icon = { Icon(screen.icon, contentDescription = null) },
                    label = { Text(screen.label) },
                    selected = currentRoute == screen.route,
                    alwaysShowLabel = false,
                    onClick = {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }

    @Composable
    fun SOSScreen(api: ApiService) {
        var loading by remember { mutableStateOf(false) }
        var message by remember { mutableStateOf("I need help") }

        Column(modifier = Modifier.padding(12.dp)) {
            Text("SOS", fontWeight = FontWeight.Medium, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))

            ElevatedButton(onClick = {
                loading = true
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        api.triggerSOS(mapOf("message" to message))
                    } catch (e: Exception) {
                        Log.e("SOS", "error: ${e.message}")
                    } finally {
                        loading = false
                    }
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                Text(text = if (loading) "Sending..." else "Trigger SOS", color = Color.White)
            }
        }
    }

    @SuppressLint("CoroutineCreationDuringComposition")
    @Composable
    fun FakeCallScreen(fakeCallSettings: Map<String, Any>, api: ApiService) {
        val activity = LocalContext.current as Activity
        var callerName by remember { mutableStateOf(fakeCallSettings["name"]?.toString() ?: "") }
        var callerNumber by remember { mutableStateOf(fakeCallSettings["number"]?.toString() ?: "") }
        var loading by remember { mutableStateOf(false) }

        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Text(
                "Fake Call",
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(0.dp, 6.dp))
            Text(
                "Schedule A Fake Call",
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.padding(0.dp, 12.dp))

            RoundedCardCallDetails(
                callerName = if (callerName.isNotEmpty()) callerName else "No caller set",
                callerNumber = if (callerNumber.isNotEmpty()) callerNumber else "",
                drawable = R.drawable.baseline_create_24
            )

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    loading = true
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            api.triggerFakeCall(mapOf("phone" to callerNumber))
                        } catch (e: Exception) {
                            Log.e("FakeCall", "trigger error: ${e.message}")
                        } finally {
                            loading = false
                        }
                    }
                },
                border = BorderStroke(2.dp, Color(109, 190, 131)),
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
            ) {
                Text(text = if (loading) "Calling..." else "Get a Call", color = Color(109, 190, 131), fontSize = 15.sp)
            }
        }
    }

    @Composable
    fun HelplineScreen() {
        val itemsList = arrayListOf<HelpLine>()
        itemsList.add(HelpLine("112", "National Helpline", R.drawable.ic_app_women))
        itemsList.add(HelpLine("108", "Ambulance", R.drawable.ic_ambulance))
        itemsList.add(HelpLine("102", "Pregnancy Medic", R.drawable.ic_pregnant))
        itemsList.add(HelpLine("101", "Fire Service", R.drawable.ic_firehouse))
        itemsList.add(HelpLine("100", "Police help", R.drawable.ic_policeman))

        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxSize(1f)
        ) {
            Text(
                "Call for Help",
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.padding(0.dp, 6.dp))
            Text(
                "In case of emergency, call an appropriate number for help",
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            LazyColumn {
                items(itemsList) { item ->
                    RoundedCardViewHelpline(
                        number = item.number,
                        title = item.title,
                        drawable = item.drawable
                    )
                }
            }
        }
    }

    @Composable
    fun RecordScreen(recordings: List<Map<String, Any>>, api: ApiService) {
        val activity = LocalContext.current as Activity

        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Text(
                "Anonymous Recording",
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(0.dp, 6.dp))
            Text(
                "Anonymously record your surroundings without notifying others",
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.padding(0.dp, 12.dp))

            LazyColumn {
                items(recordings) { rec ->
                    val id = (rec["id"] as? Double)?.toInt() ?: (rec["id"] as? Int) ?: -1
                    RoundedCardCallDetails(
                        callerName = rec["title"]?.toString() ?: "Recording",
                        callerNumber = rec["created_at"]?.toString() ?: "",
                        drawable = R.drawable.baseline_arrow_forward_ios_24
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = {
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            api.startRecording(mapOf("meta" to "start"))
                        } catch (e: Exception) {
                            Log.e("Record", "start error: ${e.message}")
                        }
                    }
                },
                border = BorderStroke(2.dp, Color.Red),
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
            ) {
                Text(text = "Start Recording", color = Color.Black, fontSize = 15.sp)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TrackMeScreen(api: ApiService, dataStore: DataStoreManager, friends: List<Map<String, Any>>) {
        var showAddFriendsBottomSheet by remember { mutableStateOf(false) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val activity = LocalContext.current as Activity

        var liveSharing by remember { mutableStateOf(false) }
        var locationId by remember { mutableStateOf<String?>(null) }

        fun startShare() {
            liveSharing = true
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val res = api.startLive(mapOf("lat" to 23.259933, "lng" to 77.412613))
                    withContext(Dispatchers.Main) {
                        locationId = res["id"]?.toString()
                    }
                } catch (e: Exception) {
                    Log.e("TrackMe", "start error: ${e.message}")
                    liveSharing = false
                }
            }
        }

        fun stopShare() {
            liveSharing = false
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    api.stopLive(mapOf("id" to (locationId ?: "")))
                } catch (e: Exception) {
                    Log.e("TrackMe", "stop error: ${e.message}")
                }
            }
        }

        Surface {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Add Friend",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Add a friend to use SOS and Track me",
                            color = Color.Gray,
                            fontWeight = FontWeight.Light,
                            fontSize = 16.sp
                        )
                        ElevatedButton(
                            modifier = Modifier.wrapContentSize(),
                            onClick = { showAddFriendsBottomSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(83, 15, 64))
                        ) {
                            Text(text = "Add Friends", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        }
                    }
                }
            }

            if (showAddFriendsBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showAddFriendsBottomSheet = false },
                    sheetState = sheetState
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select friends & share your live location", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        // show list of friends with checkboxes (simple)
                        LazyColumn {
                            items(friends) { f ->
                                Text(text = f["phone"]?.toString() ?: "", modifier = Modifier.padding(8.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ElevatedButton(onClick = { startShare() }, colors = ButtonDefaults.buttonColors(containerColor = Color(83,15,64))) {
                            Text("Share Live Location", color = Color.White)
                        }
                    }
                }
            }
        }

        Box {
            GoogleMapTest()
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "Track Me",
                    color = Color.Black,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.padding(0.dp, 6.dp))
                Text(
                    "Share live location with your friends",
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.padding(0.dp, 12.dp))
                AddFriendLayout()

                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = {
                        if (!liveSharing) startShare() else stopShare()
                    },
                    border = BorderStroke(2.dp, Color.Magenta),
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth()
                ) {
                    Text(text = if (!liveSharing) "Track Me" else "Stop Sharing", color = Color.Black, fontSize = 15.sp)
                }
            }
        }
    }

    @Composable
    fun AddFriendLayout() {
        val activity = LocalContext.current as Activity
        Surface {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, Color.White, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Add Friend",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Add a friend to use SOS and Track me",
                            color = Color.Gray,
                            fontWeight = FontWeight.Light,
                            fontSize = 16.sp
                        )
                        ElevatedButton(
                            modifier = Modifier.wrapContentSize(),
                            onClick = {
                                val intentOtpVerficationActivity = Intent(activity, AddFriendActivity::class.java)
                                activity.startActivity(intentOtpVerficationActivity)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(83, 15, 64))
                        ) {
                            Text(text = "Add Friends", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun GoogleMapTest() {
        val singapore = LatLng(23.259933, 77.412613)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(singapore, 10f)
        }
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        )
    }

    @Composable
    fun RoundedCardCallDetails(callerName: String, callerNumber: String, drawable: Int) {
        val activity = LocalContext.current as Activity
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp, 5.dp)
                .clip(RoundedCornerShape(CornerSize(16.dp)))
                .background(Color.LightGray)
                .clickable {
                    val intentCallDetailsActivity = Intent(activity, AllRecordingsActivity::class.java)
                    startActivity(intentCallDetailsActivity)
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_mic_24),
                    contentDescription = null,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(CornerSize(8.dp))),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    androidx.compose.material3.Text(
                        text = callerNumber,
                        color = Color.Black,
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = callerName,
                            color = Color.Black,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(id = drawable),
                    contentDescription = null,
                    modifier = Modifier
                        .size(25.dp)
                        .clip(RoundedCornerShape(CornerSize(8.dp))),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }

    @Composable
    fun RoundedCardViewHelpline(number: String, title: String, drawable: Int) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp, 5.dp)
                .clip(RoundedCornerShape(CornerSize(16.dp)))
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(id = drawable),
                    contentDescription = null,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(CornerSize(8.dp))),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = number,
                        color = Color.Black, fontWeight = FontWeight.Medium, fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(title, color = Color.Black, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(id = androidx.core.R.drawable.ic_call_answer),
                    contentDescription = null,
                    modifier = Modifier
                        .size(25.dp)
                        .clip(RoundedCornerShape(CornerSize(8.dp))),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
