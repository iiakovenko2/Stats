package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.remote.StatsFirestoreRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ProgressProfileScreen
import com.example.ui.screens.RefresherScreen
import com.example.ui.theme.StatPulseTheme
import com.example.ui.viewmodel.FlashcardFilterMode
import com.example.ui.viewmodel.StatPulseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StatPulseTheme {
                StatPulseRoot()
            }
        }
    }
}

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    FLASHCARDS("flashcards", R.string.nav_flashcards, Icons.Rounded.Style, Icons.Outlined.Style),
    REFRESHER("refresher", R.string.nav_refresher, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    PROGRESS("progress", R.string.nav_progress, Icons.Rounded.BarChart, Icons.Outlined.BarChart)
}

@Composable
private fun StatPulseRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedStatPulseApp(
                currentUserId = user.uid,
                userDisplayName = user.displayName,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedStatPulseApp(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StatPulseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StatPulseViewModel(
                    repository = StatsFirestoreRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var selectedRefresherTopicId by rememberSaveable { mutableStateOf<String?>(null) }

    if (currentDestination != AppDestination.HOME && selectedRefresherTopicId == null) {
        BackHandler {
            currentDestination = AppDestination.HOME
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    currentDestination = dest
                                    if (dest != AppDestination.REFRESHER) {
                                        selectedRefresherTopicId = null
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    currentDestination = dest
                                    if (dest != AppDestination.REFRESHER) {
                                        selectedRefresherTopicId = null
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_rail_${dest.route}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (uiState.syncError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Sync notice: ${uiState.syncError}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (currentDestination) {
                            AppDestination.HOME -> HomeDashboardScreen(
                                uiState = uiState,
                                onStartFlashcards = { unitId, mode ->
                                    viewModel.openDeckFor(unitId, mode)
                                    currentDestination = AppDestination.FLASHCARDS
                                },
                                onOpenRefresherUnit = { topicId ->
                                    selectedRefresherTopicId = topicId
                                    currentDestination = AppDestination.REFRESHER
                                }
                            )

                            AppDestination.FLASHCARDS -> FlashcardsScreen(
                                uiState = uiState,
                                onSelectUnit = viewModel::selectUnitFilter,
                                onSelectMode = viewModel::selectModeFilter,
                                onShuffle = viewModel::shuffleDeck,
                                onRestartSession = viewModel::restartSession,
                                onGradeCard = viewModel::gradeFlashcard,
                                onUndo = viewModel::undoLastSwipe,
                                onToggleBookmark = viewModel::toggleCardBookmark,
                                onSaveCustomCard = viewModel::saveCustomCard,
                                onDeleteCustomCard = viewModel::deleteCustomCard
                            )

                            AppDestination.REFRESHER -> RefresherScreen(
                                uiState = uiState,
                                selectedTopicId = selectedRefresherTopicId,
                                onSelectTopic = { selectedRefresherTopicId = it },
                                onToggleCompleted = viewModel::toggleRefresherCompleted,
                                onToggleBookmark = viewModel::toggleRefresherBookmark,
                                onStudyUnitFlashcards = { unitId ->
                                    selectedRefresherTopicId = null
                                    viewModel.openDeckFor(unitId, FlashcardFilterMode.ALL)
                                    currentDestination = AppDestination.FLASHCARDS
                                }
                            )

                            AppDestination.PROGRESS -> ProgressProfileScreen(
                                uiState = uiState,
                                userEmail = userEmail,
                                onOpenNeedsReview = {
                                    viewModel.openDeckFor(null, FlashcardFilterMode.NEEDS_REVIEW)
                                    currentDestination = AppDestination.FLASHCARDS
                                },
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
