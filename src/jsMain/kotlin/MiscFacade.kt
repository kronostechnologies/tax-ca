// JS compatibility facade for src/misc (see api-baseline.md).

@file:OptIn(ExperimentalJsExport::class)
@file:Suppress("ClassName", "PropertyName", "NON_EXPORTABLE_TYPE")

import com.equisoft.taxca.misc.Jurisdiction
import com.equisoft.taxca.misc.MonthlyConsumerPriceIndex
import com.equisoft.taxca.misc.ConsumerPriceIndex as CommonConsumerPriceIndex
import com.equisoft.taxca.misc.LifeExpectancy as CommonLifeExpectancy

// code-types

@JsExport
val PROVINCIAL_CODES: dynamic = run {
    val obj = js("{}")
    for (province in Jurisdiction.provinces) {
        obj[province.jurisdictionName] = province.code
    }
    obj
}

// consumer-price-index

private fun monthlyConsumerPriceIndexToJs(months: MonthlyConsumerPriceIndex): dynamic {
    val obj = js("{}")
    obj.JAN = months.jan
    obj.FEB = months.feb
    obj.MAR = months.mar
    obj.APR = months.apr
    obj.MAY = months.may
    obj.JUN = months.jun
    obj.JUL = months.jul
    obj.AUG = months.aug
    obj.SEP = months.sep
    obj.OCT = months.oct
    obj.NOV = months.nov
    obj.DEC = months.dec
    return obj
}

@JsExport
val CONSUMER_PRICE_INDEX: dynamic = run {
    val obj = js("{}")
    for ((year, months) in CommonConsumerPriceIndex) {
        obj[year] = monthlyConsumerPriceIndexToJs(months)
    }
    obj
}

// life-expectancy

private fun ageMapToJsObject(map: Map<Int, Int>): dynamic {
    val obj = js("{}")
    for ((age, value) in map) {
        obj[age] = value
    }
    return obj
}

private fun buildLifeExpectancy(): dynamic {
    val obj = js("{}")
    obj.MALE = ageMapToJsObject(CommonLifeExpectancy.male)
    obj.FEMALE = ageMapToJsObject(CommonLifeExpectancy.female)
    return obj
}

@JsExport
val LIFE_EXPECTANCY: dynamic = buildLifeExpectancy()
