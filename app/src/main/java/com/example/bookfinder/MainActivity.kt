package com.example.bookfinder

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import ui.BooksAdapter
import ui.BooksViewModel
import ui.BooksUiState

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: BooksViewModel
    private lateinit var adapter: BooksAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupUI()
        setupViewModel()
    }

    private fun setupUI() {
        val etQuery = findViewById<EditText>(R.id.etQuery)
        val btnSearch = findViewById<Button>(R.id.btnSearch)
        val rvBooks = findViewById<RecyclerView>(R.id.rvBooks)

        adapter = BooksAdapter()
        rvBooks.adapter = adapter

        btnSearch.setOnClickListener {
            val query = etQuery.text.toString()
            viewModel.search(query)
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[BooksViewModel::class.java]
        
        val loadingBar = findViewById<ProgressBar>(R.id.loadingBar)

        viewModel.state.observe(this) { state ->
            when (state) {
                is BooksUiState.Loading -> {
                    loadingBar.visibility = View.VISIBLE
                }
                is BooksUiState.Success -> {
                    loadingBar.visibility = View.GONE
                    adapter.updateBooks(state.books)
                }
                is BooksUiState.Error -> {
                    loadingBar.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                is BooksUiState.Idle -> {
                    loadingBar.visibility = View.GONE
                }
            }
        }
    }
}