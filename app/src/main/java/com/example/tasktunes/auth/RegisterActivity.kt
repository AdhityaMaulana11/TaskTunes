package com.example.tasktunes.auth

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tasktunes.databinding.ActivityRegisterBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            handleRegister()
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
        }

        binding.btnTogglePassword.setOnClickListener {
            togglePasswordVisibility()
        }
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        if (isPasswordVisible) {
            binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view)
        } else {
            binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view)
        }
        binding.etPassword.setSelection(binding.etPassword.text.length)
    }

    private fun handleRegister() {
        val email = binding.etEmail.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showCustomDialog("Wait!", "All fields are required to register.", false)
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showCustomDialog("Oops!", "Please enter a valid email address.", false)
            return
        }

        if (password.length < 6) {
            showCustomDialog("Security First", "Password must be at least 6 characters.", false)
            return
        }

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val usersJson = sharedPref.getString("user_list", "[]")
        val type = object : TypeToken<MutableList<UserModel>>() {}.type
        val userList: MutableList<UserModel> = gson.fromJson(usersJson, type)

        if (userList.any { it.email == email }) {
            showCustomDialog("Error", "Email already registered. Try logging in.", false)
            return
        }

        val newUser = UserModel(email, username, password)
        userList.add(newUser)
        sharedPref.edit().putString("user_list", gson.toJson(userList)).apply()

        showCustomDialog("Welcome!", "Registration successful! You can login now.", true)
    }

    private fun showCustomDialog(title: String, message: String, isSuccess: Boolean) {
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tvDialogTitle.text = title
        dialogBinding.tvDialogMessage.text = message
        dialogBinding.btnPositive.text = if (isSuccess) "Go to Login" else "Try Again"
        dialogBinding.btnNegative.visibility = View.GONE

        dialogBinding.btnPositive.setOnClickListener {
            dialog.dismiss()
            if (isSuccess) finish()
        }

        dialog.setCancelable(false)
        dialog.show()
    }
}