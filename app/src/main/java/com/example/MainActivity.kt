package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.CatalogRepository
import com.example.data.repository.DocumentRepository
import com.example.ui.DocumentViewModel
import com.example.ui.QuoteReceiptApp
import com.example.ui.theme.QuoteReceiptTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )

        val db = AppDatabase.getInstance(applicationContext)
        val repository = DocumentRepository(db.documentDao())
        val catalogRepository = CatalogRepository(db.catalogProductDao())
        val viewModel = ViewModelProvider(
            this,
            DocumentViewModel.Factory(repository, catalogRepository)
        )[DocumentViewModel::class.java]

        setContent {
            QuoteReceiptTheme {
                QuoteReceiptApp(vm = viewModel)
            }
        }
    }
}
