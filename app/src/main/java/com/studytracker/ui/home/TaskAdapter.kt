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
import com.studytracker.shared.domain.task.model.Task
import com.studytracker.shared.domain.task.model.hex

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
            tvTaskName.text = task.title
            tvTaskDuration.text = task.intervalEnd?.let { "${task.startTime} – $it" } ?: task.startTime

            try {
                viewColorIndicator.setBackgroundColor(Color.parseColor(task.color.hex))
            } catch (e: Exception) {
                viewColorIndicator.setBackgroundColor(Color.parseColor("#2F6BFF"))
            }

            if (task.isCompleted) {
                tvTaskName.paintFlags = tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvTaskName.alpha = 0.5f
            } else {
                tvTaskName.paintFlags = tvTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvTaskName.alpha = 1f
            }

            // Avoid the recycled listener firing during rebind.
            cbTaskDone.setOnCheckedChangeListener(null)
            cbTaskDone.isChecked = task.isCompleted

            cardTask.setOnClickListener { onTaskClick(task) }
            cbTaskDone.setOnClickListener { onCheckChanged(task) }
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
