package com.studytracker.ui.login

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
import com.studytracker.shared.domain.auth.repository.AuthRepository
import com.studytracker.shared.foundation.onFailure
import com.studytracker.shared.foundation.onSuccess
import com.studytracker.shared.storage.TokenStore
import com.studytracker.ui.home.HomeActivity
import com.studytracker.ui.register.RegisterActivity
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class LoginActivity : AppCompatActivity() {

    private val authRepository: AuthRepository by inject()
    private val tokenStore: TokenStore by inject()

    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvRegisterLink: TextView
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        bindViews()
        setupListeners()
        routeIfLoggedIn()
    }

    private fun bindViews() {
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)
        tvError = findViewById(R.id.tvError)
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener { attemptLogin() }

        tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            // TODO: реализовать восстановление пароля (POST /auth/forgot-password)
        }
    }

    /** If a session already exists, skip login and go straight to Home. */
    private fun routeIfLoggedIn() {
        lifecycleScope.launch {
            if (tokenStore.currentRefresh() != null) navigateToHome()
        }
    }

    private fun attemptLogin() {
        val email = etEmail.text?.toString()?.trim() ?: ""
        val password = etPassword.text?.toString() ?: ""

        tilEmail.error = null
        tilPassword.error = null
        tvError.visibility = View.GONE

        var valid = true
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
            authRepository.login(email, password)
                .onSuccess { navigateToHome() }
                .onFailure { failure ->
                    setLoading(false)
                    tvError.text = failure.displayMessage ?: "Не удалось войти"
                    tvError.visibility = View.VISIBLE
                }
        }
    }

    private fun setLoading(loading: Boolean) {
        btnLogin.isEnabled = !loading
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
