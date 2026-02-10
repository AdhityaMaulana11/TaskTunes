package com.example.tasktunes.history

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.tasktunes.databinding.ItemHistoryBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.example.tasktunes.home.TaskModel
import com.example.tasktunes.crud.PomodoroActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryAdapter(
    private val historyList: MutableList<TaskModel>,
    private val onReplay: () -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val task = historyList[position]
        with(holder.binding) {
            tvHistoryTitle.text = task.title
            tvPomodoroLabel.text = "Pomodoro Cycle\nCount: ${task.cycleCount}"
            tvMusicTitle.text = task.musicTitle
            tvTimeElapsed.text = task.timeElapsed

            btnReplay.setOnClickListener {
                handleReplay(it.context, task, holder.adapterPosition)
            }

            btnDelete.setOnClickListener {
                showDeleteDialog(it.context, holder.adapterPosition)
            }
        }
    }

    private fun showDeleteDialog(context: Context, position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(context).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tvDialogTitle.text = "Delete History?"
        dialogBinding.tvDialogMessage.text = "Are you sure you want to remove this from your history?"
        dialogBinding.btnPositive.text = "Delete"
        dialogBinding.btnNegative.text = "Cancel"

        dialogBinding.btnPositive.setOnClickListener {
            val sharedPref = context.getSharedPreferences("HistoryPrefs", Context.MODE_PRIVATE)
            historyList.removeAt(position)
            sharedPref.edit().putString("history", Gson().toJson(historyList)).apply()
            
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, historyList.size)
            dialog.dismiss()
        }

        dialogBinding.btnNegative.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun handleReplay(context: Context, task: TaskModel, position: Int) {
        if (position == RecyclerView.NO_POSITION) return

        val historyPref = context.getSharedPreferences("HistoryPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        historyList.removeAt(position)
        historyPref.edit().putString("history", gson.toJson(historyList)).apply()
        notifyItemRemoved(position)

        val taskPref = context.getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
        val json = taskPref.getString("tasks", "[]")
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type
        val taskList: MutableList<TaskModel> = gson.fromJson(json, type)
        
        val resetTask = task.copy(cycleCount = 0, timeElapsed = "0 mins elapsed")
        taskList.add(resetTask)
        taskPref.edit().putString("tasks", gson.toJson(taskList)).apply()

        val intent = Intent(context, PomodoroActivity::class.java)
        intent.putExtra("EXTRA_TASK", resetTask)
        context.startActivity(intent)
        
        onReplay()
    }

    override fun getItemCount(): Int = historyList.size
}