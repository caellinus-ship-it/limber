package dev.limber.core.body

/** What one tap marks: the whole region on that side (zoomed out) or the single area (zoomed in). */
enum class Granularity { REGION, AREA }

/** Relative zoom (scale ÷ fit scale) from which a tap marks single areas instead of regions. */
const val DETAIL_ZOOM = 2.5f

fun granularityAt(relativeZoom: Float): Granularity = if (relativeZoom >= DETAIL_ZOOM) Granularity.AREA else Granularity.REGION

fun tapTargets(area: BodyArea, granularity: Granularity): List<BodyArea> = when (granularity) {
    Granularity.REGION -> BodyAreas.inRegion(area.region, area.side)
    Granularity.AREA -> listOf(area)
}

/** One line of the "Marked today" list: what it says, its mark, and the areas its buttons change. */
data class MarkRow(val label: String, val mark: Mark, val areaIds: List<String>)

/** Today's marks by area id. Immutable: every change returns a new value. */
data class Marks(val byArea: Map<String, Mark> = emptyMap()) {

    fun markOf(areaId: String): Mark? = byArea[areaId]

    /** True when anything is marked pain (the map only animates its pain pulse then). */
    val hasPain: Boolean get() = byArea.containsValue(Mark.PAIN)

    /**
     * Tight → sore → pain → clear, decided by the area the user actually [tapped]
     * and applied to all [targets]. Using another target's mark could clear a pain
     * mark the user never touched.
     */
    fun cycle(targets: List<BodyArea>, tapped: BodyArea = targets.first()): Marks {
        if (targets.isEmpty()) return this
        val next = when (markOf(tapped.id)) {
            null -> Mark.TIGHT
            Mark.TIGHT -> Mark.SORE
            Mark.SORE -> Mark.PAIN
            Mark.PAIN -> null
        }
        return set(targets.map { it.id }, next)
    }

    /**
     * For marking injuries: a tap on an area that is already marked clears all
     * [targets]; otherwise it sets [mark] on them.
     */
    fun toggle(targets: List<BodyArea>, tapped: BodyArea, mark: Mark): Marks = set(targets.map { it.id }, if (markOf(tapped.id) == null) mark else null)

    /** Sets [mark] on every area in [targets]; null clears them. */
    fun set(targets: List<String>, mark: Mark?): Marks {
        val updated = byArea.toMutableMap()
        for (id in targets) if (mark == null) updated.remove(id) else updated[id] = mark
        return Marks(updated)
    }

    /**
     * The list under the map. A region whose areas on one side all carry the same
     * mark collapses to one row named after the region ("Hamstrings (left)");
     * otherwise each marked area gets its own row. Ordered by region, then side,
     * then catalog order.
     */
    fun rows(): List<MarkRow> {
        val marked = BodyAreas.all.filter { it.id in byArea }
        val groups = marked.groupBy { it.region to it.side }.entries
            .sortedWith(compareBy({ it.key.first.ordinal }, { sideOrder(it.key.second) }))
        return groups.flatMap { (key, areas) ->
            val (region, side) = key
            val all = BodyAreas.inRegion(region, side)
            val first = markOf(areas.first().id)!!
            if (all.size > 1 && areas.size == all.size && areas.all { markOf(it.id) == first }) {
                listOf(MarkRow(region.displayName + suffix(side), first, all.map { it.id }))
            } else {
                areas.map { MarkRow(it.label, markOf(it.id)!!, listOf(it.id)) }
            }
        }
    }

    private fun sideOrder(side: Side) = when (side) {
        Side.LEFT -> 0
        Side.RIGHT -> 1
        Side.CENTER -> 2
    }

    private fun suffix(side: Side) = when (side) {
        Side.LEFT -> " (left)"
        Side.RIGHT -> " (right)"
        Side.CENTER -> ""
    }
}
