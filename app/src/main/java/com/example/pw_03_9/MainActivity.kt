package com.example.pw_03_9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw_03_9.data.db.BiogasDatabase
import com.example.pw_03_9.data.source.BiogasLocalDataSource
import com.example.pw_03_9.data.source.BiogasRemoteDataSource
import com.example.pw_03_9.repository.BiogasRepository
import com.example.pw_03_9.screens.BiogasScreen
import com.example.pw_03_9.ui.theme.PW_03_9Theme
import com.example.pw_03_9.viewmodel.BiogasViewModel
import com.example.pw_03_9.viewmodel.BiogasViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BiogasDatabase.getDatabase(applicationContext)
        val localDataSource = BiogasLocalDataSource(applicationContext, database.recordDao())
        val remoteDataSource = BiogasRemoteDataSource(applicationContext)
        val repository = BiogasRepository(localDataSource, remoteDataSource)

        setContent {
            PW_03_9Theme {
                val viewModel: BiogasViewModel = viewModel(
                    factory = BiogasViewModelFactory(repository)
                )

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BiogasScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
