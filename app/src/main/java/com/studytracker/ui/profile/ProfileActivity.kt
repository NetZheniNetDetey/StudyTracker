package com.studytracker.ui.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.studytracker.R
import com.studytracker.ui.login.LoginActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var etName: TextInputEditText
    private lateinit var etSurname: TextInputEditText
    private lateinit var etPatronymic: TextInputEditText
    private lateinit var etContactEmail: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var btnLogout: Button
    private lateinit var btnDeleteAccount: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        bindViews()
        setupListeners()
    }

    private fun bindViews() {
        btnBack = findViewById(R.id.btnBack)
        etName = findViewById(R.id.etName)
        etSurname = findViewById(R.id.etSurname)
        etPatronymic = findViewById(R.id.etPatronymic)
        etContactEmail = findViewById(R.id.etContactEmail)
        btnSave = findViewById(R.id.btnSave)
        btnLogout = findViewById(R.id.btnLogout)
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnSave.setOnClickListener {
            // TODO: save to backend/local storage
            finish()
        }

        btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Выйти из профиля?")
                .setMessage("Вы уверены, что хотите выйти?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Выйти") { _, _ -> navigateToLogin() }
                .show()
        }

        btnDeleteAccount.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Удалить аккаунт?")
                .setMessage("Это действие необратимо. Все данные будут удалены.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить") { _, _ -> navigateToLogin() }
                .show()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
