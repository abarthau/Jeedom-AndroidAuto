package fr.jeedomauto.app.car

import android.content.Intent
import androidx.car.app.Screen
import androidx.car.app.Session
import fr.jeedomauto.app.data.Settings

class JeedomSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen =
        if (Settings(carContext).isConfigured) HomeScreen(carContext) else SetupScreen(carContext)
}
