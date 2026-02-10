package com.example.tasktunes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.tasktunes.auth.ProfileFragment
import com.example.tasktunes.crud.AddTaskActivity
import com.example.tasktunes.databinding.ActivityMainBinding
import com.example.tasktunes.history.HistoryFragment
import com.example.tasktunes.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadFragment(HomeFragment(), "home")
        setupNavigation()
    }

    private fun setupNavigation() {
        binding.navHome.setOnClickListener {
            updateNavUI("home")
            loadFragment(HomeFragment(), "home")
        }

        binding.navAdd.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            startActivity(intent)
        }

        binding.navHistory.setOnClickListener {
            updateNavUI("history")
            loadFragment(HistoryFragment(), "history")
        }
    }

    fun loadFragment(fragment: Fragment, tag: String) {
        val currentFragment = supportFragmentManager.findFragmentByTag(tag)
        if (currentFragment != null && currentFragment.isVisible) return

        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragment_container, fragment, tag)
            .commit()
            
        // If we move to profile, deselect home and history in bottom nav
        if (tag == "profile") {
            updateNavUI("profile")
        }
    }

    fun updateNavUI(activeTag: String) {
        // Reset all
        listOf(binding.navHome, binding.navHistory).forEach {
            it.setBackgroundResource(android.R.color.transparent)
            it.setColorFilter(getColor(R.color.black))
        }

        // Set active
        when (activeTag) {
            "home" -> {
                binding.navHome.setBackgroundResource(R.drawable.bg_button_settings)
                binding.navHome.setColorFilter(getColor(R.color.white))
            }
            "history" -> {
                binding.navHistory.setBackgroundResource(R.drawable.bg_button_settings)
                binding.navHistory.setColorFilter(getColor(R.color.white))
            }
            "profile" -> {
                // When in profile, nothing in bottom nav is highlighted as per your requested structure
            }
        }
    }
}