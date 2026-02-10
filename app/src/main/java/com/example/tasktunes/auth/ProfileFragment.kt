package com.example.tasktunes.auth

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.tasktunes.databinding.FragmentProfileBinding
import com.example.tasktunes.databinding.LayoutCustomDialogBinding
import com.example.tasktunes.databinding.LayoutEditUsernameDialogBinding
import com.example.tasktunes.splash.SplashActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileOutputStream

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var currentUserEmail: String = ""

    private val selectImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { copyImageToInternalStorage(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        currentUserEmail = sharedPref.getString("current_user_email", "") ?: ""

        loadUserProfile()
        loadUserStats()
        
        binding.avatarContainer.setOnClickListener {
            selectImageLauncher.launch(arrayOf("image/*"))
        }

        binding.btnEditUsername.setOnClickListener {
            showEditUsernameDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun loadUserProfile() {
        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "User")
        val email = sharedPref.getString("email", "email@example.com")
        
        val imagePath = sharedPref.getString("profile_image_path_$currentUserEmail", null)
        
        binding.tvProfileName.text = username
        binding.tvProfileEmail.text = email
        
        if (imagePath != null) {
            val file = File(imagePath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.ivAvatar.setImageBitmap(bitmap)
                binding.ivAvatar.imageTintList = null
                binding.ivAvatar.background = null
                binding.ivAvatar.setPadding(0, 0, 0, 0)
            }
        } else {
            binding.ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            binding.ivAvatar.imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            binding.ivAvatar.setPadding(40, 40, 40, 40)
        }
    }

    private fun copyImageToInternalStorage(uri: Uri) {
        try {
            val inputStream = requireActivity().contentResolver.openInputStream(uri)
            val fileName = "profile_pic_${currentUserEmail.hashCode()}.jpg"
            val file = File(requireActivity().filesDir, fileName)
            val outputStream = FileOutputStream(file)
            
            inputStream?.use { input -> outputStream.use { output -> input.copyTo(output) } }

            val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            sharedPref.edit().putString("profile_image_path_$currentUserEmail", file.absolutePath).apply()
            
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            requireActivity().runOnUiThread {
                binding.ivAvatar.setImageBitmap(bitmap)
                binding.ivAvatar.imageTintList = null
                binding.ivAvatar.background = null
                binding.ivAvatar.setPadding(0, 0, 0, 0)
                showSuccessDialog("Avatar Updated!", "Looking good! Your new profile picture has been saved.")
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Failed to update avatar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadUserStats() {
        val statsPref = requireActivity().getSharedPreferences("UserStats_$currentUserEmail", Context.MODE_PRIVATE)
        val totalSessions = statsPref.getInt("total_sessions", 0)
        val totalMinutes = statsPref.getInt("total_minutes", 0)

        binding.tvStatsSessions.text = totalSessions.toString()
        binding.tvStatsMinutes.text = totalMinutes.toString()
    }

    private fun showEditUsernameDialog() {
        val dialogBinding = LayoutEditUsernameDialogBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext()).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentName = sharedPref.getString("username", "")
        dialogBinding.etNewUsername.setText(currentName)

        dialogBinding.btnSave.setOnClickListener {
            val newName = dialogBinding.etNewUsername.text.toString().trim()
            if (newName.isNotEmpty()) {
                val gson = Gson()
                val usersJson = sharedPref.getString("user_list", "[]")
                val type = object : TypeToken<MutableList<UserModel>>() {}.type
                val userList: MutableList<UserModel> = gson.fromJson(usersJson, type)
                
                val userIndex = userList.indexOfFirst { it.email == currentUserEmail }
                if (userIndex != -1) {
                    userList[userIndex] = userList[userIndex].copy(username = newName)
                    sharedPref.edit().putString("user_list", gson.toJson(userList)).apply()
                }

                sharedPref.edit().putString("username", newName).apply()
                binding.tvProfileName.text = newName
                dialog.dismiss()
                showSuccessDialog("Success!", "Your username has been updated to $newName")
            }
        }

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showSuccessDialog(title: String, message: String) {
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext()).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogBinding.tvDialogTitle.text = title
        dialogBinding.tvDialogMessage.text = message
        dialogBinding.btnPositive.text = "Great"
        dialogBinding.btnNegative.visibility = View.GONE
        dialogBinding.btnPositive.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showLogoutDialog() {
        val dialogBinding = LayoutCustomDialogBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext()).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogBinding.tvDialogTitle.text = "Logout?"
        dialogBinding.tvDialogMessage.text = "Are you sure you want to logout from TaskTunes?"
        dialogBinding.btnPositive.text = "Logout"
        dialogBinding.btnNegative.text = "Stay Here"
        dialogBinding.btnPositive.setOnClickListener { dialog.dismiss(); performLogout() }
        dialogBinding.btnNegative.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun performLogout() {
        val intent = Intent(requireContext(), SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}