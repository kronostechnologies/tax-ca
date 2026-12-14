package com.equisoft.taxca.taxes.credits

import kotlin.test.Test
import kotlin.test.assertEquals

class SeniorAssistanceTaxCreditTest {
    @Test
    fun exposes2027Parameters() {
        assertEquals(2000.0, SeniorAssistance.maximumAmount)
        assertEquals(47655.0, SeniorAssistance.reductionThreshold.withSpouse)
        assertEquals(29300.0, SeniorAssistance.reductionThreshold.withoutSpouse)
        assertEquals(0.0558, SeniorAssistance.reductionRate)
        assertEquals(70, SeniorAssistance.eligibilityAge)
    }
}
