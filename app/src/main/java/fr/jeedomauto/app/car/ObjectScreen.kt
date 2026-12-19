package fr.jeedomauto.app.car

import androidx.car.app.CarContext
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import fr.jeedomauto.app.R
import fr.jeedomauto.app.data.Equipment
import fr.jeedomauto.app.data.JeedomRepository

/** Liste des équipements d'un objet, avec un résumé de leurs valeurs. */
class ObjectScreen(
    carContext: CarContext,
    private val objectId: String,
    private val objectName: String,
) : LoadingScreen(carContext) {

    private var equipments: List<Equipment> = emptyList()

    override suspend fun fetch(forceRefresh: Boolean) {
        JeedomRepository.objects(settings, forceRefresh)
        equipments = JeedomRepository.findObject(objectId)?.equipments
            ?.filter { it.isEnable && it.isVisible }
            .orEmpty()
    }

    override fun buildTemplate(): Template {
        val builder = ListTemplate.Builder()
            .setTitle(objectName)
            .setHeaderAction(Action.BACK)
            .setActionStrip(carContext.refreshStrip { load(forceRefresh = true) })

        if (isLoading) return builder.setLoading(true).build()

        val items = ItemList.Builder().setNoItemsMessage("Aucun équipement")
        equipments.take(carContext.contentLimit(LIMIT_LIST)).forEach { eq ->
            val summary = eq.commands
                .filter { it.isInfo && it.isVisible }
                .take(3)
                .joinToString(" · ") { "${it.name} ${it.displayValue()}" }
            val row = Row.Builder()
                .setTitle(eq.name)
                .setImage(carContext.icon(R.drawable.ic_device))
                .setBrowsable(true)
                .setOnClickListener { screenManager.push(EquipmentScreen(carContext, eq.id, eq.name)) }
            if (summary.isNotEmpty()) row.addText(summary)
            items.addItem(row.build())
        }
        return builder.setSingleList(items.build()).build()
    }
}
