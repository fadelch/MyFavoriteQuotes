package com.example.myfavoritequotes.landing

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myfavoritequotes.R
import com.example.myfavoritequotes.databinding.ActivityMainBinding
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import com.example.myfavoritequotes.base.DataStoreManager
import com.example.myfavoritequotes.landing.viewmodels.SettingsViewModel
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
class MainActivity : AppCompatActivity() {
    private lateinit var _binding: ActivityMainBinding
    private val _viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {

            _viewModel.liveThemeMode().value == null &&
                    _viewModel.liveThemeBusy().value == true

        }

        enableEdgeToEdge()

        _binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(_binding.root)

        setObserves()

        if (_viewModel.liveThemeMode().value == null) {

            _viewModel.getThemeMode(applicationContext)

        }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    private fun setObserves() {

        _viewModel.liveThemeMode().observe(this) { themeMode ->

            handleThemeMode(themeMode)

        }
    }

    private fun handleThemeMode(themeMode: Int) {

        val mode = when (themeMode) {

            DataStoreManager.THEME_LIGHT -> {

                AppCompatDelegate.MODE_NIGHT_NO

            }

            DataStoreManager.THEME_DARK -> {

                AppCompatDelegate.MODE_NIGHT_YES

            }

            else -> {

                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

            }
        }

        if (AppCompatDelegate.getDefaultNightMode() != mode) {

            AppCompatDelegate.setDefaultNightMode(mode)

        }
    }
}