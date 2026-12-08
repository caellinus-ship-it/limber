package dev.limber.core.stretch

import dev.limber.core.body.Region
import dev.limber.core.figure.Bone
import dev.limber.core.figure.Bone.FOOT_L
import dev.limber.core.figure.Bone.FOOT_R
import dev.limber.core.figure.Bone.FOREARM_L
import dev.limber.core.figure.Bone.FOREARM_R
import dev.limber.core.figure.Bone.NECK
import dev.limber.core.figure.Bone.SHIN_L
import dev.limber.core.figure.Bone.SHIN_R
import dev.limber.core.figure.Bone.THIGH_L
import dev.limber.core.figure.Bone.THIGH_R
import dev.limber.core.figure.Bone.TORSO
import dev.limber.core.figure.Bone.UPPER_ARM_L
import dev.limber.core.figure.Bone.UPPER_ARM_R
import dev.limber.core.figure.Joint
import dev.limber.core.figure.Pose
import dev.limber.core.figure.View

/**
 * The stretches Limber can put in a routine. Poses are absolute bone directions
 * (0 = forward/right, 90 = down, -90 = up, 180 = back/left; see [Pose]). Author
 * against the contact sheet (`ContactSheet` test → core/build/figures/contact-sheet.png)
 * and check every figure reads correctly at thumbnail size.
 *
 * This is the first set (one or more stretches for every body region); the rest of
 * the spec's ~80 are a follow-up content pass in the same format.
 */
object StretchLibrary {

    private val side = Pose.standing(View.SIDE)
    private val front = Pose.standing(View.FRONT)

    /** Both sides of sided areas, e.g. both("calf") → calf_l, calf_r. */
    private fun both(vararg bases: String): Array<String> = bases.flatMap { listOf("${it}_l", "${it}_r") }.toTypedArray()

    private fun pose(base: Pose, vararg angles: Pair<Bone, Float>) = base.with(*angles)

    // Shared positions.
    private val lyingOnBack = pose(
        side,
        TORSO to 180f, NECK to 180f, THIGH_L to 0f, SHIN_L to 0f, FOOT_L to -90f, THIGH_R to 0f, SHIN_R to 0f, FOOT_R to -90f,
        UPPER_ARM_L to 2f, FOREARM_L to 2f, UPPER_ARM_R to 2f, FOREARM_R to 2f,
    )
    private val tabletop = pose(
        side,
        TORSO to -15f, NECK to -10f, THIGH_L to 90f, SHIN_L to 180f, FOOT_L to 180f, THIGH_R to 90f, SHIN_R to 180f, FOOT_R to 180f,
        UPPER_ARM_L to 90f, FOREARM_L to 90f, UPPER_ARM_R to 90f, FOREARM_R to 90f,
    )
    private val seated = pose(
        side,
        TORSO to -90f, NECK to -90f, THIGH_L to 0f, SHIN_L to 0f, FOOT_L to -80f, THIGH_R to 0f, SHIN_R to 0f, FOOT_R to -80f,
        UPPER_ARM_L to 60f, FOREARM_L to 15f, UPPER_ARM_R to 65f, FOREARM_R to 20f,
    )

    val all: List<Stretch> = listOf(
        // Hamstrings
        stretch("standing_hamstring", "Standing hamstring stretch") {
            cue("Heel on a low step, leg straight. Hinge forward from your hips with a long back until you feel the back of your thigh.")
            targets(Region.HAMSTRINGS)
            hold(30)
            bothSides()
            needsOneOf(Equipment.STEP, Equipment.CHAIR, Equipment.COUCH, Equipment.BED)
            prop(PropKind.STEP, Joint.ANKLE_L)
            key(pose(side, THIGH_L to 35f, SHIN_L to 35f, FOOT_L to -60f), moveMs = 900)
            key(
                pose(
                    side, THIGH_L to 35f, SHIN_L to 35f, FOOT_L to -60f, TORSO to -35f, NECK to -25f,
                    UPPER_ARM_L to 55f, FOREARM_L to 40f, UPPER_ARM_R to 60f, FOREARM_R to 45f,
                ),
                holdMs = 2000,
                moveMs = 1400,
            )
        },
        stretch("seated_forward_fold", "Seated forward fold") {
            cue("Sit with your legs straight out. Reach toward your feet with a long back and let your head follow.")
            targets(Region.HAMSTRINGS)
            targetAreas(*both("lower_back"))
            hold(40)
            key(seated, moveMs = 800)
            key(pose(seated, TORSO to -34f, NECK to -18f, UPPER_ARM_L to 12f, FOREARM_L to 8f, UPPER_ARM_R to 15f, FOREARM_R to 10f), holdMs = 2000, moveMs = 1600)
        },
        stretch("band_hamstring", "Band hamstring stretch") {
            cue("Lie on your back with a band, strap or towel around one foot. Keep that leg straight and draw it up until the back of the thigh stretches.")
            targets(Region.HAMSTRINGS)
            hold(40)
            bothSides()
            needsOneOf(Equipment.LONG_BAND, Equipment.STRAP, Equipment.TOWEL)
            prop(PropKind.BAND, Joint.HAND_L, Joint.TOE_L)
            key(pose(lyingOnBack, THIGH_L to -45f, SHIN_L to -45f, FOOT_L to 45f, UPPER_ARM_L to -30f, FOREARM_L to -20f), moveMs = 1000)
            key(pose(lyingOnBack, THIGH_L to -92f, SHIN_L to -92f, FOOT_L to -2f, UPPER_ARM_L to -55f, FOREARM_L to -75f, UPPER_ARM_R to -50f, FOREARM_R to -70f), holdMs = 2000, moveMs = 1500)
        },
        stretch("leg_swings", "Leg swings") {
            cue("Stand tall on one leg and swing the other forward and back, easy and controlled, a little higher each time.")
            targets(Region.HAMSTRINGS)
            targetAreas(*both("hip_flexor"))
            dynamic(30)
            bothSides()
            key(pose(side, THIGH_L to 25f, SHIN_L to 28f, UPPER_ARM_L to 120f, FOREARM_L to 110f, UPPER_ARM_R to 30f, FOREARM_R to 20f), holdMs = 150, moveMs = 700)
            key(pose(side, THIGH_L to 130f, SHIN_L to 128f, FOOT_L to 30f, UPPER_ARM_L to 60f, FOREARM_L to 50f, UPPER_ARM_R to 120f, FOREARM_R to 110f), holdMs = 150, moveMs = 700)
        },

        // Hip flexors and quads
        stretch("kneeling_hip_flexor", "Kneeling hip flexor stretch") {
            cue("One knee down, other foot forward. Tuck your hips under and shift forward gently until the front of the back hip stretches.")
            targetAreas(*both("hip_flexor"))
            targets(Region.QUADS)
            hold(30)
            bothSides()
            key(pose(side, THIGH_L to 0f, SHIN_L to 90f, THIGH_R to 90f, SHIN_R to 180f, FOOT_R to 180f), moveMs = 1000)
            key(
                pose(
                    side, THIGH_L to 0f, SHIN_L to 90f, THIGH_R to 107f, SHIN_R to 180f, FOOT_R to 180f,
                    UPPER_ARM_L to 70f, FOREARM_L to 15f, UPPER_ARM_R to 75f, FOREARM_R to 20f,
                ),
                holdMs = 2000,
                moveMs = 1200,
            )
        },
        stretch("couch_stretch", "Couch stretch") {
            cue("Back knee down near a couch or wall with that shin up against it. Front foot flat. Sit tall and squeeze your back glute.")
            targetAreas(*both("hip_flexor"))
            targets(Region.QUADS)
            hold(45)
            bothSides()
            needsOneOf(Equipment.COUCH, Equipment.WALL)
            prop(PropKind.WALL, Joint.TOE_R)
            key(pose(side, THIGH_L to 0f, SHIN_L to 90f, THIGH_R to 100f, SHIN_R to -100f, FOOT_R to 170f, TORSO to -70f, UPPER_ARM_L to 60f, FOREARM_L to 30f, UPPER_ARM_R to 65f, FOREARM_R to 35f), moveMs = 1200)
            key(pose(side, THIGH_L to 0f, SHIN_L to 90f, THIGH_R to 100f, SHIN_R to -100f, FOOT_R to 170f, TORSO to -88f, UPPER_ARM_L to 70f, FOREARM_L to 15f, UPPER_ARM_R to 75f, FOREARM_R to 20f), holdMs = 2000, moveMs = 1400)
        },
        stretch("standing_quad", "Standing quad stretch") {
            cue("Stand on one leg, bend the other and hold your ankle behind you. Knees together, hips pushed slightly forward.")
            targets(Region.QUADS)
            hold(30)
            bothSides()
            key(pose(side, THIGH_L to 95f, SHIN_L to 140f, UPPER_ARM_R to 30f, FOREARM_R to 20f), moveMs = 800)
            key(pose(side, THIGH_L to 100f, SHIN_L to -95f, FOOT_L to -170f, UPPER_ARM_L to 105f, FOREARM_L to 98f, UPPER_ARM_R to 25f, FOREARM_R to 15f), holdMs = 2000, moveMs = 1000)
        },

        // Calves, shins, feet
        stretch("wall_calf", "Wall calf stretch") {
            cue("Hands on the wall, one foot back with the leg straight and the heel down. Lean in until the calf of the back leg stretches.")
            targetAreas(*both("calf"))
            hold(30)
            bothSides()
            needs(Equipment.WALL)
            prop(PropKind.WALL, Joint.HAND_L)
            key(pose(side, TORSO to -75f, UPPER_ARM_L to -5f, FOREARM_L to -10f, UPPER_ARM_R to -5f, FOREARM_R to -10f, THIGH_L to 70f, SHIN_L to 95f, THIGH_R to 105f, SHIN_R to 105f), moveMs = 900)
            key(pose(side, TORSO to -68f, UPPER_ARM_L to -10f, FOREARM_L to -20f, UPPER_ARM_R to -10f, FOREARM_R to -20f, THIGH_L to 60f, SHIN_L to 100f, THIGH_R to 112f, SHIN_R to 112f), holdMs = 2000, moveMs = 1200)
        },
        stretch("bent_knee_calf", "Bent-knee calf stretch") {
            cue("Like the wall calf stretch, but bend the back knee while keeping that heel down. You'll feel it lower in the calf.")
            targetAreas(*both("lower_calf"))
            hold(30)
            bothSides()
            needs(Equipment.WALL)
            prop(PropKind.WALL, Joint.HAND_L)
            key(pose(side, TORSO to -72f, UPPER_ARM_L to -10f, FOREARM_L to -20f, UPPER_ARM_R to -10f, FOREARM_R to -20f, THIGH_L to 60f, SHIN_L to 100f, THIGH_R to 112f, SHIN_R to 112f), moveMs = 900)
            key(pose(side, TORSO to -75f, UPPER_ARM_L to -10f, FOREARM_L to -15f, UPPER_ARM_R to -10f, FOREARM_R to -15f, THIGH_L to 60f, SHIN_L to 100f, THIGH_R to 100f, SHIN_R to 120f), holdMs = 2000, moveMs = 1100)
        },
        stretch("kneeling_shin", "Kneeling shin stretch") {
            cue("Kneel with the tops of your feet flat on the floor and sit back toward your heels. Lean back a little to stretch the front of your shins.")
            targets(Region.SHINS)
            hold(30)
            needs(Equipment.MAT)
            key(pose(side, THIGH_L to 10f, SHIN_L to 175f, FOOT_L to 180f, THIGH_R to 10f, SHIN_R to 175f, FOOT_R to 180f, UPPER_ARM_L to 65f, FOREARM_L to 10f, UPPER_ARM_R to 70f, FOREARM_R to 15f), moveMs = 1000)
            key(pose(side, TORSO to -102f, NECK to -100f, THIGH_L to 10f, SHIN_L to 175f, FOOT_L to 180f, THIGH_R to 10f, SHIN_R to 175f, FOOT_R to 180f, UPPER_ARM_L to 115f, FOREARM_L to 110f, UPPER_ARM_R to 118f, FOREARM_R to 112f), holdMs = 2000, moveMs = 1200)
        },
        stretch("roller_calf", "Foam roller calf roll") {
            cue("Sit with one calf on the roller and your hands behind you. Lift your hips and roll slowly from ankle to knee.")
            targetAreas(*both("calf", "lower_calf"))
            dynamic(40)
            bothSides()
            needs(Equipment.FOAM_ROLLER)
            prop(PropKind.ROLLER, Joint.ANKLE_L)
            key(pose(side, TORSO to -125f, NECK to -100f, UPPER_ARM_L to 120f, FOREARM_L to 120f, UPPER_ARM_R to 122f, FOREARM_R to 122f, THIGH_L to -25f, SHIN_L to -5f, FOOT_L to -70f, THIGH_R to -45f, SHIN_R to 50f), holdMs = 200, moveMs = 1200)
            key(pose(side, TORSO to -120f, NECK to -95f, UPPER_ARM_L to 112f, FOREARM_L to 112f, UPPER_ARM_R to 114f, FOREARM_R to 114f, THIGH_L to -18f, SHIN_L to -12f, FOOT_L to -75f, THIGH_R to -40f, SHIN_R to 52f), holdMs = 200, moveMs = 1200)
        },
        stretch("foot_roll", "Foot roll") {
            cue("Stand and roll the bottom of one foot over a ball, heel to toes, pressing as much as feels good.")
            targetAreas(*both("foot_sole"))
            dynamic(40)
            bothSides()
            needs(Equipment.MASSAGE_BALL)
            prop(PropKind.BALL, Joint.ANKLE_L)
            key(pose(side, THIGH_L to 50f, SHIN_L to 105f, FOOT_L to -5f, UPPER_ARM_L to 120f, FOREARM_L to 60f, UPPER_ARM_R to 120f, FOREARM_R to 60f), holdMs = 200, moveMs = 900)
            key(pose(side, THIGH_L to 55f, SHIN_L to 100f, FOOT_L to 8f, UPPER_ARM_L to 120f, FOREARM_L to 60f, UPPER_ARM_R to 120f, FOREARM_R to 60f), holdMs = 200, moveMs = 900)
        },

        // Glutes, hips, inner and outer thigh
        stretch("figure_four", "Figure-four stretch") {
            cue("Lie on your back, cross one ankle over the other knee and pull the bottom leg toward your chest.")
            targets(Region.GLUTES_HIPS)
            hold(40)
            bothSides()
            key(pose(lyingOnBack, THIGH_R to -60f, SHIN_R to 40f, FOOT_R to -50f, THIGH_L to -55f, SHIN_L to 20f), moveMs = 1000)
            key(pose(lyingOnBack, THIGH_R to -110f, SHIN_R to -20f, FOOT_R to 70f, THIGH_L to -100f, SHIN_L to 0f, UPPER_ARM_L to -40f, FOREARM_L to -60f, UPPER_ARM_R to -45f, FOREARM_R to -65f), holdMs = 2000, moveMs = 1400)
        },
        stretch("pigeon", "Pigeon stretch") {
            cue("Front shin across in front of you, back leg long behind. Square your hips and fold forward slowly.")
            targets(Region.GLUTES_HIPS)
            hold(45)
            bothSides()
            needs(Equipment.MAT)
            key(pose(side, THIGH_L to 5f, SHIN_L to 172f, FOOT_L to 180f, THIGH_R to 172f, SHIN_R to 178f, FOOT_R to 180f, TORSO to -85f, UPPER_ARM_L to 75f, FOREARM_L to 90f, UPPER_ARM_R to 78f, FOREARM_R to 92f), moveMs = 1200)
            key(pose(side, THIGH_L to 5f, SHIN_L to 172f, FOOT_L to 180f, THIGH_R to 172f, SHIN_R to 178f, FOOT_R to 180f, TORSO to -45f, NECK to -35f, UPPER_ARM_L to 55f, FOREARM_L to 70f, UPPER_ARM_R to 58f, FOREARM_R to 72f), holdMs = 2000, moveMs = 1600)
        },
        stretch("butterfly", "Butterfly stretch") {
            cue("Sit tall with the soles of your feet together and let your knees drop out to the sides. Hold your feet and lean forward a little.")
            targets(Region.INNER_THIGH)
            hold(40)
            key(pose(front, THIGH_L to -10f, SHIN_L to 160f, FOOT_L to 180f, THIGH_R to -170f, SHIN_R to 20f, FOOT_R to 0f, UPPER_ARM_L to 92f, FOREARM_L to 95f, UPPER_ARM_R to 88f, FOREARM_R to 85f), moveMs = 1000)
            key(pose(front, THIGH_L to 5f, SHIN_L to 172f, FOOT_L to 180f, THIGH_R to 175f, SHIN_R to 8f, FOOT_R to 0f, UPPER_ARM_L to 94f, FOREARM_L to 97f, UPPER_ARM_R to 86f, FOREARM_R to 83f), holdMs = 2000, moveMs = 1200)
        },
        stretch("side_lunge", "Side lunge") {
            cue("Stand wide. Shift into one hip and bend that knee, keeping the other leg straight, then shift across. Chest up, heels down.")
            targets(Region.INNER_THIGH)
            dynamic(30)
            key(pose(front, THIGH_L to 60f, SHIN_L to 95f, THIGH_R to 112f, SHIN_R to 112f, UPPER_ARM_L to 100f, FOREARM_L to 170f, UPPER_ARM_R to 80f, FOREARM_R to 10f), holdMs = 400, moveMs = 1100)
            key(pose(front, THIGH_L to 68f, SHIN_L to 68f, THIGH_R to 120f, SHIN_R to 85f, UPPER_ARM_L to 100f, FOREARM_L to 170f, UPPER_ARM_R to 80f, FOREARM_R to 10f), holdMs = 400, moveMs = 1100)
        },
        stretch("crossed_leg_side_reach", "Crossed-leg side reach") {
            cue("Cross one leg behind the other and reach the same-side arm up and over, pushing that hip out to the side.")
            targetAreas(*both("outer_thigh_it_band", "side_of_hip"))
            hold(30)
            bothSides()
            key(pose(front, THIGH_L to 98f, SHIN_L to 100f, THIGH_R to 84f, SHIN_R to 82f), moveMs = 800)
            key(pose(front, TORSO to -106f, NECK to -112f, THIGH_L to 98f, SHIN_L to 100f, THIGH_R to 84f, SHIN_R to 82f, UPPER_ARM_L to -112f, FOREARM_L to -150f, UPPER_ARM_R to 100f, FOREARM_R to 100f), holdMs = 2000, moveMs = 1200)
        },

        // Back and core
        stretch("childs_pose", "Child's pose") {
            cue("Kneel, sit back toward your heels and walk your hands forward. Let your chest sink and breathe into your back.")
            targetAreas(*both("lower_back", "side_of_back_lats"))
            hold(45)
            needs(Equipment.MAT)
            key(tabletop, moveMs = 900)
            key(pose(side, TORSO to 0f, NECK to 5f, THIGH_L to 15f, SHIN_L to 175f, FOOT_L to 180f, THIGH_R to 15f, SHIN_R to 175f, FOOT_R to 180f, UPPER_ARM_L to -5f, FOREARM_L to 0f, UPPER_ARM_R to -3f, FOREARM_R to 2f), holdMs = 2000, moveMs = 1600)
        },
        stretch("cat_cow", "Cat-cow") {
            cue("On hands and knees, round your back up and tuck your chin, then let your belly drop and look forward. Move with your breath.")
            targetAreas(*both("lower_back"))
            targets(Region.UPPER_BACK)
            dynamic(30)
            needs(Equipment.MAT)
            key(pose(tabletop, TORSO to -22f, NECK to 55f), holdMs = 300, moveMs = 1400)
            key(pose(tabletop, TORSO to -8f, NECK to -45f), holdMs = 300, moveMs = 1400)
        },
        stretch("lying_twist", "Lying spinal twist") {
            cue("Lie on your back, pull one knee up and let it fall across your body. Keep both shoulders down and look the other way.")
            targetAreas(*both("lower_back", "side_abs"))
            hold(40)
            bothSides()
            key(pose(lyingOnBack, THIGH_L to -60f, SHIN_L to 30f), moveMs = 1000)
            key(pose(lyingOnBack, THIGH_L to -55f, SHIN_L to 65f, FOOT_L to 0f, UPPER_ARM_R to -25f, FOREARM_R to 25f, UPPER_ARM_L to 180f, FOREARM_L to 180f), holdMs = 2000, moveMs = 1400)
        },
        stretch("cobra", "Lying chest lift") {
            cue("Lie face down with your hands under your shoulders. Press up gently, hips down, and lift your chest to stretch your stomach.")
            targetAreas("abs")
            hold(30)
            needs(Equipment.MAT)
            key(pose(side, TORSO to 0f, NECK to 0f, THIGH_L to 180f, SHIN_L to 180f, FOOT_L to 180f, THIGH_R to 180f, SHIN_R to 180f, FOOT_R to 180f, UPPER_ARM_L to 150f, FOREARM_L to 60f, UPPER_ARM_R to 152f, FOREARM_R to 62f), moveMs = 900)
            key(pose(side, TORSO to -30f, NECK to -35f, THIGH_L to 180f, SHIN_L to 180f, FOOT_L to 180f, THIGH_R to 180f, SHIN_R to 180f, FOOT_R to 180f, UPPER_ARM_L to 105f, FOREARM_L to 75f, UPPER_ARM_R to 107f, FOREARM_R to 77f), holdMs = 2000, moveMs = 1400)
        },
        stretch("standing_side_bend", "Standing side bend") {
            cue("Stand tall, reach one arm overhead and lean the other way. Keep your hips still and your chest facing forward.")
            targetAreas(*both("side_abs", "side_of_back_lats"))
            hold(30)
            bothSides()
            key(pose(front, UPPER_ARM_L to -95f, FOREARM_L to -95f), moveMs = 900)
            key(pose(front, TORSO to -108f, NECK to -112f, UPPER_ARM_L to -125f, FOREARM_L to -155f, UPPER_ARM_R to 100f, FOREARM_R to 105f), holdMs = 2000, moveMs = 1200)
        },

        // Upper back, shoulders, chest, arms
        stretch("thread_needle", "Thread the needle") {
            cue("From hands and knees, slide one arm under your body along the floor and let that shoulder and the side of your head rest down.")
            targets(Region.UPPER_BACK)
            targetAreas(*both("back_of_shoulder"))
            hold(30)
            bothSides()
            needs(Equipment.MAT)
            key(tabletop, moveMs = 900)
            key(pose(tabletop, TORSO to 8f, NECK to 40f, UPPER_ARM_L to 165f, FOREARM_L to 178f, UPPER_ARM_R to 95f, FOREARM_R to 95f), holdMs = 2000, moveMs = 1500)
        },
        stretch("doorway_chest", "Doorway chest stretch") {
            cue("Forearms on the door frame at shoulder height. Step one foot through until your chest opens.")
            targetAreas(*both("chest", "front_of_shoulder"))
            hold(30)
            needs(Equipment.DOORWAY)
            prop(PropKind.DOOR_FRAME, Joint.ELBOW_L)
            key(pose(side, UPPER_ARM_L to 180f, FOREARM_L to -90f, UPPER_ARM_R to 180f, FOREARM_R to -90f))
            key(
                pose(
                    side, UPPER_ARM_L to 175f, FOREARM_L to -95f, UPPER_ARM_R to 175f, FOREARM_R to -95f, TORSO to -84f, NECK to -86f,
                    THIGH_L to 72f, SHIN_L to 96f, THIGH_R to 104f, SHIN_R to 104f,
                ),
                holdMs = 2000,
                moveMs = 1200,
            )
        },
        stretch("cross_body_shoulder", "Cross-body shoulder stretch") {
            cue("Bring one arm straight across your chest and hug it in with the other hand, shoulders down.")
            targetAreas(*both("back_of_shoulder", "shoulder_blade"))
            hold(30)
            bothSides()
            key(pose(front, UPPER_ARM_L to 150f, FOREARM_L to 160f), moveMs = 800)
            key(pose(front, UPPER_ARM_L to 180f, FOREARM_L to 180f, UPPER_ARM_R to 45f, FOREARM_R to -120f), holdMs = 2000, moveMs = 1000)
        },
        stretch("overhead_arm", "Overhead arm stretch") {
            cue("Reach one hand down between your shoulder blades and gently press that elbow back with your other hand.")
            targets(Region.BACK_OF_ARM)
            hold(30)
            bothSides()
            key(pose(front, UPPER_ARM_L to -95f, FOREARM_L to -95f), moveMs = 800)
            key(pose(front, UPPER_ARM_L to -100f, FOREARM_L to 95f, UPPER_ARM_R to -30f, FOREARM_R to -110f, NECK to -95f), holdMs = 2000, moveMs = 1100)
        },
        stretch("wall_biceps", "Wall biceps stretch") {
            cue("Stand side-on to a wall, put your palm flat on it behind you at shoulder height with the arm straight, and turn your chest away.")
            targets(Region.BICEPS)
            targetAreas(*both("front_of_shoulder"))
            hold(30)
            bothSides()
            needs(Equipment.WALL)
            prop(PropKind.WALL, Joint.HAND_L)
            key(pose(side, UPPER_ARM_L to 150f, FOREARM_L to 150f), moveMs = 800)
            key(pose(side, UPPER_ARM_L to 178f, FOREARM_L to 178f, TORSO to -86f, NECK to -84f), holdMs = 2000, moveMs = 1100)
        },
        stretch("arm_circles", "Arm circles") {
            cue("Arms out to the sides. Draw big slow circles, forward for half the time and backward for the rest.")
            targets(Region.SHOULDERS)
            dynamic(30)
            key(pose(front, UPPER_ARM_L to -30f, FOREARM_L to -30f, UPPER_ARM_R to -150f, FOREARM_R to -150f), holdMs = 0, moveMs = 600)
            key(pose(front, UPPER_ARM_L to 0f, FOREARM_L to 0f, UPPER_ARM_R to 180f, FOREARM_R to 180f), holdMs = 0, moveMs = 600)
            key(pose(front, UPPER_ARM_L to 30f, FOREARM_L to 30f, UPPER_ARM_R to 150f, FOREARM_R to 150f), holdMs = 0, moveMs = 600)
            key(pose(front, UPPER_ARM_L to 0f, FOREARM_L to 0f, UPPER_ARM_R to 180f, FOREARM_R to 180f), holdMs = 0, moveMs = 600)
        },
        stretch("wrist_forearm", "Wrist and forearm stretch") {
            cue("Arm straight out in front, palm up. Use your other hand to ease your fingers down and back.")
            targets(Region.FOREARM)
            hold(20)
            bothSides()
            key(pose(side, UPPER_ARM_L to 30f, FOREARM_L to 20f), moveMs = 700)
            key(pose(side, UPPER_ARM_L to 0f, FOREARM_L to 0f, UPPER_ARM_R to 35f, FOREARM_R to -20f), holdMs = 2000, moveMs = 900)
        },
        stretch("neck_side", "Neck side stretch") {
            cue("Sit or stand tall and tip one ear toward your shoulder. Rest your hand on your head, no pulling, and let the other shoulder drop.")
            targetAreas(*both("side_of_neck", "neck_into_shoulder"))
            hold(30)
            bothSides()
            key(front, moveMs = 600)
            key(pose(front, NECK to -128f, UPPER_ARM_R to -115f, FOREARM_R to -20f, UPPER_ARM_L to 88f, FOREARM_L to 88f), holdMs = 2000, moveMs = 1200)
        },
    )

    private val byId = all.associateBy { it.id }

    fun byId(id: String): Stretch? = byId[id]
}
