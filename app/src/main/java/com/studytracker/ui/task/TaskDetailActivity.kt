package com.studytracker.ui.task

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.studytracker.R
import com.studytracker.shared.domain.task.model.NotificationOffset
import com.studytracker.shared.domain.task.model.TaskColor
import com.studytracker.shared.domain.task.model.hex
import com.studytracker.shared.foundation.onFailure
import com.studytracker.viewmodel.TaskDraft
import com.studytracker.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class TaskDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }

    private val viewModel: TaskViewModel by viewModel()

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

    private val dateFormat = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
    private var selectedColorView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)

        bindViews()
        setupColorDots()
        setupListeners()

        val taskId = intent.getStringExtra(EXTRA_TASK_ID)
        if (taskId != null) {
            btnDelete.visibility = View.VISIBLE
            lifecycleScope.launch {
                if (!viewModel.loadTask(taskId)) {
                    Toast.makeText(this@TaskDetailActivity, "Не удалось загрузить задачу", Toast.LENGTH_SHORT).show()
                }
                populateFromDraft()
            }
        } else {
            populateFromDraft()
        }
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
            val color = TaskColor.entries.getOrNull(i) ?: break
            val dot = llColors.getChildAt(i)
            dot.tag = color
            paintDot(dot, color, selected = false)
            dot.setOnClickListener { selectColorDot(dot) }
        }
    }

    private fun paintDot(dot: View, color: TaskColor, selected: Boolean) {
        dot.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor(color.hex))
            if (selected) setStroke(6, Color.WHITE)
        }
    }

    private fun selectColorDot(dot: View) {
        selectedColorView?.let { prev ->
            (prev.tag as? TaskColor)?.let { paintDot(prev, it, selected = false) }
        }
        val color = dot.tag as? TaskColor ?: TaskColor.BLUE
        paintDot(dot, color, selected = true)
        selectedColorView = dot
        viewModel.setColor(color)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnDelete.setOnClickListener {
            lifecycleScope.launch {
                val result = viewModel.delete()
                if (result == null || result.isRight) {
                    finish()
                } else {
                    Toast.makeText(this@TaskDetailActivity, "Не удалось удалить", Toast.LENGTH_SHORT).show()
                }
            }
        }

        etTaskName.setOnFocusChangeListener { _, _ ->
            viewModel.setTitle(etTaskName.text?.toString() ?: "")
        }

        llDatePicker.setOnClickListener {
            val d = viewModel.draft.value.date
            DatePickerDialog(this, { _, y, m, day ->
                val picked = LocalDate.parse(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, day))
                viewModel.setDate(picked)
                tvDate.text = formatDate(picked)
            }, d.year, d.monthNumber - 1, d.dayOfMonth).show()
        }

        llStartTimePicker.setOnClickListener {
            showTimePicker { time ->
                viewModel.setStartTime(time)
                tvStartTime.text = time
                tvDuration.text = durationText()
            }
        }

        llDurationPicker.setOnClickListener {
            showTimePicker { time ->
                viewModel.setEndTime(time)
                tvDuration.text = durationText()
            }
        }

        llReminderPicker.setOnClickListener {
            val visible = llReminderOptions.visibility == View.VISIBLE
            llReminderOptions.visibility = if (visible) View.GONE else View.VISIBLE
        }

        chipReminder15.setOnClickListener { selectReminderChip(chipReminder15, NotificationOffset.TEN_MINUTES) }
        chipReminder1h.setOnClickListener { selectReminderChip(chipReminder1h, NotificationOffset.ONE_HOUR) }
        chipReminder1d.setOnClickListener { selectReminderChip(chipReminder1d, NotificationOffset.ONE_DAY) }

        btnSave.setOnClickListener { save() }
    }

    private fun showTimePicker(onPicked: (String) -> Unit) {
        val now = Calendar.getInstance()
        TimePickerDialog(this, { _, h, min ->
            onPicked(String.format(Locale.US, "%02d:%02d", h, min))
        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show()
    }

    private fun selectReminderChip(selected: TextView, offset: NotificationOffset) {
        listOf(chipReminder15, chipReminder1h, chipReminder1d).forEach {
            it.setBackgroundResource(R.drawable.bg_inactive_chip)
            it.setTextColor(getColor(R.color.grey_600))
        }
        selected.setBackgroundResource(R.drawable.bg_active_chip)
        selected.setTextColor(getColor(R.color.white))
        viewModel.setReminder(offset)
        tvReminder.text = reminderLabel(offset)
    }

    private fun save() {
        viewModel.setTitle(etTaskName.text?.toString() ?: "")
        tilTaskName.error = null
        btnSave.isEnabled = false
        lifecycleScope.launch {
            val result = viewModel.save()
            btnSave.isEnabled = true
            when {
                result == null -> tilTaskName.error = "Введите название задачи"
                result.isRight -> finish()
                else -> result.onFailure { failure ->
                    Toast.makeText(
                        this@TaskDetailActivity,
                        failure.displayMessage ?: "Не удалось сохранить",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }

    private fun durationText(): String {
        val d = viewModel.draft.value
        return d.endTime?.let { "${d.startTime} – $it" } ?: d.startTime
    }

    private fun formatDate(date: LocalDate): String =
        java.time.LocalDate.parse(date.toString()).format(dateFormat)

    private fun reminderLabel(offset: NotificationOffset?): String = when (offset) {
        NotificationOffset.TEN_MINUTES -> getString(R.string.reminder_15min)
        NotificationOffset.ONE_HOUR -> getString(R.string.reminder_1hour)
        NotificationOffset.ONE_DAY -> getString(R.string.reminder_1day)
        null -> getString(R.string.task_reminder_off)
    }

    private fun populateFromDraft() {
        val d: TaskDraft = viewModel.draft.value
        etTaskName.setText(d.title)

        val index = TaskColor.entries.indexOf(d.color).coerceAtLeast(0)
        llColors.getChildAt(index)?.let { selectColorDot(it) }

        tvDate.text = formatDate(d.date)
        tvStartTime.text = d.startTime
        tvDuration.text = durationText()
        tvReminder.text = reminderLabel(d.notificationOffset)
        when (d.notificationOffset) {
            NotificationOffset.TEN_MINUTES -> selectReminderChip(chipReminder15, NotificationOffset.TEN_MINUTES)
            NotificationOffset.ONE_HOUR -> selectReminderChip(chipReminder1h, NotificationOffset.ONE_HOUR)
            NotificationOffset.ONE_DAY -> selectReminderChip(chipReminder1d, NotificationOffset.ONE_DAY)
            null -> Unit
        }
    }
}
