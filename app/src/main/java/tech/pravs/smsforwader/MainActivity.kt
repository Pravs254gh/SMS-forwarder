package tech.pravs.smsforwader

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var phoneEditText: TextInputEditText
    private lateinit var enableSwitch: SwitchMaterial
    private lateinit var saveButton: Button
    private lateinit var statusText: TextView

    private val prefsName = "sms_forwarder"
    private val REQ_PERMS = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        phoneEditText = findViewById(R.id.phoneEditText)
        enableSwitch = findViewById(R.id.enableSwitch)
        saveButton = findViewById(R.id.saveButton)
        statusText = findViewById(R.id.statusText)

        requestPermissionsIfNeeded()
        loadSettings()
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        if (prefs.getBoolean("enabled", false)) {
            startForwarderService()
        }


        saveButton.setOnClickListener {
            saveSettings()
        }
    }

    private fun requestPermissionsIfNeeded() {
        val perms = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS
        )

        val missing = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQ_PERMS)
        }
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        val number = prefs.getString("target_number", "") ?: ""
        val enabled = prefs.getBoolean("enabled", false)

        phoneEditText.setText(number)
        enableSwitch.isChecked = enabled
        updateStatus(enabled)
    }

    private fun saveSettings() {
        val number = phoneEditText.text?.toString()?.trim() ?: ""
        val enabled = enableSwitch.isChecked

        if (enabled && number.isEmpty()) {
            Toast.makeText(this, "Enter a phone number first!", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        prefs.edit()
            .putString("target_number", number)
            .putBoolean("enabled", enabled)
            .apply()

        updateStatus(enabled)

        if (enabled) {
            startForwarderService()
        } else {
            stopForwarderService()
        }

        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
    }

    private fun startForwarderService() {
        val intent = Intent(this, ForwarderService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopForwarderService() {
        val intent = Intent(this, ForwarderService::class.java)
        stopService(intent)
    }


    private fun updateStatus(enabled: Boolean) {
        statusText.text = if (enabled) {
            "Status: Forwarding ENABLED"
        } else {
            "Status: Disabled"
        }
    }
}