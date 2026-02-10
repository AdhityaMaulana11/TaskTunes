package com.example.tasktunes.auth

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tasktunes.MainActivity
import com.example.tasktunes.R
import com.example.tasktunes.databinding.ActivityLoginBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            handleLogin()
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnTogglePassword.setOnClickListener {
            togglePasswordVisibility()
        }
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        if (isPasswordVisible) {
            binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view) // Eye open
        } else {
            binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view) // Use consistent icon or alternate
        }
        binding.etPassword.setSelection(binding.etPassword.text.length)
    }

    private fun handleLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            showCustomDialog("Wait!", "Please fill in all fields to login.", false)
            return
        }

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val usersJson = sharedPref.getString("user_list", "[]")
        val type = object : TypeToken<List<UserModel>>() {}.type
        val userList: List<UserModel> = gson.fromJson(usersJson, type)

        val user = userList.find { it.email == email && it.password == password }

        if (user != null) {
            with(sharedPref.edit()) {
                putString("current_user_email", user.email)
                putString("username", user.username)
                putString("email", user.email)
                apply()
            }
            showCustomDialog("Success!", "Welcome back, ${user.username}!", true)
        } else {
            showCustomDialog("Error", "Invalid email or password. Please try again.", false)
        }
    }

    private fun showCustomDialog(title: String, message: String, isSuccess: Boolean) {
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tvDialogTitle.text = title
        dialogBinding.tvDialogMessage.text = message
        dialogBinding.btnPositive.text = if (isSuccess) "Let's Go" else "Try Again"
        dialogBinding.btnNegative.visibility = View.GONE

        dialogBinding.btnPositive.setOnClickListener {
            dialog.dismiss()
            if (isSuccess) {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        dialog.setCancelable(false)
        dialog.show()
    }
}