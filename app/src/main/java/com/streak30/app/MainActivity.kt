package com.streak30.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.streak30.app.notification.ReminderNotificationHelper
import com.streak30.app.ui.AppTab
import com.streak30.app.ui.MainViewModel
import com.streak30.app.ui.screens.CalendarScreen
import com.streak30.app.ui.screens.ProgressScreen
import com.streak30.app.ui.screens.SettingsScreen
import com.streak30.app.ui.screens.TodayScreen
import com.streak30.app.ui.theme.Streak30Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Streak30Theme {
                Streak30Root()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Streak30Root(
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    val requestNotificationPermission = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.startActivity(ReminderNotificationHelper.appNotificationSettingsIntent(context))
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Streak30 -5kg",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = state.selectedTab == AppTab.TODAY,
                    onClick = { viewModel.selectTab(AppTab.TODAY) },
                    icon = { Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null) },
                    label = { Text(AppTab.TODAY.label) }
                )
                NavigationBarItem(
                    selected = state.selectedTab == AppTab.PROGRESS,
                    onClick = { viewModel.selectTab(AppTab.PROGRESS) },
                    icon = { Icon(Icons.Rounded.ShowChart, contentDescription = null) },
                    label = { Text(AppTab.PROGRESS.label) }
                )
                NavigationBarItem(
                    selected = state.selectedTab == AppTab.CALENDAR,
                    onClick = { viewModel.selectTab(AppTab.CALENDAR) },
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                    label = { Text(AppTab.CALENDAR.label) }
                )
                NavigationBarItem(
                    selected = state.selectedTab == AppTab.SETTINGS,
                    onClick = { viewModel.selectTab(AppTab.SETTINGS) },
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                    label = { Text(AppTab.SETTINGS.label) }
                )
            }
        }
    ) { innerPadding ->
        when (state.selectedTab) {
            AppTab.TODAY -> TodayScreen(
                state = state,
                onToggleTask = viewModel::toggleTask,
                onLogWeight = viewModel::logWeight,
                onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.PROGRESS -> ProgressScreen(
                state = state,
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.CALENDAR -> CalendarScreen(
                state = state,
                onSelectDay = viewModel::selectCalendarDay,
                onToggleTask = viewModel::toggleTask,
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.SETTINGS -> SettingsScreen(
                state = state,
                onUpdateProfile = viewModel::updateProfile,
                onUpdateReminder = viewModel::updateReminder,
                onSendTestReminder = viewModel::sendTestReminder,
                onRequestNotificationPermission = requestNotificationPermission,
                onResetChallenge = viewModel::resetChallenge,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
