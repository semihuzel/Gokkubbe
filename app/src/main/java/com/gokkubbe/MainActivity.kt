package com.gokkubbe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gokkubbe.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dark = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(dark, dark)
        setContent { GokkubbeTheme { App() } }
    }
}

private enum class Tab(val label: String) { GOKYUZU("Gökyüzü"), BU_GECE("Bu Gece"), YILDIZIM("Yıldızım"), DEFTER("Defterim") }

@Composable
private fun App(vm: SkyViewModel = viewModel()) {
    var tab by rememberSaveable { mutableStateOf(Tab.GOKYUZU) }
    BackHandler(tab != Tab.GOKYUZU) { tab = Tab.GOKYUZU }

    Scaffold(
        modifier = Modifier.fillMaxSize().redLight(vm.nightVision),
        containerColor = Night,
        bottomBar = {
            NavigationBar(containerColor = Panel, tonalElevation = androidx.compose.ui.unit.Dp(0f)) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = {
                            Icon(
                                when (t) {
                                    Tab.GOKYUZU -> Icons.Default.Star
                                    Tab.BU_GECE -> Icons.Default.DateRange
                                    Tab.YILDIZIM -> Icons.Default.Favorite
                                    Tab.DEFTER -> Icons.Default.Edit
                                }, null,
                            )
                        },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Night, indicatorColor = Gold, selectedTextColor = Gold,
                            unselectedIconColor = Muted, unselectedTextColor = Muted,
                        ),
                    )
                }
            }
        },
    ) { pad ->
        Crossfade(tab, Modifier.padding(bottom = pad.calculateBottomPadding()), label = "sekme") { t ->
            val show = { o: com.gokkubbe.data.SkyObject -> vm.flyTo(o); tab = Tab.GOKYUZU }
            when (t) {
                Tab.GOKYUZU -> SkyScreen(vm)
                Tab.BU_GECE -> TonightScreen(vm, show)
                Tab.YILDIZIM -> BirthStarScreen(vm, show)
                Tab.DEFTER -> NotebookScreen(vm, show)
            }
        }
    }
    vm.selected?.let { o -> DetailSheet(vm, o) { vm.flyTo(o); tab = Tab.GOKYUZU } }
}
