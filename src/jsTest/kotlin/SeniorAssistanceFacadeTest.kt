import kotlin.test.Test
import kotlin.test.assertEquals

class SeniorAssistanceFacadeTest {
    @Test
    fun exportsSeniorAssistanceTaxCreditAsPlainObject() {
        assertEquals(2000.0, SENIOR_ASSISTANCE.MAXIMUM_AMOUNT as Double)
        assertEquals(47655.0, SENIOR_ASSISTANCE.REDUCTION_THRESHOLD.WITH_SPOUSE as Double)
        assertEquals(29300.0, SENIOR_ASSISTANCE.REDUCTION_THRESHOLD.WITHOUT_SPOUSE as Double)
        assertEquals(0.0558, SENIOR_ASSISTANCE.REDUCTION_RATE as Double)
        assertEquals(70, SENIOR_ASSISTANCE.ELIGIBILITY_AGE as Int)
    }
}
