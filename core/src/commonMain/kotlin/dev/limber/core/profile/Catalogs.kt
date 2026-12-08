package dev.limber.core.profile

/**
 * One option a person can pick during setup. [id] is what the device stores and
 * never changes once shipped (renaming it would silently drop people's picks);
 * [label] is the plain-English text on screen.
 */
interface Choice {
    val id: String
    val label: String
}

enum class ActivityGroup(val label: String) {
    ENDURANCE("Endurance"),
    COMBAT_FIELD("Combat & field sports"),
    COURT_LIFTING_SKILL("Court, lifting & skill"),
    EVERYDAY("Everyday life"),
}

/** What a person does: sets the baseline emphasis of routines and picks the morning test poses (spec §6.1). */
enum class Activity(override val id: String, val group: ActivityGroup, override val label: String) : Choice {
    RUNNING_TRACK("running_track", ActivityGroup.ENDURANCE, "Running (track)"),
    RUNNING_XC("running_xc", ActivityGroup.ENDURANCE, "Running (cross-country)"),
    RUNNING_ROAD("running_road", ActivityGroup.ENDURANCE, "Running (road)"),
    RUNNING_TRAIL("running_trail", ActivityGroup.ENDURANCE, "Running (trail)"),
    CYCLING("cycling", ActivityGroup.ENDURANCE, "Cycling"),
    SWIMMING("swimming", ActivityGroup.ENDURANCE, "Swimming"),
    ROWING("rowing", ActivityGroup.ENDURANCE, "Rowing"),
    HIKING("hiking", ActivityGroup.ENDURANCE, "Hiking"),
    WRESTLING("wrestling", ActivityGroup.COMBAT_FIELD, "Wrestling"),
    BJJ("bjj", ActivityGroup.COMBAT_FIELD, "Brazilian jiu-jitsu"),
    BOXING_MMA("boxing_mma", ActivityGroup.COMBAT_FIELD, "Boxing or MMA"),
    JUDO("judo", ActivityGroup.COMBAT_FIELD, "Judo"),
    FOOTBALL("football", ActivityGroup.COMBAT_FIELD, "Football (American)"),
    SOCCER("soccer", ActivityGroup.COMBAT_FIELD, "Soccer"),
    RUGBY("rugby", ActivityGroup.COMBAT_FIELD, "Rugby"),
    LACROSSE("lacrosse", ActivityGroup.COMBAT_FIELD, "Lacrosse"),
    HOCKEY("hockey", ActivityGroup.COMBAT_FIELD, "Hockey"),
    BASKETBALL("basketball", ActivityGroup.COURT_LIFTING_SKILL, "Basketball"),
    VOLLEYBALL("volleyball", ActivityGroup.COURT_LIFTING_SKILL, "Volleyball"),
    TENNIS("tennis", ActivityGroup.COURT_LIFTING_SKILL, "Tennis"),
    LIFTING("lifting", ActivityGroup.COURT_LIFTING_SKILL, "Weightlifting"),
    CROSSFIT("crossfit", ActivityGroup.COURT_LIFTING_SKILL, "CrossFit"),
    CLIMBING("climbing", ActivityGroup.COURT_LIFTING_SKILL, "Climbing"),
    GYMNASTICS("gymnastics", ActivityGroup.COURT_LIFTING_SKILL, "Gymnastics"),
    DANCE("dance", ActivityGroup.COURT_LIFTING_SKILL, "Dance"),
    YOGA("yoga", ActivityGroup.COURT_LIFTING_SKILL, "Yoga"),
    SKATING("skating", ActivityGroup.COURT_LIFTING_SKILL, "Skating"),
    DESK("desk", ActivityGroup.EVERYDAY, "Desk or sitting a lot"),
    GAMING("gaming", ActivityGroup.EVERYDAY, "Gaming"),
    STANDING_JOB("standing_job", ActivityGroup.EVERYDAY, "Standing job"),
    MANUAL_LABOR("manual_labor", ActivityGroup.EVERYDAY, "Manual labor"),
    LONG_DRIVES("long_drives", ActivityGroup.EVERYDAY, "Long drives"),
    PHONE_USE("phone_use", ActivityGroup.EVERYDAY, "Lots of phone time (tech neck)"),
    MUSICIAN("musician", ActivityGroup.EVERYDAY, "Playing an instrument"),
}

enum class EquipmentGroup(val label: String) {
    ROLLERS_BALLS("Rollers & balls"),
    BANDS_STRAPS("Bands & straps"),
    FURNITURE_SURFACES("Furniture & surfaces"),
    BARS_BLOCKS("Bars & blocks"),
}

/** What a person owns or can use: decides which variation of a stretch a routine picks (spec §6.3). */
enum class Equipment(override val id: String, val group: EquipmentGroup, override val label: String) : Choice {
    FOAM_ROLLER("foam_roller", EquipmentGroup.ROLLERS_BALLS, "Foam roller"),
    MASSAGE_BALL("massage_ball", EquipmentGroup.ROLLERS_BALLS, "Lacrosse or massage ball"),
    PEANUT_BALL("peanut_ball", EquipmentGroup.ROLLERS_BALLS, "Peanut ball"),
    MASSAGE_GUN("massage_gun", EquipmentGroup.ROLLERS_BALLS, "Massage gun"),
    RESISTANCE_BANDS("resistance_bands", EquipmentGroup.BANDS_STRAPS, "Resistance bands"),
    STRAP("strap", EquipmentGroup.BANDS_STRAPS, "Stretch or yoga strap"),
    TOWEL("towel", EquipmentGroup.BANDS_STRAPS, "Towel"),
    YOGA_MAT("yoga_mat", EquipmentGroup.FURNITURE_SURFACES, "Yoga mat"),
    WALL("wall", EquipmentGroup.FURNITURE_SURFACES, "Wall"),
    DOORWAY("doorway", EquipmentGroup.FURNITURE_SURFACES, "Doorway"),
    CHAIR("chair", EquipmentGroup.FURNITURE_SURFACES, "Sturdy chair"),
    COUCH("couch", EquipmentGroup.FURNITURE_SURFACES, "Couch"),
    STEP("step", EquipmentGroup.FURNITURE_SURFACES, "Stairs or a step"),
    BED("bed", EquipmentGroup.FURNITURE_SURFACES, "Bed"),
    PULL_UP_BAR("pull_up_bar", EquipmentGroup.BARS_BLOCKS, "Pull-up bar"),
    YOGA_BLOCKS("yoga_blocks", EquipmentGroup.BARS_BLOCKS, "Yoga blocks"),
    SLANT_BOARD("slant_board", EquipmentGroup.BARS_BLOCKS, "Slant board"),
    WEDGE("wedge", EquipmentGroup.BARS_BLOCKS, "Wedge"),
}

enum class RollerLength(override val id: String, override val label: String) : Choice {
    SHORT("short", "Short (about 30 cm / 12 in)"),
    MEDIUM("medium", "Medium (about 45 cm / 18 in)"),
    LONG("long", "Long (about 90 cm / 36 in)"),
}

enum class RollerDiameter(override val id: String, override val label: String) : Choice {
    SLIM("slim", "Slim (about 10 cm / 4 in)"),
    STANDARD("standard", "Standard (about 15 cm / 6 in)"),
}

enum class RollerDensity(override val id: String, override val label: String) : Choice {
    SOFT("soft", "Soft"),
    MEDIUM("medium", "Medium"),
    FIRM("firm", "Firm"),
}

enum class BandStyle(override val id: String, override val label: String) : Choice {
    LOOP("loop", "Loops"),
    LONG("long", "Long bands or tubes"),
}

enum class BandLevel(override val id: String, override val label: String) : Choice {
    LIGHT("light", "Light"),
    MEDIUM("medium", "Medium"),
    HEAVY("heavy", "Heavy"),
}

enum class Goal(override val id: String, override val label: String) : Choice {
    TOUCH_TOES("touch_toes", "Touch my toes"),
    SPLITS("splits", "Do the splits"),
    INJURY_PREVENTION("injury_prevention", "Stay injury-free"),
    RECOVERY("recovery", "Recover faster after training"),
    POSTURE("posture", "Better posture"),
    SLEEP("sleep", "Sleep better"),
    LESS_STIFF("less_stiff", "Feel less stiff day to day"),
    SPORT("sport", "Move better in my sport"),
}

/** Picks the stretch figure (spec §6.1). Not asked is fine: the figure then uses its default. */
enum class Sex(override val id: String, override val label: String) : Choice {
    FEMALE("female", "Female"),
    MALE("male", "Male"),
}

/** How body numbers are shown and typed. Always stored metric. */
enum class Units { METRIC, IMPERIAL }

/** The option of catalog [T] stored as [id]; null for an id this version doesn't know. */
inline fun <reified T> choiceById(id: String): T? where T : Enum<T>, T : Choice = enumValues<T>().firstOrNull { it.id == id }

/** This set with [item] added, or removed if it was already there. */
fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item
