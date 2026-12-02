package org.avmedia.gshockapi.model

import androidx.annotation.Keep
import kotlin.math.roundToInt

private const val CM_PER_INCH = 2.54
private const val KG_PER_POUND = 0.45359237

/**
 * Metric is the source of truth, matching the watch: height in whole cm, weight in whole kg.
 * Imperial getters are exact. Only the withX functions round, because the watch stores whole units.
 *
 * [flags] is byte 1 of class 0x2D as read from the watch. Bit 0 is the Step Reminder
 * (ABL-100WE, confirmed 2026-12-02 by toggling it on the watch); other bits are kept as read.
 */
@Keep
data class ExerciseProfile(
    val stepGoal: Int = 10000,
    val height: Int = 0, // cm
    val weight: Int = 0, // kg
    val flags: Int = 0,
) {
    /** The watch sounds a tone when it decides the wearer has not walked for a while. */
    val stepReminder: Boolean
        get() = flags and STEP_REMINDER_BIT != 0

    fun withStepReminder(on: Boolean): ExerciseProfile =
        copy(flags = if (on) flags or STEP_REMINDER_BIT else flags and STEP_REMINDER_BIT.inv())

    val step_goal: Int
        get() = stepGoal

    val heightCm: Int
        get() = height

    val weightKg: Int
        get() = weight

    val heightInches: Double
        get() = height / CM_PER_INCH

    val weightPounds: Double
        get() = weight / KG_PER_POUND

    fun withHeightInches(inches: Double): ExerciseProfile = copy(height = (inches * CM_PER_INCH).roundToInt())

    fun withWeightPounds(pounds: Double): ExerciseProfile = copy(weight = (pounds * KG_PER_POUND).roundToInt())

    /** The pounds value the watch will actually hold after saving these pounds. */
    fun storedPoundsFor(pounds: Double): Double = (pounds * KG_PER_POUND).roundToInt() / KG_PER_POUND

    private companion object {
        const val STEP_REMINDER_BIT = 0x01
    }
}
