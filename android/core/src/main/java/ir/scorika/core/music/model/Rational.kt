package ir.scorika.core.music.model

import java.math.BigDecimal
import java.math.BigInteger

/** Exact normalized rational used for musical time and fractional pitch alterations. */
data class Rational private constructor(
    val numerator: BigInteger,
    val denominator: BigInteger,
) : Comparable<Rational> {
    operator fun plus(other: Rational) = of(
        numerator * other.denominator + other.numerator * denominator,
        denominator * other.denominator
    )
    operator fun minus(other: Rational) = of(
        numerator * other.denominator - other.numerator * denominator,
        denominator * other.denominator
    )
    operator fun times(other: Rational) = of(numerator * other.numerator, denominator * other.denominator)
    operator fun div(other: Rational): Rational {
        require(other.numerator != BigInteger.ZERO)
        return of(numerator * other.denominator, denominator * other.numerator)
    }
    operator fun unaryMinus() = of(-numerator, denominator)
    override fun compareTo(other: Rational) =
        (numerator * other.denominator).compareTo(other.numerator * denominator)
    fun toDouble() = numerator.toDouble() / denominator.toDouble()
    override fun toString() = if (denominator == BigInteger.ONE) numerator.toString() else "$numerator/$denominator"

    companion object {
        val ZERO = of(0)
        val ONE = of(1)
        fun of(value: Long) = of(BigInteger.valueOf(value), BigInteger.ONE)
        fun of(numerator: Long, denominator: Long) =
            of(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator))
        fun of(numerator: BigInteger, denominator: BigInteger): Rational {
            require(denominator != BigInteger.ZERO)
            val sign = if (denominator.signum() < 0) BigInteger.valueOf(-1) else BigInteger.ONE
            val n = numerator * sign
            val d = denominator * sign
            val gcd = n.gcd(d)
            return Rational(n / gcd, d / gcd)
        }
        fun fromDecimal(value: String): Rational {
            val decimal = BigDecimal(value.trim()).stripTrailingZeros()
            val scale = decimal.scale()
            return if (scale >= 0) of(decimal.unscaledValue(), BigInteger.TEN.pow(scale))
            else of(decimal.unscaledValue() * BigInteger.TEN.pow(-scale), BigInteger.ONE)
        }
    }
}

data class MusicalPosition(val quarterNotes: Rational) : Comparable<MusicalPosition> {
    override fun compareTo(other: MusicalPosition) = quarterNotes.compareTo(other.quarterNotes)
    operator fun plus(duration: MusicalDuration) = MusicalPosition(quarterNotes + duration.quarterNotes)
    operator fun minus(other: MusicalPosition) = MusicalDuration(quarterNotes - other.quarterNotes)
    companion object { val ZERO = MusicalPosition(Rational.ZERO) }
}

data class MusicalDuration(val quarterNotes: Rational) {
    init { require(quarterNotes >= Rational.ZERO) }
    companion object { val ZERO = MusicalDuration(Rational.ZERO) }
}
