package com.studytracker.ui.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.studytracker.R
import com.studytracker.shared.domain.auth.repository.AuthRepository
import com.studytracker.shared.domain.user.model.ProfileUpdate
import com.studytracker.shared.domain.user.repository.UserRepository
import com.studytracker.shared.foundation.onFailure
import com.studytracker.shared.foundation.onSuccess
import com.studytracker.ui.login.LoginActivity
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class ProfileActivity : AppCompatActivity() {

    private val userRepository: UserRepository by inject()
    private val authRepository: AuthRepository by inject()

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
        loadProfile()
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
        btnSave.setOnClickListener { saveProfile() }

        btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Выйти из профиля?")
                .setMessage("Вы уверены, что хотите выйти?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Выйти") { _, _ -> logout() }
                .show()
        }

        btnDeleteAccount.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Удалить аккаунт?")
                .setMessage("Это действие необратимо. Все данные будут удалены.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить") { _, _ -> deleteAccount() }
                .show()
        }
    }

    private fun loadProfile() {
        lifecycleScope.launch {
            userRepository.getMe()
                .onSuccess { user ->
                    etName.setText(user.firstName)
                    etSurname.setText(user.lastName)
                    etPatronymic.setText(user.middleName.orEmpty())
                    etContactEmail.setText(user.email)
                }
                .onFailure { toast(it.displayMessage ?: "Не удалось загрузить профиль") }
        }
    }

    private fun saveProfile() {
        btnSave.isEnabled = false
        lifecycleScope.launch {
            userRepository.updateProfile(
                ProfileUpdate(
                    firstName = etName.text?.toString()?.trim().orEmptyToNull(),
                    lastName = etSurname.text?.toString()?.trim().orEmptyToNull(),
                    middleName = etPatronymic.text?.toString()?.trim().orEmptyToNull(),
                    email = etContactEmail.text?.toString()?.trim().orEmptyToNull(),
                ),
            )
                .onSuccess {
                    toast("Профиль сохранён")
                    finish()
                }
                .onFailure {
                    btnSave.isEnabled = true
                    toast(it.displayMessage ?: "Не удалось сохранить")
                }
        }
    }

    private fun logout() {
        lifecycleScope.launch {
            authRepository.logout()
            navigateToLogin()
        }
    }

    private fun deleteAccount() {
        lifecycleScope.launch {
            userRepository.deleteAccount()
                .onSuccess { navigateToLogin() }
                .onFailure { toast(it.displayMessage ?: "Не удалось удалить аккаунт") }
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun String?.orEmptyToNull(): String? = this?.takeIf { it.isNotEmpty() }
}
