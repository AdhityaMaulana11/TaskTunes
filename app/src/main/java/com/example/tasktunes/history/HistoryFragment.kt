package com.example.tasktunes.history

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.tasktunes.databinding.FragmentHistoryBinding
import com.example.tasktunes.home.TaskModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val userPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentUserEmail = userPref.getString("current_user_email", "") ?: ""

        val historyPref = requireActivity().getSharedPreferences("HistoryPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = historyPref.getString("history_$currentUserEmail", "[]") // Kunci unik per user!
        
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        val historyList: MutableList<TaskModel> = gson.fromJson(json, type)

        val adapter = HistoryAdapter(historyList.reversed().toMutableList()) {
            // Callback Replay
        }
        binding.rvHistory.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}