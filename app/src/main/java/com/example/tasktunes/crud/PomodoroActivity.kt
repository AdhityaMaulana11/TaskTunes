package com.example.tasktunes.crud

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.*
import android.view.LayoutInflater
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tasktunes.R
import com.example.tasktunes.databinding.ActivityPomodoroBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.example.tasktunes.home.TaskModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Locale

class PomodoroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPomodoroBinding
    private var task: TaskModel? = null
    private var currentUserEmail: String = ""
    
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftInMillis: Long = 0
    private var isTimerRunning = false
    
    private var mediaPlayer: MediaPlayer? = null
    private var isMusicPlaying = false
    
    private var currentSession = 1
    private val totalSessions = 4
    private var isFocusTime = true
    private var totalMinsSpentInCycle = 0

    private val handler = Handler(Looper.getMainLooper())
    private val updateWaveTask = object : Runnable {
        override fun run() {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    val progress = it.currentPosition.toFloat() / it.duration.toFloat()
                    binding.waveformView.progress = progress
                }
            }
            handler.postDelayed(this, 100)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPomodoroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        currentUserEmail = userPref.getString("current_user_email", "") ?: ""

        task = intent.getSerializableExtra("EXTRA_TASK") as? TaskModel
        if (task == null) { finish(); return }

        // Load existing progress
        currentSession = if (task!!.cycleCount > 0) task!!.cycleCount else 1
        val elapsedMins = task!!.timeElapsed.split(" ")[0].toIntOrNull() ?: 0
        totalMinsSpentInCycle = elapsedMins

        setupUI()
        setupListeners()
        initMediaPlayer()
    }

    private fun setupUI() {
        binding.tvTaskTitle.text = task?.title
        binding.tvNowPlaying.text = "Now Playing: ${task?.musicTitle}"
        updateSessionText()
        updateVisualTheme()
        
        timeLeftInMillis = (task?.focusTime ?: 25) * 60 * 1000L
        updateCountDownText()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { saveProgressAndExit() }
        binding.btnPauseResumeContainer.setOnClickListener { toggleTimer() }
        binding.btnResetContainer.setOnClickListener { resetTimer() }
        binding.btnPlayMusic.setOnClickListener { toggleMusic() }
    }

    private fun updateVisualTheme() {
        if (isFocusTime) {
            binding.cardTimer.setBackgroundResource(R.drawable.bg_card_yellow)
            binding.tvTimerStatus.text = "FOCUS"
            binding.tvTimerStatus.setBackgroundResource(R.drawable.bg_badge_change)
            binding.tvTimerStatus.setTextColor(Color.WHITE)
        } else {
            binding.cardTimer.setBackgroundResource(R.drawable.bg_card_green)
            binding.tvTimerStatus.text = "BREAK"
            binding.tvTimerStatus.setBackgroundResource(R.drawable.bg_badge_yellow)
            binding.tvTimerStatus.setTextColor(Color.BLACK)
        }
    }

    private fun vibrateDevice() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(300)
        }
    }

    private fun initMediaPlayer() {
        task?.musicUri?.let { uriString ->
            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(this@PomodoroActivity, Uri.parse(uriString))
                    prepare()
                    isLooping = true
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun toggleTimer() {
        if (isTimerRunning) pauseTimer() else startTimer()
    }

    private fun startTimer() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateCountDownText()
            }
            override fun onFinish() {
                isTimerRunning = false
                handler.post { handleSessionFinish() }
            }
        }.start()

        isTimerRunning = true
        binding.tvTimerButtonText.text = "Pause"
        binding.ivTimerIcon.setImageResource(android.R.drawable.ic_media_pause)
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        binding.tvTimerButtonText.text = "Resume"
        binding.ivTimerIcon.setImageResource(android.R.drawable.ic_media_play)
    }

    private fun resetTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        timeLeftInMillis = (if (isFocusTime) task?.focusTime else task?.breakTime)!!.toLong() * 60 * 1000L
        updateCountDownText()
        binding.tvTimerButtonText.text = "Start"
        binding.ivTimerIcon.setImageResource(android.R.drawable.ic_media_play)
    }

    private fun toggleMusic() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                binding.btnPlayMusic.setImageResource(android.R.drawable.ic_media_play)
                handler.removeCallbacks(updateWaveTask)
            } else {
                it.start()
                binding.btnPlayMusic.setImageResource(android.R.drawable.ic_media_pause)
                handler.post(updateWaveTask)
            }
        }
    }

    private fun updateCountDownText() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        binding.tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    private fun updateSessionText() {
        val type = if (isFocusTime) "Focus Session" else "Break Session"
        binding.tvSessionCount.text = "$type - $currentSession/$totalSessions"
    }

    private fun handleSessionFinish() {
        if (isFinishing) return
        vibrateDevice()
        
        if (isFocusTime) {
            totalMinsSpentInCycle += task?.focusTime ?: 25
            updateGlobalStats(task?.focusTime ?: 25)
            isFocusTime = false
            updateVisualTheme()
            timeLeftInMillis = (task?.breakTime ?: 5) * 60 * 1000L
            
            val breakMins = task?.breakTime ?: 5
            showCustomDialog("Focus Done!", "Time for a $breakMins-minute break!", "Start Break", "Close") {
                updateCountDownText()
                startTimer()
            }
        } else {
            val completedCycle = currentSession
            isFocusTime = true
            updateVisualTheme()
            currentSession++
            
            if (currentSession > totalSessions) {
                showCustomDialog("All Cycles Complete! 🎉", "You've finished all sessions. Save your progress?", "Save", "Restart") {
                    saveToHistoryAndRemoveFromHome()
                }
            } else {
                timeLeftInMillis = (task?.focusTime ?: 25) * 60 * 1000L
                updateSessionText()
                updateCountDownText()
                showCustomDialog("Cycle $completedCycle Complete!", "Ready for the next focus session?", "Next Focus", "Close") {
                    startTimer()
                }
            }
        }
    }

    private fun updateGlobalStats(mins: Int) {
        val statsPref = getSharedPreferences("UserStats_$currentUserEmail", Context.MODE_PRIVATE)
        val sessions = statsPref.getInt("total_sessions", 0)
        val totalMins = statsPref.getInt("total_minutes", 0)
        with(statsPref.edit()) {
            putInt("total_sessions", sessions + 1)
            putInt("total_minutes", totalMins + mins)
            apply()
        }
    }

    private fun showCustomDialog(title: String, message: String, posText: String, negText: String, onPositive: () -> Unit) {
        if (isFinishing) return
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogBinding.tvDialogTitle.text = title
        dialogBinding.tvDialogMessage.text = message
        dialogBinding.btnPositive.text = posText
        dialogBinding.btnNegative.text = negText
        
        dialogBinding.btnPositive.setOnClickListener { onPositive(); dialog.dismiss() }
        dialogBinding.btnNegative.setOnClickListener { 
            if (negText == "Restart") { 
                currentSession = 1
                isFocusTime = true
                totalMinsSpentInCycle = 0
                updateVisualTheme()
                resetTimer()
                updateSessionText() 
            }
            dialog.dismiss() 
        }
        dialog.show()
    }

    private fun saveProgressAndExit() {
        if (currentUserEmail.isNotEmpty()) {
            val gson = Gson()
            val taskPref = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
            val tasksJson = taskPref.getString("tasks_$currentUserEmail", "[]")
            val type = object : TypeToken<MutableList<TaskModel>>() {}.type
            val taskList: MutableList<TaskModel> = gson.fromJson(tasksJson, type)
            val index = taskList.indexOfFirst { it.id == task?.id }
            if (index != -1) {
                taskList[index] = taskList[index].copy(cycleCount = currentSession, timeElapsed = "$totalMinsSpentInCycle mins elapsed")
                taskPref.edit().putString("tasks_$currentUserEmail", gson.toJson(taskList)).apply()
            }
        }
        finish()
    }

    private fun saveToHistoryAndRemoveFromHome() {
        val gson = Gson()
        val historyPref = getSharedPreferences("HistoryPrefs", Context.MODE_PRIVATE)
        val historyJson = historyPref.getString("history_$currentUserEmail", "[]")
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        val historyList: MutableList<TaskModel> = gson.fromJson(historyJson, type)
        task?.let { historyList.add(it.copy(timeElapsed = "$totalMinsSpentInCycle mins completed", cycleCount = 4)) }
        historyPref.edit().putString("history_$currentUserEmail", gson.toJson(historyList)).apply()

        val taskPref = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        val tasksJson = taskPref.getString("tasks_$currentUserEmail", "[]")
        val taskList: MutableList<TaskModel> = gson.fromJson(tasksJson, type)
        taskList.removeAll { it.id == task?.id }
        taskPref.edit().putString("tasks_$currentUserEmail", gson.toJson(taskList)).apply()
        finish()
    }

    override fun onBackPressed() { saveProgressAndExit() }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateWaveTask)
        countDownTimer?.cancel()
        mediaPlayer?.release()
    }
}