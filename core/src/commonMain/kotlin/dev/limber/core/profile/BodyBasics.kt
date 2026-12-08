package dev.limber.core.profile

import kotlin.math.roundToInt

/** Height, weight, age and sex, all optional. Stored metric; age as a birth year so it stays right. */
data class BodyBasics(
    val heightCm: Int? = null,
    val weightKg: Double? = null,
    val birthYear: Int? = null,
    val sex: Sex? = null,
) {
    fun ageIn(year: Int): Int? = birthYear?.let { year - it }
}

/** A typed-in field: left empty, a usable value, or something impossible. */
sealed interface Parsed<out T> {
    data object Blank : Parsed<Nothing>
    data class Ok<T>(val value: T) : Parsed<T>
    data object Invalid : Parsed<Nothing>
}

/** Turns what people type into stored values, and stored values back into what they see. */
object BodyInput {
    val HEIGHT_CM = 90..250
    val WEIGHT_KG = 25.0..300.0
    val AGE = 8..100

    private const val CM_PER_INCH = 2.54
    private const val LB_PER_KG = 2.2046226218

    fun heightCm(text: String): Parsed<Int> = parseInt(text) { it in HEIGHT_CM }

    /** Feet and inches → cm. Blank inches mean 0; inches must be 0–11. */
    fun heightFeetInches(feet: String, inches: String): Parsed<Int> {
        if (feet.isBlank() && inches.isBlank()) return Parsed.Blank
        val ft = feet.trim().toIntOrNull() ?: return Parsed.Invalid
        val inch = if (inches.isBlank()) 0 else inches.trim().toIntOrNull() ?: return Parsed.Invalid
        if (inch !in 0..11) return Parsed.Invalid
        val cm = ((ft * 12 + inch) * CM_PER_INCH).roundToInt()
        return if (cm in HEIGHT_CM) Parsed.Ok(cm) else Parsed.Invalid
    }

    /** Weight in the person's units → kg. Accepts a decimal comma. */
    fun weight(text: String, units: Units): Parsed<Double> {
        if (text.isBlank()) return Parsed.Blank
        val number = text.trim().replace(',', '.').toDoubleOrNull() ?: return Parsed.Invalid
        val kg = if (units == Units.IMPERIAL) number / LB_PER_KG else number
        return if (kg in WEIGHT_KG) Parsed.Ok(kg) else Parsed.Invalid
    }

    /** Age in whole years → birth year. */
    fun birthYear(ageText: String, thisYear: Int): Parsed<Int> = when (val age = parseInt(ageText) { it in AGE }) {
        is Parsed.Ok -> Parsed.Ok(thisYear - age.value)
        Parsed.Blank -> Parsed.Blank
        Parsed.Invalid -> Parsed.Invalid
    }

    fun feetInches(cm: Int): Pair<Int, Int> {
        val totalInches = (cm / CM_PER_INCH).roundToInt()
        return totalInches / 12 to totalInches % 12
    }

    fun pounds(kg: Double): Int = (kg * LB_PER_KG).roundToInt()

    /** One decimal at most, none when it's whole: "70", "70.5". */
    fun displayKg(kg: Double): String {
        val tenths = (kg * 10).roundToInt()
        return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
    }

    private fun parseInt(text: String, valid: (Int) -> Boolean): Parsed<Int> {
        if (text.isBlank()) return Parsed.Blank
        val value = text.trim().toIntOrNull() ?: return Parsed.Invalid
        return if (valid(value)) Parsed.Ok(value) else Parsed.Invalid
    }
}
