package dev.limber.core.stretch

import dev.limber.core.body.BodyAreas
import dev.limber.core.body.Region
import dev.limber.core.figure.Joint
import dev.limber.core.figure.Pose
import dev.limber.core.figure.View

/** What someone may own (spec §6.1); a stretch lists what it needs. [label] is the plain-English name on screen. */
enum class Equipment(val label: String) {
    FOAM_ROLLER("foam roller"),
    MASSAGE_BALL("massage ball"),
    LOOP_BAND("loop band"),
    LONG_BAND("long band"),
    STRAP("strap"),
    TOWEL("towel"),
    MAT("mat"),
    WALL("wall"),
    DOORWAY("doorway"),
    CHAIR("chair"),
    COUCH("couch"),
    STEP("step"),
    BED("bed"),
    PULL_UP_BAR("pull-up bar"),
    BLOCKS("yoga blocks"),
}

/** HOLD: get into position and stay. DYNAMIC: a controlled movement repeated for the duration. */
enum class StretchKind { HOLD, DYNAMIC }

enum class Sides { BOTH, NONE }

/** Things drawn with the figure. A BAND runs from [Prop.at] to [Prop.to]; everything else sits at or under [Prop.at]. */
enum class PropKind { WALL, STEP, CHAIR, DOOR_FRAME, BAND, ROLLER, BALL, MAT }

data class Prop(val kind: PropKind, val at: Joint, val to: Joint? = null)

/** Move into [pose] over [moveMs], then stay [holdMs]. */
data class Keyframe(val pose: Pose, val holdMs: Int, val moveMs: Int)

/**
 * One stretch (spec §6.5). [targets] are BodyArea ids; [avoidIfPain] are the
 * areas whose PAIN mark keeps the stretch out of a routine (always includes the
 * targets: never load a painful muscle, spec §6.3). [seconds] is the time per side.
 */
data class Stretch(
    val id: String,
    val name: String,
    val cue: String,
    val targets: Set<String>,
    val avoidIfPain: Set<String>,
    val kind: StretchKind,
    val seconds: Int,
    val sides: Sides,
    /** Every group must be satisfied by owning any one item in it (a strap, a long band or a towel). */
    val equipment: List<Set<Equipment>>,
    val props: List<Prop>,
    val keyframes: List<Keyframe>,
) {
    val view: View get() = keyframes.first().pose.view

    /** The still picture: the last keyframe (the hold position, or the end of the movement). */
    val keyPose: Pose get() = keyframes.last().pose

    /** The plain-English regions this stretch works, in catalog order: "Hamstrings", "Lower back". */
    val regions: List<Region>
        get() = targets.mapNotNull { BodyAreas.byId(it)?.region }.distinct().sortedBy { it.ordinal }

    fun canDoWith(owned: Set<Equipment>): Boolean = equipment.all { group -> group.any { it in owned } }
}

class StretchBuilder internal constructor(private val id: String, private val name: String) {
    private var cue = ""
    private val targets = mutableSetOf<String>()
    private val avoid = mutableSetOf<String>()
    private var kind = StretchKind.HOLD
    private var seconds = 30
    private var sides = Sides.NONE
    private val equipment = mutableListOf<Set<Equipment>>()
    private val props = mutableListOf<Prop>()
    private val keyframes = mutableListOf<Keyframe>()

    fun cue(text: String) {
        cue = text
    }

    /** Every area of these regions, both sides. */
    fun targets(vararg regions: Region) {
        targets += BodyAreas.all.filter { it.region in regions }.map { it.id }
    }

    /** Specific areas by id (sided ids for both sides, e.g. "calf_l", "calf_r"). */
    fun targetAreas(vararg ids: String) {
        targets += ids
    }

    /** Areas besides the targets whose pain should rule the stretch out. */
    fun avoidIfPain(vararg ids: String) {
        avoid += ids
    }

    fun hold(seconds: Int) {
        kind = StretchKind.HOLD
        this.seconds = seconds
    }

    fun dynamic(seconds: Int) {
        kind = StretchKind.DYNAMIC
        this.seconds = seconds
    }

    fun bothSides() {
        sides = Sides.BOTH
    }

    /** Each item is required. */
    fun needs(vararg items: Equipment) {
        items.forEach { equipment += setOf(it) }
    }

    /** Any one of these will do. */
    fun needsOneOf(vararg items: Equipment) {
        equipment += items.toSet()
    }

    fun prop(kind: PropKind, at: Joint, to: Joint? = null) {
        props += Prop(kind, at, to)
    }

    fun key(pose: Pose, holdMs: Int = 0, moveMs: Int = 900) {
        keyframes += Keyframe(pose, holdMs, moveMs)
    }

    internal fun build() = Stretch(id, name, cue, targets.toSet(), (targets + avoid).toSet(), kind, seconds, sides, equipment.toList(), props.toList(), keyframes.toList())
}

fun stretch(id: String, name: String, block: StretchBuilder.() -> Unit): Stretch = StretchBuilder(id, name).apply(block).build()
