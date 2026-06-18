package com.studytracker.ui.home

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.studytracker.R
import com.studytracker.data.model.Task

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onCheckChanged: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        private val viewColorIndicator: View = itemView.findViewById(R.id.viewColorIndicator)
        private val cardTask: View = itemView.findViewById(R.id.cardTask)
        private val tvTaskName: TextView = itemView.findViewById(R.id.tvTaskName)
        private val tvTaskDuration: TextView = itemView.findViewById(R.id.tvTaskDuration)
        private val cbTaskDone: CheckBox = itemView.findViewById(R.id.cbTaskDone)

        fun bind(task: Task) {
            tvTime.text = task.startTime
            tvTaskName.text = task.name
            tvTaskDuration.text = "${task.startTime} – ${task.endTime}"

            // Color indicator
            try {
                viewColorIndicator.setBackgroundColor(Color.parseColor(task.color))
            } catch (e: Exception) {
                viewColorIndicator.setBackgroundColor(Color.parseColor("#2B6FE8"))
            }

            // Strike-through when done
            if (task.isDone) {
                tvTaskName.paintFlags = tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvTaskName.alpha = 0.5f
            } else {
                tvTaskName.paintFlags = tvTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvTaskName.alpha = 1f
            }

            cbTaskDone.isChecked = task.isDone

            cardTask.setOnClickListener { onTaskClick(task) }
            cbTaskDone.setOnCheckedChangeListener { _, _ -> onCheckChanged(task) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
    override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
}
