package com.equisoft.taxca.taxes

import com.equisoft.taxca.misc.Jurisdiction
import com.equisoft.taxca.utils.roundToPrecision
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals

// Ported from src/taxes/tests/income-tax.spec.ts ("getTaxAMount" suite).
class IncomeTaxTest {
    @Test
    fun federalBaseTaxShouldApply2027FirstBracketBoundary() {
        assertEquals(8406.16, getFederalBaseTaxAmount(60044.0, 0.0, 0.0), 1e-8)
        assertEquals(8611.16, getFederalBaseTaxAmount(61044.0, 0.0, 0.0), 1e-8)
    }

    @Test
    fun provincialBaseTaxShouldApplyPublishedBcAndPeRates() {
        assertEquals(560.0, getProvincialBaseTaxAmount(Jurisdiction.BC, 10000.0, 0.0, 0.0), 1e-8)
        val peBase = getProvincialBaseTaxAmount(Jurisdiction.PE, 200000.0, 0.0, 0.0)
        val peAboveTopBracket = getProvincialBaseTaxAmount(Jurisdiction.PE, 201000.0, 0.0, 0.0)
        assertEquals(200.0, peAboveTopBracket - peBase, 1e-8)
    }

    @Test
    fun effectiveRateAppliesEachCreditUsingQuebecAbatement() {
        val income = 100000.0
        val baseline = 0.253458468

        assertEquals(baseline, getEffectiveRate(Jurisdiction.QC, income), 1e-12)
        assertEquals(baseline, getEffectiveRate(Jurisdiction.QC, income, 0.0, 0.0, 0.0, 0.0), 1e-12)
        assertEquals(baseline - 2000.0 / income, getEffectiveRate(Jurisdiction.QC, income, provincialTaxCredits = 2000.0), 1e-12)
        assertEquals(baseline - 835.0 / income, getEffectiveRate(Jurisdiction.QC, income, federalTaxCredits = 1000.0), 1e-12)
        assertEquals(0.225108468, getEffectiveRate(Jurisdiction.QC, income, 0.0, 0.0, 2000.0, 1000.0), 1e-12)
        assertEquals(22510.8468, getTotalTaxAmount(Jurisdiction.QC, income, provincialTaxCredits = 2000.0, federalTaxCredits = 1000.0), 1e-8)
    }

    @Test
    fun effectiveRateAppliesOntarioCreditAfterSurtax() {
        val income = 207000.0
        val baselineFederal = getFederalTaxAmount(Jurisdiction.ON, income)
        val rate = getEffectiveRate(Jurisdiction.ON, income, provincialTaxCredits = 2000.0)

        assertEquals((24987.322896 - 2000.0 + baselineFederal) / income, rate, 1e-12)
    }

    @Test
    fun effectiveRateCapsEachJurisdictionSeparately() {
        val income = 100000.0
        assertEquals(
            11885.4568 / income,
            getEffectiveRate(Jurisdiction.QC, income, provincialTaxCredits = 20000.0),
            1e-12,
        )
        assertEquals(
            13460.39 / income,
            getEffectiveRate(Jurisdiction.QC, income, federalTaxCredits = 20000.0),
            1e-12,
        )
        assertEquals(0.0, getEffectiveRate(Jurisdiction.QC, income, 0.0, 0.0, 20000.0, 20000.0))
    }

    @Test
    fun effectiveRatePreservesInflationAndNonpositiveIncomeBehavior() {
        val province = Jurisdiction.QC
        val income = 100000.0
        val inflationRate = 0.02
        val years = 10.0
        val expected = (
            getProvincialTaxAmount(province, income, inflationRate, years, 2000.0) +
                getFederalTaxAmount(province, income, inflationRate, years, 1000.0)
            ) / income
        assertEquals(expected, getEffectiveRate(province, income, inflationRate, years, 2000.0, 1000.0), 1e-12)
        assertEquals(0.0, getEffectiveRate(province, 0.0, provincialTaxCredits = 2000.0, federalTaxCredits = 1000.0))
        assertEquals(0.0, getEffectiveRate(province, -1.0, provincialTaxCredits = 2000.0, federalTaxCredits = 1000.0))
    }

    @Test
    fun getProvincialTaxAmountShouldCalculateOperationsInTheRightOrderForOn() {
        val province = Jurisdiction.ON
        val grossIncome = 207000.0
        val inflationRate = 0.021
        val yearsToInflate = 0.0
        val taxCredit = 20700.0
        val baseTaxAmount = getProvincialBaseTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
        )
        val baseCredit = getProvincialBaseCredit(province, inflationRate, yearsToInflate)
        val tax = max(baseTaxAmount - baseCredit, 0.0)
        val surTax = getProvincialSurtaxAmount(province, tax, inflationRate, yearsToInflate)
        val expectedTax = max(tax + surTax - taxCredit, 0.0)

        val provincialTaxAmount = getProvincialTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
            taxCredit,
        )

        assertEquals(expectedTax, provincialTaxAmount)
    }

    @Test
    fun getProvincialTaxAmountShouldCalculateOperationsInTheRightOrderForQc() {
        val province = Jurisdiction.QC
        val grossIncome = 209000.0
        val inflationRate = 0.021
        val yearsToInflate = 0.0
        val taxCredit = 20900.0
        val baseTaxAmount = getProvincialBaseTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
        )
        val baseCredit = getProvincialBaseCredit(province, inflationRate, yearsToInflate)
        val tax = max(baseTaxAmount - baseCredit, 0.0)
        val surTax = getProvincialSurtaxAmount(province, tax, inflationRate, yearsToInflate)
        val expectedTax = max(tax + surTax - taxCredit, 0.0)

        val provincialTaxAmount = getProvincialTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
            taxCredit,
        )

        assertEquals(expectedTax, provincialTaxAmount)
    }

    @Test
    fun getFederalTaxAmountShouldCalculateOperationsInTheRightOrder() {
        val province = Jurisdiction.QC
        val grossIncome = 100000.0
        val inflationRate = 2.1
        val yearsToInflate = 0.0
        val taxCredit = 1000.0
        val federalBaseTaxAmount = getFederalBaseTaxAmount(grossIncome, inflationRate, yearsToInflate)
        val baseCredit = getFederalBaseCredit(grossIncome, inflationRate, yearsToInflate)
        val federalTax = max(federalBaseTaxAmount - baseCredit - taxCredit, 0.0)
        val abatement = getProvincialAbatement(province, federalTax)

        val federalTaxAmount = getFederalTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
            taxCredit,
        )

        assertEquals(federalTax - abatement, federalTaxAmount)
    }

    @Test
    fun getFederalBasePersonalAmountShouldReturnExpectedBpaForIncome() {
        val cases = listOf(
            Pair(60000.0, 16879.00),
            Pair(150000.0, 16879.00),
            Pair(186157.0, 16879.00),
            Pair(210000.0, 16376.78),
            Pair(221435.0, 16135.92),
            Pair(265203.0, 15214.00),
            Pair(300000.0, 15214.00),
        )
        for ((grossIncome, expectedBPA) in cases) {
            val bpa = getFederalBasicPersonalAmount(grossIncome, 0.0, 0.0)
            assertEquals(expectedBPA, roundToPrecision(bpa, 2), "should return BPA=$expectedBPA for income $grossIncome")
        }
    }

    @Test
    fun getFederalBaseCreditShouldReturnExpectedCreditForIncome() {
        val cases = listOf(
            Pair(60000.0, 2363.06),
            Pair(150000.0, 2363.06),
            Pair(186157.0, 2363.06),
            Pair(210000.0, 2292.75),
            Pair(221435.0, 2259.03),
            Pair(265203.0, 2129.96),
            Pair(300000.0, 2129.96),
        )
        for ((grossIncome, expectedCredit) in cases) {
            val credit = getFederalBaseCredit(grossIncome, 0.0, 0.0)
            assertEquals(
                expectedCredit,
                roundToPrecision(credit, 2),
                "should return credit=$expectedCredit for income $grossIncome",
            )
        }
    }
}
