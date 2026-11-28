package com.example.plantcare.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.plantcare.R
import com.example.plantcare.databinding.ActivityRegisterBinding
import com.example.plantcare.util.authErrorMessage
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun attemptRegister() {
        binding.tilNama.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirm.error = null

        val nama = binding.etNama.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirm.text?.toString().orEmpty()

        var valid = true
        if (nama.isEmpty()) {
            binding.tilNama.error = getString(R.string.err_name_empty)
            valid = false
        }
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
        } else if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.err_password_short)
            valid = false
        }
        if (confirm != password) {
            binding.tilConfirm.error = getString(R.string.err_confirm_mismatch)
            valid = false
        }
        if (!valid) return

        setLoading(true)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (!task.isSuccessful) {
                    setLoading(false)
                    Snackbar.make(
                        binding.root,
                        authErrorMessage(this, task.exception),
                        Snackbar.LENGTH_LONG
                    ).show()
                    return@addOnCompleteListener
                }

                val user = task.result?.user
                if (user == null) {
                    goToMain()
                    return@addOnCompleteListener
                }

                // Catatan profil pengguna (tidak ditunggu agar aman saat offline).
                FirebaseFirestore.getInstance().collection("users").document(user.uid).set(
                    mapOf(
                        "nama" to nama,
                        "email" to email,
                        "createdAt" to System.currentTimeMillis()
                    )
                )

                val profile = UserProfileChangeRequest.Builder().setDisplayName(nama).build()
                user.updateProfile(profile).addOnCompleteListener { goToMain() }
            }
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.isVisible = loading
        binding.btnRegister.isEnabled = !loading
        binding.tvLogin.isEnabled = !loading
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}
