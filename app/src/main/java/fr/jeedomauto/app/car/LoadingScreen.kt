package fr.jeedomauto.app.car

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import fr.jeedomauto.app.data.JeedomClient
import fr.jeedomauto.app.data.JeedomRepository
import fr.jeedomauto.app.data.Settings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Écran qui charge ses données Jeedom en arrière-plan, se rafraîchit à chaque affichage
 * et affiche un message d'erreur avec "Réessayer" en cas d'échec.
 */
abstract class LoadingScreen(carContext: CarContext) : Screen(carContext) {

    protected val settings = Settings(carContext)
    protected var isLoading = true
        private set
    private var error: String? = null

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = load()
        })
    }

    protected fun load(forceRefresh: Boolean = false) {
        lifecycleScope.launch {
            try {
                fetch(forceRefresh)
                error = null
            } catch (e: Exception) {
                error = e.message ?: e.javaClass.simpleName
            }
            isLoading = false
            invalidate()
        }
    }

    /** Exécute une commande action Jeedom puis rafraîchit l'écran. */
    protected fun execute(cmdId: String, label: String) {
        lifecycleScope.launch {
            try {
                JeedomClient(settings).execCmd(cmdId)
                carContext.toast("$label : OK")
                JeedomRepository.invalidate()
                delay(1500)
                load(forceRefresh = true)
            } catch (e: Exception) {
                carContext.toast("Échec : ${e.message}")
            }
        }
    }

    protected abstract suspend fun fetch(forceRefresh: Boolean)
    protected abstract fun buildTemplate(): Template

    final override fun onGetTemplate(): Template {
        val err = error ?: return buildTemplate()
        return MessageTemplate.Builder("Impossible de joindre Jeedom :\n$err")
            .setTitle("Erreur")
            .setHeaderAction(Action.BACK)
            .addAction(
                Action.Builder()
                    .setTitle("Réessayer")
                    .setOnClickListener { error = null; isLoading = true; invalidate(); load(true) }
                    .build()
            )
            .build()
    }
}
