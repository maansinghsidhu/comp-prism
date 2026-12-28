package com.northfield.compprism.domain.engine

import com.northfield.compprism.domain.model.VestingCurve
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class OfferTextParserTest {

    @Test
    fun `parses pasted recruiter email with k shorthand and back-loaded curve`() {
        val email = """
            Offer from CloudScale in Seattle
            Role: Staff Android Engineer
            Base salary: $210k
            Target bonus: 20%
            Sign-on: $35,000
            Relocation: $10k
            RSU Grant: $400k over 4 years (5/15/40/40, no cliff)
        """.trimIndent()

        val draft = OfferTextParser.parse(email)
        assertEquals("CloudScale", draft.companyName)
        assertEquals("Staff Android Engineer", draft.roleTitle)
        assertEquals("Seattle, WA", draft.cityName)
        assertEquals(210_000.0, draft.baseSalary, 0.01)
        assertEquals(20.0, draft.targetBonusPct, 0.01)
        assertEquals(35_000.0, draft.signOnTotal, 0.01)
        assertEquals(10_000.0, draft.relocationBonus, 0.01)
        assertEquals(400_000.0, draft.rsuTotalGrant, 0.01)
        assertEquals(VestingCurve.BACK_LOADED, draft.vestingCurve)
        assertFalse(draft.hasOneYearCliff)
    }
}
