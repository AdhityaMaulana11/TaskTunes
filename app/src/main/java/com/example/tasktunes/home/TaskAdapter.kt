package com.example.tasktunes.home

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.tasktunes.databinding.ItemTaskHorizontalBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.example.tasktunes.crud.AddTaskActivity
import com.example.tasktunes.crud.PomodoroActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TaskAdapter(
    private val taskList: MutableList<TaskModel>,
    private val onDelete: () -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(val binding: ItemTaskHorizontalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskHorizontalBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]
        with(holder.binding) {
            tvTaskTitle.text = task.title
            tvTimeElapsed.text = task.timeElapsed
            tvPomodoroLabel.text = "Pomodoro Cycle\nCount: ${task.cycleCount}"
            tvMusicTitle.text = task.musicTitle

            root.setOnClickListener {
                val intent = Intent(it.context, PomodoroActivity::class.java)
                intent.putExtra("EXTRA_TASK", task)
                it.context.startActivity(intent)
            }

            btnEdit.setOnClickListener {
                val intent = Intent(it.context, AddTaskActivity::class.java)
                intent.putExtra("EXTRA_TASK", task)
                it.context.startActivity(intent)
            }

            btnDelete.setOnClickListener {
                showDeleteDialog(it.context, holder.adapterPosition)
            }
            
            btnReplay.setOnClickListener {
                val intent = Intent(it.context, PomodoroActivity::class.java)
                intent.putExtra("EXTRA_TASK", task)
                it.context.startActivity(intent)
            }
        }
    }

    private fun showDeleteDialog(context: Context, position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(context).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tvDialogTitle.text = "Delete Cycle?"
        dialogBinding.tvDialogMessage.text = "Are you sure you want to delete this task? This action cannot be undone."
        dialogBinding.btnPositive.text = "Delete"
        dialogBinding.btnNegative.text = "Cancel"

        dialogBinding.btnPositive.setOnClickListener {
            val sharedPref = context.getSharedPreferences("TaskPrefs", Context.MODE_PRIVATE)
            taskList.removeAt(position)
            sharedPref.edit().putString("tasks", Gson().toJson(taskList)).apply()
            
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, taskList.size)
            onDelete()
            dialog.dismiss()
        }

        dialogBinding.btnNegative.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    override fun getItemCount(): Int = taskList.size
}