package com.studytracker.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.studytracker.R
import com.studytracker.shared.domain.auth.model.RegisterParams
import com.studytracker.shared.domain.auth.repository.AuthRepository
import com.studytracker.shared.foundation.onFailure
import com.studytracker.shared.foundation.onSuccess
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class RegisterActivity : AppCompatActivity() {

    private val authRepository: AuthRepository by inject()

    private lateinit var tilFirstName: TextInputLayout
    private lateinit var tilLastName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etFirstName: TextInputEditText
    private lateinit var etLastName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnRegister: Button
    private lateinit var tvLoginLink: TextView
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        bindViews()
        setupListeners()
    }

    private fun bindViews() {
        tilFirstName = findViewById(R.id.tilFirstName)
        tilLastName = findViewById(R.id.tilLastName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnRegister = findViewById(R.id.btnRegister)
        tvLoginLink = findViewById(R.id.tvLoginLink)
        tvError = findViewById(R.id.tvError)
    }

    private fun setupListeners() {
        btnRegister.setOnClickListener { attemptRegister() }
        tvLoginLink.setOnClickListener { finish() }
    }

    private fun attemptRegister() {
        val firstName = etFirstName.text?.toString()?.trim() ?: ""
        val lastName = etLastName.text?.toString()?.trim() ?: ""
        val email = etEmail.text?.toString()?.trim() ?: ""
        val password = etPassword.text?.toString() ?: ""

        tilFirstName.error = null
        tilLastName.error = null
        tilEmail.error = null
        tilPassword.error = null
        tvError.visibility = View.GONE

        var valid = true
        if (firstName.isEmpty()) {
            tilFirstName.error = "Введите имя"
            valid = false
        }
        if (lastName.isEmpty()) {
            tilLastName.error = "Введите фамилию"
            valid = false
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Введите корректный email"
            valid = false
        }
        if (password.length < 6) {
            tilPassword.error = "Пароль должен быть не менее 6 символов"
            valid = false
        }
        if (!valid) return

        setLoading(true)
        lifecycleScope.launch {
            authRepository.register(
                RegisterParams(
                    email = email,
                    password = password,
                    firstName = firstName,
                    lastName = lastName,
                ),
            )
                .onSuccess { navigateToSuccess() }
                .onFailure { failure ->
                    setLoading(false)
                    tvError.text = failure.displayMessage ?: "Не удалось зарегистрироваться"
                    tvError.visibility = View.VISIBLE
                }
        }
    }

    private fun setLoading(loading: Boolean) {
        btnRegister.isEnabled = !loading
    }

    private fun navigateToSuccess() {
        startActivity(Intent(this, RegisterSuccessActivity::class.java))
        finish()
    }
}
