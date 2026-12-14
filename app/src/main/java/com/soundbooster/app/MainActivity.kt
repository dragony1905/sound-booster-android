package com.soundbooster.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.soundbooster.app.databinding.ActivityMainBinding
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var audioManager: AudioManager
    private var isUpdatingUi = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        startBoosterService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        setupBoostControls()
        setupPresets()
        setupMediaVolumeSlider()
        syncUiFromService()

        AudioBoosterService.onStateChanged = {
            runOnUiThread { syncUiFromService() }
        }
    }

    override fun onResume() {
        super.onResume()
        updateMediaVolumeSlider()
        syncUiFromService()
    }

    override fun onDestroy() {
        AudioBoosterService.onStateChanged = null
        super.onDestroy()
    }

    private fun setupBoostControls() {
        binding.switchBooster.setOnCheckedChangeListener { _, isChecked ->
            if (isUpdatingUi) return@setOnCheckedChangeListener
            if (isChecked) {
                requestPermissionAndStart()
            } else {
                val intent = Intent(this, AudioBoosterService::class.java).apply {
                    action = AudioBoosterService.ACTION_STOP
                }
                startService(intent)
            }
        }

        binding.sliderBoost.addOnChangeListener { _, value, fromUser ->
            val percent = value.roundToInt()
            updateBoostLabels(percent)
            if (fromUser && AudioBoosterService.isRunning) {
                val intent = Intent(this, AudioBoosterService::class.java).apply {
                    action = AudioBoosterService.ACTION_UPDATE
                    putExtra(AudioBoosterService.EXTRA_BOOST_PERCENT, percent)
                }
                startService(intent)
            }
        }
    }

    private fun setupPresets() {
        binding.chipNormal.setOnClickListener { applyPreset(0) }
        binding.chipMusic.setOnClickListener { applyPreset(60) }
        binding.chipVoice.setOnClickListener { applyPreset(85) }
        binding.chipMovie.setOnClickListener { applyPreset(120) }
        binding.chipMax.setOnClickListener { applyPreset(200) }
    }

    private fun applyPreset(percent: Int) {
        binding.sliderBoost.value = percent.toFloat()
        updateBoostLabels(percent)
        if (AudioBoosterService.isRunning) {
            val intent = Intent(this, AudioBoosterService::class.java).apply {
                action = AudioBoosterService.ACTION_UPDATE
                putExtra(AudioBoosterService.EXTRA_BOOST_PERCENT, percent)
            }
            startService(intent)
        }
    }

    private fun setupMediaVolumeSlider() {
        updateMediaVolumeSlider()
        binding.sliderMediaVolume.addOnChangeListener { _, value, fromUser ->
            if (!fromUser) return@addOnChangeListener
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val targetVol = ((value / 100f) * maxVol).roundToInt().coerceIn(0, maxVol)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
            binding.tvMediaVolume.text = "${value.roundToInt()}%"
        }
    }

    private fun updateMediaVolumeSlider() {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val pct = ((curVol.toFloat() / maxVol.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        binding.sliderMediaVolume.value = pct.toFloat()
        binding.tvMediaVolume.text = "$pct%"
    }

    private fun requestPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startBoosterService()
    }

    private fun startBoosterService() {
        val percent = binding.sliderBoost.value.roundToInt()
        val intent = Intent(this, AudioBoosterService::class.java).apply {
            action = AudioBoosterService.ACTION_START
            putExtra(AudioBoosterService.EXTRA_BOOST_PERCENT, percent)
        }
        ContextCompat.startForegroundService(this, intent)
    }

    private fun updateBoostLabels(percent: Int) {
        val db = percent / 10.0
        binding.tvBoostValue.text = "+$percent% (+${String.format("%.1f", db)} dB)"
        binding.tvWarning.visibility = if (percent >= 120) View.VISIBLE else View.GONE
    }

    private fun syncUiFromService() {
        isUpdatingUi = true
        val running = AudioBoosterService.isRunning
        val percent = AudioBoosterService.currentBoostPercent
        binding.switchBooster.isChecked = running
        binding.sliderBoost.value = percent.toFloat()
        updateBoostLabels(percent)

        if (running) {
            binding.tvStatusTitle.text = "Ses Güçlendirme Aktif"
            binding.tvStatusSubtitle.text = "Arka planda çalışıyor (+$percent%)"
        } else {
            binding.tvStatusTitle.text = "Ses Güçlendirme Kapalı"
            binding.tvStatusSubtitle.text = "Aktifleştirmek için anahtarı açın"
        }

        AudioBoosterService.lastError?.let { err ->
            Toast.makeText(this, err, Toast.LENGTH_SHORT).show()
        }
        isUpdatingUi = false
    }
}
