package fr.jeedomauto.app.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
import fr.jeedomauto.app.data.Settings

/** Affiché tant que l'URL et la clé API n'ont pas été saisies sur le téléphone. */
class SetupScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template =
        MessageTemplate.Builder(
            "Ouvrez Jeedom Auto sur votre téléphone (à l'arrêt) pour saisir l'URL de Jeedom et la clé API."
        )
            .setTitle("Configuration requise")
            .setHeaderAction(Action.APP_ICON)
            .addAction(
                Action.Builder()
                    .setTitle("C'est fait")
                    .setOnClickListener {
                        if (Settings(carContext).isConfigured) {
                            screenManager.push(HomeScreen(carContext))
                        } else {
                            carContext.toast("Pas encore configuré")
                        }
                    }
                    .build()
            )
            .build()
}
