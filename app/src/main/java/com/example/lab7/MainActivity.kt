package com.example.lab7


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lab7.data.cloud.CloudConnectionManager
import com.example.lab7.data.cloud.CloudRepository
import com.example.lab7.data.local.AppDatabase
import com.example.lab7.data.local.repository.LocalRepository
import com.example.lab7.presentation.SyncViewModel
import com.example.lab7.ui.navigation.AppNavGraph
import com.example.lab7.ui.navigation.BottomNavBar

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(applicationContext)
        val localRepo = LocalRepository(db)
        val connection = CloudConnectionManager()
        val cloudRepo = CloudRepository(localRepo, connection)

        val vm = SyncViewModel(localRepo, cloudRepo, connection)
        vm.downloadAll()
        vm.startSimulator()

        setContent {
            val navController = rememberNavController()
            val backstackEntry = navController.currentBackStackEntryAsState()
            val destination = backstackEntry.value?.destination

            Scaffold(
                bottomBar = {
                    BottomNavBar(
                        navController = navController,
                        currentDestination = destination
                    )
                }
            ) { padding ->
                Surface(modifier = Modifier.padding(padding)) {
                    AppNavGraph(
                        navController = navController,
                        vm = vm
                    )
                }
            }
        }
    }
}

