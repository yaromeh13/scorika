package ir.scorika.core.music

import ir.scorika.core.music.model.Rational
import org.junit.Assert.assertEquals
import org.junit.Test

class RationalTest {
    @Test fun exactArithmeticNormalizesFractions() {
        assertEquals(Rational.of(1, 2), Rational.of(2, 4))
        assertEquals(Rational.of(5, 6), Rational.of(1, 2) + Rational.of(1, 3))
        assertEquals(Rational.of(1, 4), Rational.of(3, 4) - Rational.of(1, 2))
    }
    @Test fun decimalAlterationsRemainExact() {
        assertEquals(Rational.of(1, 2), Rational.fromDecimal("0.5"))
        assertEquals(Rational.of(-3, 2), Rational.fromDecimal("-1.5"))
    }
}
