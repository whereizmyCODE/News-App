package com.example.elabs2

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    
    private lateinit var newsRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorTextView: TextView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var newsAdapter: NewsAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initializeViews()
        setupRecyclerView()
        setupSwipeRefresh()
        loadNews()
    }
    
    private fun initializeViews() {
        newsRecyclerView = findViewById(R.id.newslist)
        progressBar = findViewById(R.id.progressBar)
        errorTextView = findViewById(R.id.errorTextView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
    }
    
    private fun setupRecyclerView() {
        newsRecyclerView.layoutManager = LinearLayoutManager(this)
        newsAdapter = NewsAdapter(this, emptyList())
        newsRecyclerView.adapter = newsAdapter
    }
    
    private fun setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            loadNews()
        }
    }
    
    private fun loadNews() {
        showLoading(true)
        hideError()
        
        val apiKey = BuildConfig.NEWS_API_KEY
        if (apiKey.isEmpty()) {
            showError("API key not configured. Please check your configuration.")
            return
        }
        
        val newsCall: Call<News> = NewsServices.newsInstance.getHeadlines("in", 1, apiKey)
        newsCall.enqueue(object : Callback<News> {
            override fun onResponse(call: Call<News>, response: Response<News>) {
                showLoading(false)
                swipeRefreshLayout.isRefreshing = false
                
                if (response.isSuccessful) {
                    val news = response.body()
                    if (news != null && news.articles.isNotEmpty()) {
                        showNews(news.articles)
                    } else {
                        showError("No news articles found.")
                    }
                } else {
                    showError("Failed to load news. Please try again later.")
                }
            }
            
            override fun onFailure(call: Call<News>, t: Throwable) {
                showLoading(false)
                swipeRefreshLayout.isRefreshing = false
                showError("Network error: ${t.message}")
            }
        })
    }
    
    private fun showNews(articles: List<Article>) {
        newsAdapter = NewsAdapter(this, articles)
        newsRecyclerView.adapter = newsAdapter
        newsRecyclerView.visibility = View.VISIBLE
        errorTextView.visibility = View.GONE
    }
    
    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        newsRecyclerView.visibility = if (show) View.GONE else View.VISIBLE
    }
    
    private fun showError(message: String) {
        errorTextView.text = message
        errorTextView.visibility = View.VISIBLE
        newsRecyclerView.visibility = View.GONE
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun hideError() {
        errorTextView.visibility = View.GONE
    }
}