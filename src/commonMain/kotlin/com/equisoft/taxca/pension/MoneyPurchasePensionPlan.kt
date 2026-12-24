/*
Sources
    https://www.canada.ca/en/revenue-agency/services/tax/registered-plans-administrators/pspa/mp-rrsp-dpsp-tfsa-limits-ympe.html

Revised
    2026-01-06
 */

package com.equisoft.taxca.pension

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
data class MoneyPurchasePensionPlan(
    val maxContribution: Double,
)

@JsExport
@JsName("MONEY_PURCHASE")
val MoneyPurchase: MoneyPurchasePensionPlan = MoneyPurchasePensionPlan(
    maxContribution = 35390.0,
)
