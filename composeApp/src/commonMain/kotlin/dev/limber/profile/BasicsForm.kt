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
 * The "About you" fields as typed. [result] parses them through core. A field
 * the person hasn't touched keeps its exact stored value: showing 171 cm as
 * 5 ft 7 in, or switching units back and forth, must not round it to 170.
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

    /** The exact values behind the text as last filled in, and that text, to tell an untouched field. */
    private var heightValue: Int? = null
    private var heightShown = emptyList<String>()
    private var weightValue: Double? = null
    private var weightShown = ""

    init {
        fillHeight(basics.heightCm)
        fillWeight(basics.weightKg)
    }

    fun switchUnits(to: Units) {
        if (to == units) return
        val height = height()
        val kg = weight()
        units = to
        if (height !is Parsed.Invalid) fillHeight((height as? Parsed.Ok)?.value)
        if (kg !is Parsed.Invalid) fillWeight((kg as? Parsed.Ok)?.value)
    }

    val errors: Set<BasicsField>
        get() = buildSet {
            if (height() == Parsed.Invalid) add(BasicsField.HEIGHT)
            if (weight() == Parsed.Invalid) add(BasicsField.WEIGHT)
            if (age() == Parsed.Invalid) add(BasicsField.AGE)
        }

    /** The typed values as body basics; null while any field is impossible. */
    fun result(): BodyBasics? {
        if (errors.isNotEmpty()) return null
        return BodyBasics(
            heightCm = (height() as? Parsed.Ok)?.value,
            weightKg = (weight() as? Parsed.Ok)?.value,
            birthYear = (age() as? Parsed.Ok)?.value,
            sex = sex,
        )
    }

    private fun heightText() = listOf(heightCm, heightFeet, heightInches)

    private fun height(): Parsed<Int> = when {
        heightText() == heightShown -> heightValue?.let { Parsed.Ok(it) } ?: Parsed.Blank
        units == Units.METRIC -> BodyInput.heightCm(heightCm)
        else -> BodyInput.heightFeetInches(heightFeet, heightInches)
    }

    private fun weight(): Parsed<Double> = if (weight == weightShown) {
        weightValue?.let { Parsed.Ok(it) } ?: Parsed.Blank
    } else {
        BodyInput.weight(weight, units)
    }

    private fun age() = BodyInput.birthYear(age, thisYear)

    private fun fillHeight(cm: Int?) {
        val feetInches = cm?.let(BodyInput::feetInches)
        // Only the fields of the current units are shown; the others stay empty so typing starts clean.
        heightCm = if (units == Units.METRIC) cm?.toString().orEmpty() else ""
        heightFeet = if (units == Units.IMPERIAL) feetInches?.first?.toString().orEmpty() else ""
        heightInches = if (units == Units.IMPERIAL) feetInches?.second?.toString().orEmpty() else ""
        heightValue = cm
        heightShown = heightText()
    }

    private fun fillWeight(kg: Double?) {
        weight = when {
            kg == null -> ""
            units == Units.METRIC -> BodyInput.displayKg(kg)
            else -> BodyInput.pounds(kg).toString()
        }
        weightValue = kg
        weightShown = weight
    }
}
