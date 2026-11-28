package com.example.plantcare.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.plantcare.R
import com.example.plantcare.databinding.ActivityLoginBinding
import com.example.plantcare.util.authErrorMessage
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sesi tersimpan: langsung masuk tanpa login ulang.
        if (auth.currentUser != null) {
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.tvForgot.setOnClickListener { sendPasswordReset() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin() {
        binding.tilEmail.error = null
        binding.tilPassword.error = null

        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        var valid = true
        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.err_email_empty)
            valid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.err_email_invalid)
            valid = false
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.err_password_empty)
            valid = false
        }
        if (!valid) return

        setLoading(true)
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this) { task ->
            setLoading(false)
            if (task.isSuccessful) {
                goToMain()
            } else {
                Snackbar.make(
                    binding.root,
                    authErrorMessage(this, task.exception),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun sendPasswordReset() {
        binding.tilEmail.error = null
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.err_email_for_reset)
            return
        }

        setLoading(true)
        auth.sendPasswordResetEmail(email).addOnCompleteListener(this) { task ->
            setLoading(false)
            val message = if (task.isSuccessful) {
                getString(R.string.reset_sent, email)
            } else {
                authErrorMessage(this, task.exception)
            }
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.isVisible = loading
        binding.btnLogin.isEnabled = !loading
        binding.tvRegister.isEnabled = !loading
        binding.tvForgot.isEnabled = !loading
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
