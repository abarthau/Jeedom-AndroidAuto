package fr.jeedomauto.app.data

/**
 * Cache en mémoire des données Jeedom partagé entre les écrans Android Auto,
 * pour ne pas rappeler jeeObject::full à chaque navigation.
 */
object JeedomRepository {
    @Volatile private var cache: List<JeeObject> = emptyList()
    @Volatile private var cacheTime = 0L
    private const val MAX_AGE_MS = 5_000L

    suspend fun objects(settings: Settings, forceRefresh: Boolean = false): List<JeeObject> {
        val now = System.currentTimeMillis()
        if (forceRefresh || cache.isEmpty() || now - cacheTime > MAX_AGE_MS) {
            cache = JeedomClient(settings).fullObjects()
            cacheTime = now
        }
        return cache
    }

    /** Objets à afficher : ceux choisis dans les réglages, sinon tous les objets visibles. */
    suspend fun displayedObjects(settings: Settings, forceRefresh: Boolean = false): List<JeeObject> {
        val all = objects(settings, forceRefresh)
        val wanted = settings.objectIdList()
        return if (wanted.isEmpty()) {
            all.filter { it.isVisible && it.equipments.any { eq -> eq.isEnable && eq.isVisible } }
        } else {
            wanted.mapNotNull { id -> all.firstOrNull { it.id == id } }
        }
    }

    fun findObject(id: String) = cache.firstOrNull { it.id == id }

    fun findEquipment(id: String) =
        cache.asSequence().flatMap { it.equipments }.firstOrNull { it.id == id }

    suspend fun favorites(settings: Settings, forceRefresh: Boolean = false): List<Command> {
        val all = objects(settings, forceRefresh)
            .flatMap { it.equipments }.flatMap { it.commands }.associateBy { it.id }
        return settings.favoriteIdList().mapNotNull { all[it] }
    }

    fun invalidate() { cacheTime = 0L }
}
