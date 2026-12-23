// Direct Kotlin exports for exportable npm scalars. Data objects and structured
// values remain platform adapters where Kotlin types cannot preserve the legacy JS
// plain-object, mutation, spying, or Date contracts.

@file:OptIn(ExperimentalJsExport::class)

import com.equisoft.taxca.investments.MaxConversionAge
import com.equisoft.taxca.misc.Jurisdiction
import com.equisoft.taxca.utils.clamp as commonClamp
import com.equisoft.taxca.utils.roundToPrecision as commonRoundToPrecision

@JsExport
fun clamp(num: Double, min: Double, max: Double): Double = commonClamp(num, min, max)

@JsExport
fun roundToPrecision(value: Double, precision: Int = 0): Double =
    commonRoundToPrecision(value, precision)

@JsExport
val MAX_CONVERSION_AGE: Int = MaxConversionAge

@JsExport
val FEDERAL_CODE: String = Jurisdiction.CA.code
