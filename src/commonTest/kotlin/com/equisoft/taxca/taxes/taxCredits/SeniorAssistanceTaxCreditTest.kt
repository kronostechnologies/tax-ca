package com.equisoft.taxca.taxes.taxCredits

import kotlin.test.Test
import kotlin.test.assertEquals

class SeniorAssistanceTaxCreditTest {
    @Test
    fun exposes2026Parameters() {
        assertEquals(2000.0, SeniorAssistanceTaxCredit.maximumAmount)
        assertEquals(46200.0, SeniorAssistanceTaxCredit.reductionThreshold.withSpouse)
        assertEquals(28405.0, SeniorAssistanceTaxCredit.reductionThreshold.withoutSpouse)
        assertEquals(0.0547, SeniorAssistanceTaxCredit.reductionRate)
        assertEquals(70, SeniorAssistanceTaxCredit.eligibilityAge)
    }
}
