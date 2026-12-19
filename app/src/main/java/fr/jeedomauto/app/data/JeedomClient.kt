package fr.jeedomauto.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class JeedomException(message: String) : Exception(message)

/**
 * Client de l'API JSON-RPC 2.0 de Jeedom : URL_JEEDOM/core/api/jeeApi.php
 * Doc : https://doc.jeedom.com/fr_FR/core/4.4/jsonrpc_api
 */
class JeedomClient(private val baseUrl: String, private val apiKey: String) {

    constructor(settings: Settings) : this(settings.url, settings.apiKey)

    private val requestId = AtomicInteger(1)

    private suspend fun call(method: String, params: JSONObject = JSONObject()): Any? =
        withContext(Dispatchers.IO) {
            params.put("apikey", apiKey)
            val body = JSONObject()
                .put("jsonrpc", "2.0")
                .put("id", requestId.getAndIncrement())
                .put("method", method)
                .put("params", params)
                .toString()
                .toRequestBody(JSON)

            val request = Request.Builder()
                .url("$baseUrl/core/api/jeeApi.php")
                .post(body)
                .build()

            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw JeedomException("HTTP ${response.code}")
                val text = response.body?.string().orEmpty()
                val json = try {
                    JSONObject(text)
                } catch (e: Exception) {
                    throw JeedomException("Réponse invalide de Jeedom (vérifiez l'URL)")
                }
                json.optJSONObject("error")?.let {
                    throw JeedomException(it.optString("message", "Erreur Jeedom"))
                }
                json.opt("result")
            }
        }

    /** Vérifie la connexion ; renvoie la version de Jeedom si possible. */
    suspend fun ping(): String {
        call("ping")
        return try { call("version")?.toString() ?: "?" } catch (e: JeedomException) { "?" }
    }

    /** Tous les objets avec leurs équipements et commandes (avec l'état des infos). */
    suspend fun fullObjects(): List<JeeObject> {
        val arr = call("jeeObject::full") as? JSONArray ?: return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.map(::parseObject)
    }

    /** Exécute une commande action (ou lit une info). */
    suspend fun execCmd(id: String): Any? = call("cmd::execCmd", JSONObject().put("id", id))

    private fun parseObject(o: JSONObject): JeeObject {
        val eqs = o.optJSONArray("eqLogics") ?: JSONArray()
        return JeeObject(
            id = o.optString("id"),
            name = o.optString("name"),
            isVisible = o.optString("isVisible", "1") == "1",
            equipments = (0 until eqs.length()).mapNotNull { eqs.optJSONObject(it) }.map(::parseEquipment),
        )
    }

    private fun parseEquipment(e: JSONObject): Equipment {
        val name = e.optString("name")
        val cmds = e.optJSONArray("cmds") ?: JSONArray()
        return Equipment(
            id = e.optString("id"),
            name = name,
            objectId = e.optString("object_id").takeIf { it.isNotEmpty() && it != "null" },
            isEnable = e.optString("isEnable", "1") == "1",
            isVisible = e.optString("isVisible", "1") == "1",
            commands = (0 until cmds.length()).mapNotNull { cmds.optJSONObject(it) }
                .map { parseCommand(it, name) },
        )
    }

    private fun parseCommand(c: JSONObject, eqName: String): Command {
        val state = when {
            c.has("state") && !c.isNull("state") -> c.optString("state")
            c.has("currentValue") && !c.isNull("currentValue") -> c.optString("currentValue")
            else -> null
        }
        return Command(
            id = c.optString("id"),
            name = c.optString("name"),
            type = c.optString("type"),
            subType = c.optString("subType"),
            unit = c.optString("unite").ifEmpty { c.optString("unit") }.takeIf { it != "null" }.orEmpty(),
            state = state,
            isVisible = c.optString("isVisible", "1") == "1",
            equipmentName = eqName,
        )
    }

    companion object {
        private val JSON = "application/json; charset=utf-8".toMediaType()
        private val http = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
