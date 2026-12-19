package fr.jeedomauto.app.car

import androidx.car.app.CarContext
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import fr.jeedomauto.app.R
import fr.jeedomauto.app.data.Command
import fr.jeedomauto.app.data.JeedomRepository

/** Détail d'un équipement : valeurs (infos) puis boutons (actions). */
class EquipmentScreen(
    carContext: CarContext,
    private val equipmentId: String,
    private val equipmentName: String,
) : LoadingScreen(carContext) {

    private var commands: List<Command> = emptyList()

    override suspend fun fetch(forceRefresh: Boolean) {
        JeedomRepository.objects(settings, forceRefresh)
        val cmds = JeedomRepository.findEquipment(equipmentId)?.commands.orEmpty()
        commands = cmds.filter { it.isVisible && it.isInfo } +
            cmds.filter { it.isVisible && it.isExecutable }
    }

    override fun buildTemplate(): Template {
        val builder = ListTemplate.Builder()
            .setTitle(equipmentName)
            .setHeaderAction(Action.BACK)
            .setActionStrip(carContext.refreshStrip { load(forceRefresh = true) })

        if (isLoading) return builder.setLoading(true).build()

        val items = ItemList.Builder().setNoItemsMessage("Aucune commande utilisable")
        commands.take(carContext.contentLimit(LIMIT_LIST)).forEach { cmd ->
            items.addItem(commandRow(cmd))
        }
        return builder.setSingleList(items.build()).build()
    }

    private fun commandRow(cmd: Command): Row {
        val row = Row.Builder().setTitle(cmd.name)
        return if (cmd.isInfo) {
            row.addText(cmd.displayValue())
                .setImage(carContext.icon(R.drawable.ic_info))
                .build()
        } else {
            row.addText("Appuyer pour exécuter")
                .setImage(carContext.icon(R.drawable.ic_action))
                .setOnClickListener { execute(cmd.id, cmd.name) }
                .build()
        }
    }
}
