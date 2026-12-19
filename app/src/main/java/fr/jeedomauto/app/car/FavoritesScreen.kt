package fr.jeedomauto.app.car

import androidx.car.app.CarContext
import androidx.car.app.model.Action
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ItemList
import androidx.car.app.model.Template
import fr.jeedomauto.app.R
import fr.jeedomauto.app.data.Command
import fr.jeedomauto.app.data.JeedomRepository

/**
 * "Design" personnalisé : grille des commandes favorites choisies dans les réglages
 * (valeurs et boutons d'action mélangés, dans l'ordre saisi).
 */
class FavoritesScreen(carContext: CarContext) : LoadingScreen(carContext) {

    private var commands: List<Command> = emptyList()

    override suspend fun fetch(forceRefresh: Boolean) {
        commands = JeedomRepository.favorites(settings, forceRefresh)
    }

    override fun buildTemplate(): Template {
        val builder = GridTemplate.Builder()
            .setTitle("Favoris")
            .setHeaderAction(Action.BACK)
            .setActionStrip(carContext.refreshStrip { load(forceRefresh = true) })

        if (isLoading) return builder.setLoading(true).build()

        val items = ItemList.Builder().setNoItemsMessage("Aucun favori trouvé")
        commands.take(carContext.contentLimit(LIMIT_GRID)).forEach { cmd ->
            val tile = GridItem.Builder().setTitle(cmd.name)
            if (cmd.isInfo) {
                tile.setText(cmd.displayValue())
                    .setImage(carContext.icon(R.drawable.ic_info), GridItem.IMAGE_TYPE_ICON)
            } else {
                tile.setText(cmd.equipmentName)
                    .setImage(carContext.icon(R.drawable.ic_action), GridItem.IMAGE_TYPE_ICON)
                if (cmd.isExecutable) tile.setOnClickListener { execute(cmd.id, cmd.name) }
            }
            items.addItem(tile.build())
        }
        return builder.setSingleList(items.build()).build()
    }
}
