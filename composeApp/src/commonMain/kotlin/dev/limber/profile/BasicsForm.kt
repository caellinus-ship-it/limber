package dev.limber.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.BodyInput
import dev.limber.core.profile.Parsed
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units

enum class BasicsField { HEIGHT, WEIGHT, AGE }

/**
 * The "About you" fields as typed. Text stays as the person typed it; [result]
 * parses it through core. Switching units converts whatever is filled in.
 */
class BasicsForm(basics: BodyBasics, units: Units, private val thisYear: Int) {

    var units: Units by mutableStateOf(units)
        private set
    var heightCm: String by mutableStateOf("")
    var heightFeet: String by mutableStateOf("")
    var heightInches: String by mutableStateOf("")
    var weight: String by mutableStateOf("")
    var age: String by mutableStateOf(basics.ageIn(thisYear)?.toString().orEmpty())
    var sex: Sex? by mutableStateOf(basics.sex)

    init {
        fill(basics.heightCm, basics.weightKg)
    }

    fun switchUnits(to: Units) {
        if (to == units) return
        val height = (parsedHeight() as? Parsed.Ok)?.value
        val kg = (parsedWeight() as? Parsed.Ok)?.value
        val heightBlank = parsedHeight() == Parsed.Blank
        val weightBlank = parsedWeight() == Parsed.Blank
        units = to
        if (height != null || heightBlank) fillHeight(height)
        if (kg != null || weightBlank) fillWeight(kg)
    }

    val errors: Set<BasicsField>
        get() = buildSet {
            if (parsedHeight() == Parsed.Invalid) add(BasicsField.HEIGHT)
            if (parsedWeight() == Parsed.Invalid) add(BasicsField.WEIGHT)
            if (parsedAge() == Parsed.Invalid) add(BasicsField.AGE)
        }

    /** The typed values as body basics; null while any field is impossible. */
    fun result(): BodyBasics? {
        if (errors.isNotEmpty()) return null
        return BodyBasics(
            heightCm = (parsedHeight() as? Parsed.Ok)?.value,
            weightKg = (parsedWeight() as? Parsed.Ok)?.value,
            birthYear = (parsedAge() as? Parsed.Ok)?.value,
            sex = sex,
        )
    }

    private fun parsedHeight() = when (units) {
        Units.METRIC -> BodyInput.heightCm(heightCm)
        Units.IMPERIAL -> BodyInput.heightFeetInches(heightFeet, heightInches)
    }

    private fun parsedWeight() = BodyInput.weight(weight, units)

    private fun parsedAge() = BodyInput.birthYear(age, thisYear)

    private fun fill(cm: Int?, kg: Double?) {
        fillHeight(cm)
        fillWeight(kg)
    }

    private fun fillHeight(cm: Int?) {
        heightCm = cm?.toString().orEmpty()
        val feetInches = cm?.let(BodyInput::feetInches)
        heightFeet = feetInches?.first?.toString().orEmpty()
        heightInches = feetInches?.second?.toString().orEmpty()
    }

    private fun fillWeight(kg: Double?) {
        weight = when {
            kg == null -> ""
            units == Units.METRIC -> BodyInput.displayKg(kg)
            else -> BodyInput.pounds(kg).toString()
        }
    }
}
