package com.equisoft.taxca.pension

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals

class DefinedBenefitPensionPlanViewsTest {
    @Test
    fun bigDecimalViewPreservesDecimalLiteral() {
        assertEquals(BigDecimal("4043.33"), DefinedBenefit.maxContributionDecimal)
    }
}
