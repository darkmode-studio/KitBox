package com.darkmodestudio.kitbox

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.IntentCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.darkmodestudio.kitbox.engine.FileRouter
import com.darkmodestudio.kitbox.engine.RoutedFile
import com.darkmodestudio.kitbox.ui.animestudio.AnimeStudioScreen
import com.darkmodestudio.kitbox.ui.home.HomeScreen
import com.darkmodestudio.kitbox.ui.theme.KitBoxTheme
import com.darkmodestudio.kitbox.ui.tools.DataDevToolsScreen
import com.darkmodestudio.kitbox.ui.tools.ImageToolsScreen
import com.darkmodestudio.kitbox.ui.tools.PdfToolsScreen
import com.darkmodestudio.kitbox.ui.tools.UtilitiesScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var incomingUrisState = mutableStateOf<List<Uri>>(emptyList())

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractIncomingUris(intent)

        setContent {
            KitBoxTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val currentBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStack?.destination?.route ?: "home"

                var selectedUris by remember { incomingUrisState }
                var routedFile by remember(selectedUris) {
                    mutableStateOf<RoutedFile?>(
                        selectedUris.firstOrNull()?.let { FileRouter.inspect(this@MainActivity, it) }
                    )
                }

                val showMessage: (String) -> Unit = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (currentRoute != "home") {
                            TopAppBar(
                                title = { Text("KitBox") },
                                navigationIcon = {
                                    IconButton(onClick = { navController.popBackStack() }) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                routedFile = routedFile,
                                onPickFiles = { uris -> selectedUris = uris },
                                onClearRoutedFile = {
                                    selectedUris = emptyList()
                                    routedFile = null
                                },
                                onOpenRoute = { route -> navController.navigate(route) }
                            )
                        }
                        composable("pdf") {
                            PdfToolsScreen(sharedUris = selectedUris, onShowMessage = showMessage)
                        }
                        composable("image") {
                            ImageToolsScreen(sharedUris = selectedUris, onShowMessage = showMessage)
                        }
                        composable("data_dev") {
                            DataDevToolsScreen()
                        }
                        composable("utilities") {
                            UtilitiesScreen(onShowMessage = showMessage)
                        }
                        composable("anime_studio") {
                            AnimeStudioScreen(onShowMessage = showMessage)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractIncomingUris(intent)
    }

    private fun extractIncomingUris(intent: Intent?) {
        if (intent == null) return
        val uris = when (intent.action) {
            Intent.ACTION_SEND -> listOfNotNull(
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            )
            Intent.ACTION_SEND_MULTIPLE -> IntentCompat.getParcelableArrayListExtra(
                intent,
                Intent.EXTRA_STREAM,
                Uri::class.java
            ).orEmpty()
            else -> emptyList()
        }
        if (uris.isNotEmpty()) {
            incomingUrisState.value = uris
        }
    }
}
