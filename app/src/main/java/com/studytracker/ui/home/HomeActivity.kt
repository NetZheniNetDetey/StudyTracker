package com.studytracker.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.studytracker.R
import com.studytracker.ui.profile.ProfileActivity
import com.studytracker.ui.task.TaskDetailActivity
import com.studytracker.viewmodel.HomeViewModel
import com.studytracker.viewmodel.TaskFilter
import kotlinx.coroutines.launch
import android.widget.LinearLayout
import android.widget.TextView

class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    private lateinit var rvTasks: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var tvActiveCount: TextView
    private lateinit var chipAll: TextView
    private lateinit var chipActive: TextView
    private lateinit var chipCompleted: TextView
    private lateinit var fabAddTask: FloatingActionButton
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        bindViews()
        setupRecyclerView()
        setupChips()
        setupFab()
        setupBottomNav()
        observeViewModel()
    }

    private fun bindViews() {
        rvTasks = findViewById(R.id.rvTasks)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        tvActiveCount = findViewById(R.id.tvActiveCount)
        chipAll = findViewById(R.id.chipAll)
        chipActive = findViewById(R.id.chipActive)
        chipCompleted = findViewById(R.id.chipCompleted)
        fabAddTask = findViewById(R.id.fabAddTask)
        bottomNav = findViewById(R.id.bottomNav)
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                val intent = Intent(this, TaskDetailActivity::class.java)
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.id)
                startActivity(intent)
            },
            onCheckChanged = { task -> viewModel.toggleDone(task.id) }
        )
        rvTasks.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = taskAdapter
        }
    }

    private fun setupChips() {
        fun selectChip(selected: TextView, others: List<TextView>) {
            selected.setBackgroundResource(R.drawable.bg_active_chip)
            selected.setTextColor(getColor(R.color.white))
            others.forEach {
                it.setBackgroundResource(R.drawable.bg_inactive_chip)
                it.setTextColor(getColor(R.color.grey_600))
            }
        }

        chipAll.setOnClickListener {
            viewModel.setFilter(TaskFilter.ALL)
            selectChip(chipAll, listOf(chipActive, chipCompleted))
        }
        chipActive.setOnClickListener {
            viewModel.setFilter(TaskFilter.ACTIVE)
            selectChip(chipActive, listOf(chipAll, chipCompleted))
        }
        chipCompleted.setOnClickListener {
            viewModel.setFilter(TaskFilter.COMPLETED)
            selectChip(chipCompleted, listOf(chipAll, chipActive))
        }
    }

    private fun setupFab() {
        fabAddTask.setOnClickListener {
            startActivity(Intent(this, TaskDetailActivity::class.java))
        }
    }

    private fun setupBottomNav() {
        bottomNav.selectedItemId = R.id.navHome
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navHome -> true
                R.id.navProfile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.filteredTasks.collect { tasks ->
                taskAdapter.submitList(tasks)
                rvTasks.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE
                layoutEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            }
        }
        lifecycleScope.launch {
            viewModel.allTasks.collect {
                tvActiveCount.text = viewModel.activeCount()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        bottomNav.selectedItemId = R.id.navHome
    }
}
