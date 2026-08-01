package com.agent.framework

import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.agent.framework.service.AgentModeController

class MainActivity : AppCompatActivity() {

    private lateinit var controller: AgentModeController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        controller = AgentModeController(this)
        
        val pathGroup = findViewById<RadioGroup>(R.id.pathRadioGroup)
        val securityGroup = findViewById<RadioGroup>(R.id.securityRadioGroup)
        val applyBtn = findViewById<Button>(R.id.applyConfigBtn)

        // Init views from existing config
        when(controller.getActivePath()) {
            AgentModeController.OperatingPath.USER_OBSERVED -> pathGroup.check(R.id.pathObserved)
            AgentModeController.OperatingPath.RELIABILITY -> pathGroup.check(R.id.pathReliability)
            AgentModeController.OperatingPath.PERSONALIZED -> pathGroup.check(R.id.pathPersonalized)
        }

        when(controller.getSecurityLevel()) {
            AgentModeController.SecurityLevel.LOCKED -> securityGroup.check(R.id.securityLocked)
            AgentModeController.SecurityLevel.PROTECTED -> securityGroup.check(R.id.securityProtected)
            AgentModeController.SecurityLevel.UNRESTRICTED -> securityGroup.check(R.id.securityUnrestricted)
        }

        applyBtn.setOnClickListener {
            val selectedPath = when(pathGroup.checkedRadioButtonId) {
                R.id.pathReliability -> AgentModeController.OperatingPath.RELIABILITY
                R.id.pathPersonalized -> AgentModeController.OperatingPath.PERSONALIZED
                else -> AgentModeController.OperatingPath.USER_OBSERVED
            }

            val selectedSecurity = when(securityGroup.checkedRadioButtonId) {
                R.id.securityProtected -> AgentModeController.SecurityLevel.PROTECTED
                R.id.securityUnrestricted -> AgentModeController.SecurityLevel.UNRESTRICTED
                else -> AgentModeController.SecurityLevel.LOCKED
            }

            // Security Policy Guard: Logic for Bio-Authentication trigger
            if (selectedSecurity == AgentModeController.SecurityLevel.UNRESTRICTED) {
                com.agent.framework.security.BiometricGuard(this).authenticate(
                    onSuccess = { saveConfig(selectedPath, selectedSecurity) },
                    onError = { Toast.makeText(this, "Biometric Auth Failed", Toast.LENGTH_SHORT).show() }
                )
            } else {
                saveConfig(selectedPath, selectedSecurity)
            }
        }
    }

    private fun saveConfig(path: AgentModeController.OperatingPath, security: AgentModeController.SecurityLevel) {
        controller.setPath(path)
        controller.setSecurityLevel(security)
        Toast.makeText(this, "Agent Config Secured: ${path.name}", Toast.LENGTH_LONG).show()
    }
}
