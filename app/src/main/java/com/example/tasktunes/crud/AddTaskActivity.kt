package com.example.tasktunes.crud

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tasktunes.databinding.ActivityAddTaskBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.example.tasktunes.home.TaskModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private var selectedMusicUri: Uri? = null
    private var selectedMusicName: String = "No Music Selected"
    private var existingTask: TaskModel? = null
    private var isEditMode = false

    private val selectAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                selectedMusicUri = it
                val rawName = getFileName(it) ?: "Selected Music"
                // Menghilangkan ekstensi .mp3 atau lainnya untuk tampilan
                selectedMusicName = rawName.substringBeforeLast(".")
                
                val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(it, takeFlags)
                
                updateMusicUI(selectedMusicName)
            } catch (e: Exception) {
                updateMusicUI(selectedMusicName)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        existingTask = intent.getSerializableExtra("EXTRA_TASK") as? TaskModel
        if (existingTask != null) {
            isEditMode = true
            setupEditMode()
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSelectMusic.setOnClickListener { selectAudioLauncher.launch(arrayOf("audio/*")) }
        binding.btnCreateCycle.setOnClickListener { saveTask() }
    }

    private fun setupEditMode() {
        binding.tvTitle.text = "Edit Pomodoro\nCycle"
        binding.btnCreateCycle.text = "UPDATE CYCLE"
        existingTask?.let {
            binding.etTaskName.setText(it.title)
            binding.etFocusTime.setText(it.focusTime.toString())
            binding.etBreakTime.setText(it.breakTime.toString())
            selectedMusicName = it.musicTitle.substringBeforeLast(".")
            updateMusicUI(selectedMusicName)
            it.musicUri?.let { uriStr -> selectedMusicUri = Uri.parse(uriStr) }
        }
    }

    private fun updateMusicUI(name: String) {
        binding.llPlaceholder.visibility = View.GONE
        binding.llSelectedMusic.visibility = View.VISIBLE
        binding.tvSelectedMusic.text = name
    }

    private fun getFileName(uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) result = cursor.getString(index)
                }
            } finally { cursor?.close() }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) result = result?.substring(cut + 1)
        }
        return result
    }

    private fun saveTask() {
        val name = binding.etTaskName.text.toString().trim()
        val focus = binding.etFocusTime.text.toString().trim().toIntOrNull() ?: 25
        val breakTime = binding.etBreakTime.text.toString().trim().toIntOrNull() ?: 5

        if (name.isEmpty()) {
            Toast.makeText(this, "Task name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentUserEmail = sharedPref.getString("current_user_email", "") ?: ""
        
        val taskPref = getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = taskPref.getString("tasks_$currentUserEmail", "[]")
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        val taskList: MutableList<TaskModel> = gson.fromJson(json, type)

        if (isEditMode) {
            val index = taskList.indexOfFirst { it.id == existingTask?.id }
            if (index != -1) {
                taskList[index] = taskList[index].copy(
                    title = name, focusTime = focus, breakTime = breakTime,
                    musicTitle = selectedMusicName, musicUri = selectedMusicUri?.toString()
                )
            }
        } else {
            val newTask = TaskModel(
                id = UUID.randomUUID().toString(), title = name, focusTime = focus,
                breakTime = breakTime, musicTitle = selectedMusicName, musicUri = selectedMusicUri?.toString()
            )
            taskList.add(newTask)
        }

        taskPref.edit().putString("tasks_$currentUserEmail", gson.toJson(taskList)).apply()
        showSuccessDialog(if (isEditMode) "Updated!" else "Created!", "Operation successful.")
    }

    private fun showSuccessDialog(title: String, message: String) {
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogBinding.tvDialogTitle.text = title
        dialogBinding.tvDialogMessage.text = message
        dialogBinding.btnPositive.text = "Great"
        dialogBinding.btnNegative.visibility = View.GONE
        dialogBinding.btnPositive.setOnClickListener { dialog.dismiss(); finish() }
        dialog.setCancelable(false)
        dialog.show()
    }
}