package com.northfield.compprism.domain.engine

import com.northfield.compprism.domain.model.JobOffer
import com.northfield.compprism.domain.model.OfferProjection
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.NumberFormat
import java.util.Locale

object ExportFormatter {

    private const val MAX_IMPORT_BYTES = 512_000
    private const val MAX_IMPORT_OFFERS = 50

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmed = raw.replace("\r", " ").replace("\n", " ")
        val escapedFormula = if (trimmed.isNotEmpty() && trimmed[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$trimmed"
        } else {
            trimmed
        }
        return if (escapedFormula.contains(',') || escapedFormula.contains('"')) {
            "\"${escapedFormula.replace("\"", "\"\"")}\""
        } else {
            escapedFormula
        }
    }

    fun toCsv(projections: List<OfferProjection>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Company,Role,City,COLA_Index,Year,Base_Salary,Bonus,RSU_Vested,SignOn_Relo,Match_401k," +
                "Gross_Total,Tax_Drag,Net_TakeHome,COLA_Purchasing_Power",
        )
        for (proj in projections) {
            val o = proj.offer
            for (y in proj.yearlyBreakdowns) {
                val row = listOf(
                    sanitizeCsvCell(o.companyName),
                    sanitizeCsvCell(o.roleTitle),
                    sanitizeCsvCell(o.cityName),
                    o.colaIndex.toInt().toString(),
                    "Y${y.yearNumber}",
                    y.baseSalary.toLong().toString(),
                    y.bonusAmount.toLong().toString(),
                    y.rsuVestedAmount.toLong().toString(),
                    y.signOnAndRelocation.toLong().toString(),
                    y.match401k.toLong().toString(),
                    y.grossTotalComp.toLong().toString(),
                    y.estimatedTaxDrag.toLong().toString(),
                    y.netTakeHome.toLong().toString(),
                    y.colaNormalizedPurchasingPower.toLong().toString(),
                ).joinToString(",")
                sb.appendLine(row)
            }
        }
        return sb.toString()
    }

    fun toMarkdown(projections: List<OfferProjection>): String {
        val fmt = NumberFormat.getCurrencyInstance(Locale.US).apply {
            maximumFractionDigits = 0
        }
        val sb = StringBuilder()
        sb.appendLine("# CompPrism 4-Year Total Compensation Matrix")
        sb.appendLine()
        sb.appendLine("| Offer | City (COLA) | 4Y Gross | 4Y Tax Drag | 4Y Net Take-Home | 4Y COLA Real Value |")
        sb.appendLine("|---|---|---:|---:|---:|---:|")
        for (proj in projections) {
            val o = proj.offer
            sb.appendLine(
                "| ${o.companyName} (${o.roleTitle}) | ${o.cityName} (${o.colaIndex.toInt()}) | " +
                    "${fmt.format(proj.fourYearGrossTotal)} | ${fmt.format(proj.effectiveTaxPaidFourYear)} | " +
                    "${fmt.format(proj.fourYearNetTotal)} | ${fmt.format(proj.fourYearColaNormalizedTotal)} |",
            )
        }
        sb.appendLine()
        for (proj in projections) {
            sb.appendLine("## ${proj.offer.companyName} — Year-by-Year Breakdown")
            sb.appendLine("| Year | Base | Bonus | RSU | Sign-On/Relo | Net | COLA Real |")
            sb.appendLine("|---|---:|---:|---:|---:|---:|---:|")
            for (y in proj.yearlyBreakdowns) {
                sb.appendLine(
                    "| Year ${y.yearNumber} | ${fmt.format(y.baseSalary)} | ${fmt.format(y.bonusAmount)} | " +
                        "${fmt.format(y.rsuVestedAmount)} | ${fmt.format(y.signOnAndRelocation)} | " +
                        "${fmt.format(y.netTakeHome)} | ${fmt.format(y.colaNormalizedPurchasingPower)} |",
                )
            }
            sb.appendLine()
        }
        return sb.toString()
    }

    fun toJsonBackup(offers: List<JobOffer>): String = json.encodeToString(offers)

    fun parseJsonBackup(raw: String): Result<List<JobOffer>> {
        if (raw.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import file exceeds 512 KB limit"))
        }
        return runCatching {
            val parsed = json.decodeFromString<List<JobOffer>>(raw)
            require(parsed.size <= MAX_IMPORT_OFFERS) {
                "Import exceeds maximum $MAX_IMPORT_OFFERS offers"
            }
            parsed
        }
    }
}
