package fr.jeedomauto.app.data

/** Objet Jeedom (pièce / zone) avec ses équipements. */
data class JeeObject(
    val id: String,
    val name: String,
    val isVisible: Boolean,
    val equipments: List<Equipment>,
)

/** Équipement Jeedom (eqLogic). */
data class Equipment(
    val id: String,
    val name: String,
    val objectId: String?,
    val isEnable: Boolean,
    val isVisible: Boolean,
    val commands: List<Command>,
)

/** Commande Jeedom : "info" (valeur) ou "action" (bouton). */
data class Command(
    val id: String,
    val name: String,
    val type: String,
    val subType: String,
    val unit: String,
    val state: String?,
    val isVisible: Boolean,
    val equipmentName: String,
) {
    val isAction get() = type == "action"
    val isInfo get() = type == "info"

    /** Les actions sans paramètre (subType "other") sont exécutables depuis la voiture. */
    val isExecutable get() = isAction && subType == "other"

    fun displayValue(): String {
        val v = state ?: return "—"
        if (subType == "binary") {
            return if (v == "1" || v.equals("true", true)) "Oui" else "Non"
        }
        return if (unit.isBlank()) v else "$v $unit"
    }
}
