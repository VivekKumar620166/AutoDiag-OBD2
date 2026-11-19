package com.vivek.autodiag

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.vivek.autodiag.core.utils.theme.AutoDiagTheme
import com.vivek.autodiag.core.utils.theme.DiagTokens
import com.vivek.autodiag.features.cockpit.presentation.CockpitRoute
import com.vivek.autodiag.features.cockpit.presentation.CockpitViewModel
import com.vivek.autodiag.features.diagnostics.presentation.DiagnosticsRoute
import com.vivek.autodiag.features.diagnostics.presentation.DiagnosticsViewModel
import com.vivek.autodiag.features.trips.presentation.TripHistoryRoute
import com.vivek.autodiag.features.trips.presentation.TripHistoryViewModel
import dagger.hilt.android.AndroidEntryPoint

private enum class DiagTab {
    COCKPIT,
    DTC,
    TRIPS,
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoDiagTheme {
                AutoDiagRootScaffold()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutoDiagRootScaffold() {
    val colors = DiagTokens.colors
    var activeTab by rememberSaveable { mutableStateOf(DiagTab.COCKPIT) }

    val cockpitVm: CockpitViewModel = hiltViewModel()
    val diagnosticsVm: DiagnosticsViewModel = hiltViewModel()
    val tripHistoryVm: TripHistoryViewModel = hiltViewModel()

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                        Text(text = stringResource(R.string.tagline_ev_obd), style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = colors.surface) {
                NavigationBarItem(
                    selected = activeTab == DiagTab.COCKPIT,
                    onClick = { activeTab = DiagTab.COCKPIT },
                    icon = { Icon(Icons.Filled.Speed, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_cockpit)) },
                )
                NavigationBarItem(
                    selected = activeTab == DiagTab.DTC,
                    onClick = { activeTab = DiagTab.DTC },
                    icon = { Icon(Icons.Filled.Build, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_dtc)) },
                )
                NavigationBarItem(
                    selected = activeTab == DiagTab.TRIPS,
                    onClick = { activeTab = DiagTab.TRIPS },
                    icon = { Icon(Icons.Filled.Route, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_trips)) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (activeTab) {
                DiagTab.COCKPIT -> CockpitRoute(viewModel = cockpitVm)
                DiagTab.DTC -> DiagnosticsRoute(viewModel = diagnosticsVm)
                DiagTab.TRIPS -> TripHistoryRoute(viewModel = tripHistoryVm)
            }
        }
    }
}
