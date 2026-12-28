package com.northfield.compprism.domain.engine

import com.northfield.compprism.domain.model.JobOffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportFormatterTest {

    @Test
    fun `sanitizeCsvCell escapes formula injection prefixes`() {
        assertEquals("'=CMD()", ExportFormatter.sanitizeCsvCell("=CMD()"))
        assertEquals("'+123", ExportFormatter.sanitizeCsvCell("+123"))
        assertEquals("'-123", ExportFormatter.sanitizeCsvCell("-123"))
        assertEquals("'@SUM(A1)", ExportFormatter.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("\"'=A1,B1\"", ExportFormatter.sanitizeCsvCell("=A1,B1"))
    }

    @Test
    fun `csv and markdown export include all four years`() {
        val offer = JobOffer(id = "1", companyName = "Northfield", roleTitle = "Lead")
        val proj = CompensationEngine.project(offer)
        val csv = ExportFormatter.toCsv(listOf(proj))
        val md = ExportFormatter.toMarkdown(listOf(proj))

        assertTrue(csv.contains("Northfield,Lead"))
        assertTrue(csv.contains(",Y4,"))
        assertTrue(md.contains("# CompPrism 4-Year Total Compensation Matrix"))
        assertTrue(md.contains("Year 4"))
    }

    @Test
    fun `json backup enforces 512KB limit and round-trips valid offers`() {
        val oversized = "x".repeat(600_000)
        assertTrue(ExportFormatter.parseJsonBackup(oversized).isFailure)

        val offers = listOf(JobOffer(id = "id-1", companyName = "TestCo", roleTitle = "SWE"))
        val encoded = ExportFormatter.toJsonBackup(offers)
        val decoded = ExportFormatter.parseJsonBackup(encoded).getOrThrow()
        assertEquals(1, decoded.size)
        assertEquals("TestCo", decoded.first().companyName)
    }
}
