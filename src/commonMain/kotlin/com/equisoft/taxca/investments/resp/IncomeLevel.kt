/*
 Sources
 https://www.canada.ca/en/services/benefits/education/education-savings/estimating-amounts.html#_clb_income
 https://www.canada.ca/en/employment-social-development/services/student-financial-aid/education-savings/resp/resp-promoters/bulletin/notice-2025-1114.html
 https://www.canada.ca/en/employment-social-development/services/student-financial-aid/education-savings/resp/resp-promoters/bulletin/notice-2026-1138.html

 Revised data
 CESG: calendar year 2026; CLB: July 2026 to June 2027, families with 1 to 3 children

 Last updated
 2026-12-18
 */

package com.equisoft.taxca.investments.resp

enum class IncomeLevelType {
    LOW,
    MEDIUM,
    HIGH,
}

// The TS source merges an interface and a const named `IncomeLevel`; Kotlin forbids a
// top-level class and val sharing a name, so the class carries a `Resp` prefix.
data class RespIncomeLevel(
    val lowIncomeThreshold: Double,
    val mediumIncomeThreshold: Double,
) {
    fun getIncomeLevel(income: Double): IncomeLevelType {
        if (income <= lowIncomeThreshold) {
            return IncomeLevelType.LOW
        }

        if (income <= mediumIncomeThreshold) {
            return IncomeLevelType.MEDIUM
        }

        return IncomeLevelType.HIGH
    }
}

val IncomeLevel: RespIncomeLevel = RespIncomeLevel(
    lowIncomeThreshold = 58523.0,
    mediumIncomeThreshold = 117045.0,
)
