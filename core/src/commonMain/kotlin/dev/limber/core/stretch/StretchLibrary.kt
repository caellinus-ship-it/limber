package dev.limber.core.stretch

import dev.limber.core.body.Region
import dev.limber.core.figure.Bone
import dev.limber.core.figure.Joint
import dev.limber.core.figure.Pose
import dev.limber.core.figure.View

/**
 * The stretches Limber can put in a routine. Poses are absolute bone directions
 * (see [Pose]); author against the contact sheet (`ContactSheet` test, writes
 * core/build/figures/contact-sheet.png) and check every figure reads correctly.
 */
object StretchLibrary {

    private val side = Pose.standing(View.SIDE)
    private val front = Pose.standing(View.FRONT)

    val all: List<Stretch> = listOf(
        stretch("standing_hamstring", "Standing hamstring stretch") {
            cue("Heel on a low step, leg straight. Hinge forward from your hips with a long back until you feel the back of your thigh.")
            targets(Region.HAMSTRINGS)
            hold(30)
            bothSides()
            needs(Equipment.STEP)
            prop(PropKind.STEP, Joint.ANKLE_L)
            key(side.with(Bone.THIGH_L to 35f, Bone.SHIN_L to 35f, Bone.FOOT_L to -60f), moveMs = 900)
            key(
                side.with(
                    Bone.THIGH_L to 35f, Bone.SHIN_L to 35f, Bone.FOOT_L to -60f,
                    Bone.TORSO to -35f, Bone.NECK to -25f,
                    Bone.UPPER_ARM_L to 55f, Bone.FOREARM_L to 40f, Bone.UPPER_ARM_R to 60f, Bone.FOREARM_R to 45f,
                ),
                holdMs = 2000,
                moveMs = 1400,
            )
        },
        stretch("doorway_chest", "Doorway chest stretch") {
            cue("Forearms on the door frame at shoulder height. Step one foot through until your chest opens.")
            targetAreas("chest_l", "chest_r", "front_of_shoulder_l", "front_of_shoulder_r")
            hold(30)
            needs(Equipment.DOORWAY)
            prop(PropKind.DOOR_FRAME, Joint.ELBOW_L)
            key(side.with(Bone.UPPER_ARM_L to 180f, Bone.FOREARM_L to -90f, Bone.UPPER_ARM_R to 180f, Bone.FOREARM_R to -90f))
            key(
                side.with(
                    Bone.UPPER_ARM_L to 175f, Bone.FOREARM_L to -95f, Bone.UPPER_ARM_R to 175f, Bone.FOREARM_R to -95f,
                    Bone.TORSO to -84f, Bone.NECK to -86f,
                    Bone.THIGH_L to 72f, Bone.SHIN_L to 96f, Bone.THIGH_R to 104f, Bone.SHIN_R to 104f,
                ),
                holdMs = 2000,
                moveMs = 1200,
            )
        },
        stretch("kneeling_hip_flexor", "Kneeling hip flexor stretch") {
            cue("One knee down, other foot forward. Tuck your hips under and shift forward gently until the front of the back hip stretches.")
            targetAreas("hip_flexor_l", "hip_flexor_r")
            targets(Region.QUADS)
            hold(30)
            bothSides()
            key(
                side.with(Bone.THIGH_L to 0f, Bone.SHIN_L to 90f, Bone.THIGH_R to 90f, Bone.SHIN_R to 180f, Bone.FOOT_R to 180f),
                moveMs = 1000,
            )
            key(
                side.with(
                    Bone.THIGH_L to 0f, Bone.SHIN_L to 90f, Bone.THIGH_R to 107f, Bone.SHIN_R to 180f, Bone.FOOT_R to 180f,
                    Bone.UPPER_ARM_L to 70f, Bone.FOREARM_L to 15f, Bone.UPPER_ARM_R to 75f, Bone.FOREARM_R to 20f,
                ),
                holdMs = 2000,
                moveMs = 1200,
            )
        },
    )

    private val byId = all.associateBy { it.id }

    fun byId(id: String): Stretch? = byId[id]
}
