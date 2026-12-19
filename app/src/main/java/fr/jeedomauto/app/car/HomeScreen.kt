package fr.jeedomauto.app.car

import androidx.car.app.CarContext
import androidx.car.app.model.Action
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ItemList
import androidx.car.app.model.Template
import fr.jeedomauto.app.R
import fr.jeedomauto.app.data.JeeObject
import fr.jeedomauto.app.data.JeedomRepository

/** Accueil : grille "Favoris" + objets Jeedom (pièces). */
class HomeScreen(carContext: CarContext) : LoadingScreen(carContext) {

    private var objects: List<JeeObject> = emptyList()

    override suspend fun fetch(forceRefresh: Boolean) {
        objects = JeedomRepository.displayedObjects(settings, forceRefresh)
    }

    override fun buildTemplate(): Template {
        val builder = GridTemplate.Builder()
            .setTitle("Jeedom")
            .setHeaderAction(Action.APP_ICON)
            .setActionStrip(carContext.refreshStrip { load(forceRefresh = true) })

        if (isLoading) return builder.setLoading(true).build()

        val items = ItemList.Builder().setNoItemsMessage("Aucun objet à afficher")
        val tiles = mutableListOf<GridItem>()

        if (settings.favoriteIdList().isNotEmpty()) {
            tiles += GridItem.Builder()
                .setTitle("Favoris")
                .setImage(carContext.icon(R.drawable.ic_star), GridItem.IMAGE_TYPE_ICON)
                .setOnClickListener { screenManager.push(FavoritesScreen(carContext)) }
                .build()
        }
        objects.forEach { obj ->
            tiles += GridItem.Builder()
                .setTitle(obj.name)
                .setText("${obj.equipments.count { it.isEnable && it.isVisible }} équipements")
                .setImage(carContext.icon(R.drawable.ic_home), GridItem.IMAGE_TYPE_ICON)
                .setOnClickListener { screenManager.push(ObjectScreen(carContext, obj.id, obj.name)) }
                .build()
        }
        tiles.take(carContext.contentLimit(LIMIT_GRID)).forEach(items::addItem)
        return builder.setSingleList(items.build()).build()
    }
}
