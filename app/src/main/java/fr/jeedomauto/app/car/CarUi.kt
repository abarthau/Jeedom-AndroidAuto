package fr.jeedomauto.app.car

import androidx.annotation.DrawableRes
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.core.graphics.drawable.IconCompat
import fr.jeedomauto.app.R

internal fun CarContext.icon(@DrawableRes res: Int): CarIcon =
    CarIcon.Builder(IconCompat.createWithResource(this, res)).build()

internal fun CarContext.toast(text: String) =
    CarToast.makeText(this, text, CarToast.LENGTH_SHORT).show()

/** Nombre maximal d'éléments autorisé par l'hôte (6 par défaut sur les anciens hôtes). */
internal fun CarContext.contentLimit(type: Int): Int = try {
    if (carAppApiLevel >= 2) getCarService(ConstraintManager::class.java).getContentLimit(type) else 6
} catch (e: Exception) {
    6
}

internal fun CarContext.refreshStrip(onRefresh: () -> Unit): ActionStrip =
    ActionStrip.Builder()
        .addAction(
            Action.Builder()
                .setIcon(icon(R.drawable.ic_refresh))
                .setOnClickListener { onRefresh() }
                .build()
        )
        .build()

internal val LIMIT_GRID = ConstraintManager.CONTENT_LIMIT_TYPE_GRID
internal val LIMIT_LIST = ConstraintManager.CONTENT_LIMIT_TYPE_LIST
