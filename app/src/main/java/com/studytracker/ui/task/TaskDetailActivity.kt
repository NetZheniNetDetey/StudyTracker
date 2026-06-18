package com.studytracker.ui.task

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.studytracker.R
import com.studytracker.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }

    private val viewModel: TaskViewModel by viewModels()

    private lateinit var btnBack: ImageButton
    private lateinit var btnDelete: ImageButton
    private lateinit var tilTaskName: TextInputLayout
    private lateinit var etTaskName: TextInputEditText
    private lateinit var llColors: LinearLayout
    private lateinit var tvDate: TextView
    private lateinit var tvStartTime: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvReminder: TextView
    private lateinit var llReminderOptions: LinearLayout
    private lateinit var chipReminder15: TextView
    private lateinit var chipReminder1h: TextView
    private lateinit var chipReminder1d: TextView
    private lateinit var btnSave: Button
    private lateinit var llDatePicker: View
    private lateinit var llStartTimePicker: View
    private lateinit var llDurationPicker: View
    private lateinit var llReminderPicker: View

    private val dateFormat = SimpleDateFormat("d MMMM", Locale("ru"))
    private var selectedColorView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)

        bindViews()

        val taskId = intent.getStringExtra(EXTRA_TASK_ID)
        if (taskId != null) {
            viewModel.loadTask(taskId)
            btnDelete.visibility = View.VISIBLE
        }

        setupColorDots()
        setupListeners()
        populateFromViewModel()
    }

    private fun bindViews() {
        btnBack = findViewById(R.id.btnBack)
        btnDelete = findViewById(R.id.btnDelete)
        tilTaskName = findViewById(R.id.tilTaskName)
        etTaskName = findViewById(R.id.etTaskName)
        llColors = findViewById(R.id.llColors)
        tvDate = findViewById(R.id.tvDate)
        tvStartTime = findViewById(R.id.tvStartTime)
        tvDuration = findViewById(R.id.tvDuration)
        tvReminder = findViewById(R.id.tvReminder)
        llReminderOptions = findViewById(R.id.llReminderOptions)
        chipReminder15 = findViewById(R.id.chipReminder15)
        chipReminder1h = findViewById(R.id.chipReminder1h)
        chipReminder1d = findViewById(R.id.chipReminder1d)
        btnSave = findViewById(R.id.btnSave)
        llDatePicker = findViewById(R.id.llDatePicker)
        llStartTimePicker = findViewById(R.id.llStartTimePicker)
        llDurationPicker = findViewById(R.id.llDurationPicker)
        llReminderPicker = findViewById(R.id.llReminderPicker)
    }

    private fun setupColorDots() {
        for (i in 0 until llColors.childCount) {
            val dot = llColors.getChildAt(i)
            dot.setOnClickListener { selectColorDot(dot) }
        }
        // Select first dot by default
        selectedColorView = llColors.getChildAt(0)
    }

    private fun selectColorDot(dot: View) {
        // Reset previous selection visual
        selectedColorView?.let { prev ->
            val tag = prev.tag as? String ?: "#2B6FE8"
            prev.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.parseColor(tag))
            }
        }
        // Mark selected
        val color = dot.tag as? String ?: "#2B6FE8"
        dot.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(Color.parseColor(color))
            setStroke(6, Color.WHITE)
        }
        selectedColorView = dot
        viewModel.setColor(color)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnDelete.setOnClickListener {
            viewModel.deleteTask()
            finish()
        }

        etTaskName.setOnFocusChangeListener { _, _ ->
            viewModel.setName(etTaskName.text?.toString() ?: "")
        }

        // Date picker
        llDatePicker.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                cal.set(y, m, d)
                tvDate.text = dateFormat.format(cal.time)
                viewModel.setDate(cal.time)
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .show()
        }

        // Start time picker
        llStartTimePicker.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                val time = String.format("%02d:%02d", h, min)
                tvStartTime.text = time
                viewModel.setStartTime(time)
                updateDurationDisplay()
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        // End time / duration picker
        llDurationPicker.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                val time = String.format("%02d:%02d", h, min)
                viewModel.setEndTime(time)
                updateDurationDisplay()
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }

        // Reminder toggle
        llReminderPicker.setOnClickListener {
            val isVisible = llReminderOptions.visibility == View.VISIBLE
            llReminderOptions.visibility = if (isVisible) View.GONE else View.VISIBLE
        }

        // Reminder chips
        fun selectReminderChip(selected: TextView, minutes: Int) {
            listOf(chipReminder15, chipReminder1h, chipReminder1d).forEach {
                it.setBackgroundResource(R.drawable.bg_inactive_chip)
                it.setTextColor(getColor(R.color.grey_600))
            }
            selected.setBackgroundResource(R.drawable.bg_active_chip)
            selected.setTextColor(getColor(R.color.white))
            viewModel.setReminder(minutes)
            tvReminder.text = viewModel.reminderLabel()
        }

        chipReminder15.setOnClickListener { selectReminderChip(chipReminder15, 15) }
        chipReminder1h.setOnClickListener { selectReminderChip(chipReminder1h, 60) }
        chipReminder1d.setOnClickListener { selectReminderChip(chipReminder1d, 1440) }

        // Save
        btnSave.setOnClickListener {
            viewModel.setName(etTaskName.text?.toString() ?: "")
            if (viewModel.saveTask()) {
                finish()
            } else {
                tilTaskName.error = "Введите название задачи"
            }
        }
    }

    private fun updateDurationDisplay() {
        val task = viewModel.task.value
        tvDuration.text = "${task.startTime} – ${task.endTime}"
    }

    private fun populateFromViewModel() {
        val task = viewModel.task.value
        etTaskName.setText(task.name)
        if (task.date.time > 0) {
            tvDate.text = dateFormat.format(task.date)
        }
        tvStartTime.text = task.startTime
        tvDuration.text = "${task.startTime} – ${task.endTime}"
        tvReminder.text = viewModel.reminderLabel()
    }
}
