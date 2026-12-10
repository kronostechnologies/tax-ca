package com.equisoft.taxca.taxes.credits

import kotlin.test.Test
import kotlin.test.assertEquals

class SeniorAssistanceTaxCreditTest {
    @Test
    fun exposes2026Parameters() {
        assertEquals(2000.0, SeniorAssistance.maximumAmount)
        assertEquals(46200.0, SeniorAssistance.reductionThreshold.withSpouse)
        assertEquals(28405.0, SeniorAssistance.reductionThreshold.withoutSpouse)
        assertEquals(0.0547, SeniorAssistance.reductionRate)
        assertEquals(70, SeniorAssistance.eligibilityAge)
    }
}
