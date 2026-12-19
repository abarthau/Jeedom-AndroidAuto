package fr.jeedomauto.app

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import fr.jeedomauto.app.data.JeedomClient
import fr.jeedomauto.app.data.JeedomRepository
import fr.jeedomauto.app.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Écran de configuration sur le téléphone. */
class MainActivity : Activity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var settings: Settings

    private lateinit var editUrl: EditText
    private lateinit var editApiKey: EditText
    private lateinit var editObjects: EditText
    private lateinit var editFavorites: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        settings = Settings(this)

        editUrl = findViewById(R.id.editUrl)
        editApiKey = findViewById(R.id.editApiKey)
        editObjects = findViewById(R.id.editObjects)
        editFavorites = findViewById(R.id.editFavorites)
        status = findViewById(R.id.textStatus)

        editUrl.setText(settings.url)
        editApiKey.setText(settings.apiKey)
        editObjects.setText(settings.objectIds)
        editFavorites.setText(settings.favoriteIds)

        findViewById<CheckBox>(R.id.checkShowKey).setOnCheckedChangeListener { _, show ->
            setApiKeyVisible(show)
        }
        setApiKeyVisible(false)

        findViewById<Button>(R.id.btnSave).setOnClickListener { save() }
        findViewById<Button>(R.id.btnTest).setOnClickListener { test() }
    }

    /** Affiche la clé en clair ou masquée, sans perdre la position du curseur. */
    private fun setApiKeyVisible(visible: Boolean) {
        val cursor = editApiKey.selectionEnd
        val variation = if (visible) InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        else InputType.TYPE_TEXT_VARIATION_PASSWORD
        editApiKey.inputType = InputType.TYPE_CLASS_TEXT or variation
        editApiKey.typeface = Typeface.MONOSPACE
        editApiKey.setSelection(cursor.coerceIn(0, editApiKey.text.length))
    }

    private fun save() {
        settings.url = editUrl.text.toString()
        settings.apiKey = editApiKey.text.toString()
        settings.objectIds = editObjects.text.toString()
        settings.favoriteIds = editFavorites.text.toString()
        JeedomRepository.invalidate()
        status.text = "Réglages enregistrés."
    }

    private fun test() {
        save()
        status.text = "Connexion en cours…"
        scope.launch {
            status.text = try {
                val client = JeedomClient(settings)
                val version = client.ping()
                val objects = client.fullObjects()
                buildString {
                    appendLine("Connexion OK — Jeedom $version")
                    appendLine()
                    appendLine("Objets disponibles (ID : nom) :")
                    objects.forEach { o ->
                        appendLine("• ${o.id} : ${o.name}")
                        o.equipments.forEach { eq ->
                            eq.commands.filter { it.isVisible && (it.isInfo || it.isExecutable) }.forEach { c ->
                                appendLine("    ${c.id} : ${eq.name} › ${c.name} (${c.type})")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                "Échec : ${e.message ?: e.javaClass.simpleName}"
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
