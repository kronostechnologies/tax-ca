import kotlin.test.Test
import kotlin.test.assertEquals

class IncomeTaxFacadeTest {
    @Test
    fun effectiveRateAcceptsOptionalCredits() {
        assertEquals(0.25647395375, getEffectiveRate("QC", 100000.0), 1e-12)
        assertEquals(0.22812395375, getEffectiveRate("QC", 100000.0, 0.0, 0.0, 2000.0, 1000.0), 1e-12)
        assertEquals(22812.395375, getTotalTaxAmount("QC", 100000.0, 0.0, 0.0, 2000.0, 1000.0), 1e-8)
        assertEquals(0.0, getEffectiveRate("QC", 100000.0, 0.0, 0.0, 20000.0, 20000.0))
        assertEquals(0.0, getEffectiveRate("QC", 0.0, 0.0, 0.0, 2000.0, 1000.0))
    }

    @Test
    fun effectiveRateWithCreditsReadsCurrentTaxBrackets() {
        val originalAbatement = TAX_BRACKETS.QC.ABATEMENT as Double
        try {
            TAX_BRACKETS.QC.ABATEMENT = 0.0
            assertEquals(
                (14392.725 - 1000.0 + 13629.47 - 2000.0) / 100000.0,
                getEffectiveRate("QC", 100000.0, 0.0, 0.0, 2000.0, 1000.0),
                1e-12,
            )
        } finally {
            TAX_BRACKETS.QC.ABATEMENT = originalAbatement
        }
    }
}
