package com.example.tasktunes.history

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tasktunes.databinding.ActivityHistoryBinding
import com.example.tasktunes.home.TaskModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val sharedPref = getSharedPreferences("HistoryPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPref.getString("history", "[]")
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        val historyList: MutableList<TaskModel> = gson.fromJson(json, type)

        // Perbaikan: Konversi ke MutableList dan tambahkan callback onReplay
        val adapter = HistoryAdapter(historyList.reversed().toMutableList()) {
            // Callback saat tombol replay dipencet
            // Kita bisa tutup halaman history agar user fokus ke Pomodoro yang baru dimulai
            finish()
        }
        binding.rvHistory.adapter = adapter
    }
}