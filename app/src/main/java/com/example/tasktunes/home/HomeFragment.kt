package com.example.tasktunes.home

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tasktunes.MainActivity
import com.example.tasktunes.R
import com.example.tasktunes.auth.ProfileFragment
import com.example.tasktunes.databinding.FragmentHomeBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentTaskIndex: Int = -1
    private var fullTaskList: MutableList<TaskModel> = mutableListOf()
    private var displayedTaskList: MutableList<TaskModel> = mutableListOf()
    private val handler = Handler(Looper.getMainLooper())
    
    private val updateWaveTask = object : Runnable {
        override fun run() {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    val progress = it.currentPosition.toFloat() / it.duration.toFloat()
                    binding.waveformViewHome.progress = progress
                    updateTimeLabels()
                }
            }
            handler.postDelayed(this, 100)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUserWelcome()
        setupScrollControls()
        setupPlayerListeners()
        setupSearch()
        
        binding.btnProfile.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(ProfileFragment(), "profile")
        }
    }

    override fun onResume() {
        super.onResume()
        setupRecyclerView()
    }

    private fun setupUserWelcome() {
        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "User")
        binding.tvWelcome.text = "Hello, $username!"
    }

    private fun setupRecyclerView() {
        val userPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentUserEmail = userPref.getString("current_user_email", "") ?: ""

        val taskPref = requireActivity().getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = taskPref.getString("tasks_$currentUserEmail", "[]")
        
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        fullTaskList = gson.fromJson(json, type)
        displayedTaskList.clear()
        displayedTaskList.addAll(fullTaskList)

        val adapter = TaskAdapter(displayedTaskList) {
            // Update data in Prefs after delete
            fullTaskList.removeAll { task -> !displayedTaskList.contains(task) } // Sync full list if needed or just reload
            // Actually, the adapter removes from the list passed to it.
            // Let's reload to be safe or sync.
            taskPref.edit().putString("tasks_$currentUserEmail", gson.toJson(displayedTaskList)).apply()
            fullTaskList.clear()
            fullTaskList.addAll(displayedTaskList)
        }
        binding.rvTasks.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvTasks.adapter = adapter
        
        if (displayedTaskList.isNotEmpty() && currentTaskIndex == -1) {
            updatePlayerUI(0)
        } else if (displayedTaskList.isEmpty()) {
            resetPlayerUI()
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterTasks(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnSearchIcon.setOnClickListener {
            filterTasks(binding.etSearch.text.toString())
        }
    }

    private fun filterTasks(query: String) {
        displayedTaskList.clear()
        if (query.isEmpty()) {
            displayedTaskList.addAll(fullTaskList)
        } else {
            val filtered = fullTaskList.filter { 
                it.title.contains(query, ignoreCase = true) 
            }
            displayedTaskList.addAll(filtered)
        }
        binding.rvTasks.adapter?.notifyDataSetChanged()
    }

    private fun resetPlayerUI() {
        currentTaskIndex = -1
        binding.tvPlayerTaskTitle.text = "Start The Cycle Here"
        binding.tvPlayerMusicTitle.text = "Finish The Task"
        mediaPlayer?.release()
        mediaPlayer = null
        binding.btnPlayHome.setImageResource(android.R.drawable.ic_media_play)
        binding.waveformViewHome.progress = 0f
        binding.tvTimeCurrentHome.text = "0:00"
        binding.tvTimeTotalHome.text = "0:00"
    }

    private fun updatePlayerUI(index: Int) {
        if (index < 0 || index >= displayedTaskList.size) return
        
        currentTaskIndex = index
        val task = displayedTaskList[index]
        binding.tvPlayerTaskTitle.text = task.title
        binding.tvPlayerMusicTitle.text = task.musicTitle
        
        mediaPlayer?.release()
        mediaPlayer = null
        binding.btnPlayHome.setImageResource(android.R.drawable.ic_media_play)
        binding.waveformViewHome.progress = 0f
        
        task.musicUri?.let { uriStr ->
            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(requireContext(), Uri.parse(uriStr))
                    prepare()
                }
                updateTimeLabels()
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun setupPlayerListeners() {
        binding.btnPlayHome.setOnClickListener {
            toggleMusic()
        }
        
        binding.btnNextHome.setOnClickListener {
            if (displayedTaskList.isNotEmpty()) {
                val nextIndex = (currentTaskIndex + 1) % displayedTaskList.size
                updatePlayerUI(nextIndex)
                startPlaying()
            }
        }
        
        binding.btnPrevHome.setOnClickListener {
            if (displayedTaskList.isNotEmpty()) {
                val prevIndex = if (currentTaskIndex <= 0) displayedTaskList.size - 1 else currentTaskIndex - 1
                updatePlayerUI(prevIndex)
                startPlaying()
            }
        }
    }

    private fun startPlaying() {
        mediaPlayer?.let {
            it.start()
            binding.btnPlayHome.setImageResource(android.R.drawable.ic_media_pause)
            handler.post(updateWaveTask)
        }
    }

    private fun toggleMusic() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                binding.btnPlayHome.setImageResource(android.R.drawable.ic_media_play)
                handler.removeCallbacks(updateWaveTask)
            } else {
                startPlaying()
            }
        }
    }

    private fun updateTimeLabels() {
        mediaPlayer?.let {
            val current = it.currentPosition / 1000
            val total = it.duration / 1000
            binding.tvTimeCurrentHome.text = formatTime(current)
            binding.tvTimeTotalHome.text = formatTime(total)
        }
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format(Locale.getDefault(), "%d:%02d", m, s)
    }

    private fun setupScrollControls() {
        binding.btnScrollRight.setOnClickListener {
            val layoutManager = binding.rvTasks.layoutManager as LinearLayoutManager
            val currentPos = layoutManager.findFirstVisibleItemPosition()
            binding.rvTasks.smoothScrollToPosition(currentPos + 1)
        }

        binding.btnScrollLeft.setOnClickListener {
            val layoutManager = binding.rvTasks.layoutManager as LinearLayoutManager
            val currentPos = layoutManager.findFirstVisibleItemPosition()
            if (currentPos > 0) binding.rvTasks.smoothScrollToPosition(currentPos - 1)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(updateWaveTask)
        mediaPlayer?.release()
        _binding = null
    }
}