package com.kgameguy.statusscreen.model.report

import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.BpCategory
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.settings.Features
import com.kgameguy.statusscreen.model.entity.JournalEntry
import com.kgameguy.statusscreen.model.entity.Tag
import com.kgameguy.statusscreen.model.entity.WeightEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReportBuilderTest {
    private val allOn = Features(calories = true, weight = true, bloodPressure = true, journal = true, tags = true)
    private val span = ResolvedRange(LocalDate.of(2026, 5, 25), LocalDate.of(2026, 6, 5), truncated = false)

    private fun build(
        data: ReportData,
        options: ReportOptions = ReportOptions(),
        features: Features = allOn,
        goal: Int = 1500,
    ): Report {
        return ReportBuilder.build(span, options, features, goal, data)
    }

    private fun weight(date: String, tenths: Int): WeightEntry {
        return WeightEntry("w-$date", tenths, date, 0)
    }

    private fun reading(date: String, systolic: Int, diastolic: Int): BloodPressureReading {
        return BloodPressureReading("b-$date", systolic, diastolic, date, 0)
    }

    private val tags = listOf(Tag("t-h", "Headache", 0), Tag("t-a", "Allergies", 0))

    private val dayTags = listOf(
        DayTag("d1", "t-h", "2026-05-26", 0),
        DayTag("d2", "t-h", "2026-05-25", 0),
        DayTag("d3", "t-a", "2026-05-25", 0),
        DayTag("d4", "gone", "2026-05-25", 0),
    )

    @Test
    fun `calories are averaged over logged days and compared with the goal`() {
        val data = ReportData(
            dayCalories = listOf(
                DayCalories("2026-05-25", 1000),
                DayCalories("2026-05-26", 1600),
                DayCalories("2026-05-27", 1500),
            )
        )

        val summary = build(data, goal = 1500).calories?.summary

        assertNotNull(summary)
        assertEquals(1367, summary?.avgDaily)
        assertEquals(1, summary?.daysOver)
        assertEquals(2, summary?.daysAtOrUnder)
        assertEquals("2026-05-26", summary?.highestDate)
        assertEquals(1600, summary?.highestTotal)
    }

    @Test
    fun `averages round halves up`() {
        assertEquals(1001, ReportBuilder.roundedAverage(2001, 2))
        assertEquals(0, ReportBuilder.roundedAverage(1, 3))
        assertEquals(1, ReportBuilder.roundedAverage(2, 3))
    }

    @Test
    fun `no food entries gives a calorie section with no summary`() {
        val section = build(ReportData()).calories

        assertNotNull(section)
        assertNull(section?.summary)
    }

    @Test
    fun `weight change is last minus first, in exact tenths`() {
        val data = ReportData(weights = listOf(weight("2026-05-25", 2000), weight("2026-05-28", 1975)))

        val section = build(data).weight

        assertEquals(-25, section?.changeTenths)
        assertEquals(1975, section?.minTenths)
        assertEquals(2000, section?.maxTenths)
    }

    @Test
    fun `a single weigh-in has no change`() {
        val section = build(ReportData(weights = listOf(weight("2026-05-25", 2000)))).weight

        assertNull(section?.changeTenths)
    }

    @Test
    fun `blood pressure is averaged separately for each number`() {
        val data = ReportData(
            bloodPressures = listOf(
                reading("2026-05-25", 121, 80),
                reading("2026-05-26", 130, 92),
                reading("2026-05-27", 115, 75),
            )
        )

        val section = build(data).bloodPressure

        assertEquals("122/82", section?.average?.label)
        assertEquals(3, section?.count)
    }

    @Test
    fun `the most and least severe readings are found by category`() {
        val data = ReportData(
            bloodPressures = listOf(
                reading("2026-05-25", 121, 80),
                reading("2026-05-26", 130, 92),
                reading("2026-05-27", 115, 75),
            )
        )

        val section = build(data).bloodPressure

        assertEquals(BpCategory.STAGE_TWO, section?.mostSevere?.category)
        assertEquals(BpCategory.NORMAL, section?.leastSevere?.category)
    }

    @Test
    fun `systolic and then diastolic break ties within a category`() {
        val data = ReportData(
            bloodPressures = listOf(
                reading("2026-05-25", 130, 92),
                reading("2026-05-26", 136, 92),
                reading("2026-05-27", 115, 75),
                reading("2026-05-28", 110, 75),
            )
        )

        val section = build(data).bloodPressure

        assertEquals("136/92", section?.mostSevere?.label)
        assertEquals("110/75", section?.leastSevere?.label)
    }

    @Test
    fun `the category distribution has a row for every category with rounded percentages`() {
        val data = ReportData(
            bloodPressures = listOf(
                reading("2026-05-25", 115, 75),
                reading("2026-05-26", 121, 80),
                reading("2026-05-27", 130, 92),
            )
        )

        val distribution = build(data).bloodPressure?.distribution ?: emptyList()

        assertEquals(
            listOf(BpCategory.NORMAL, BpCategory.ELEVATED, BpCategory.STAGE_ONE, BpCategory.STAGE_TWO),
            distribution.map { share -> share.category },
        )
        assertEquals(listOf(33, 0, 33, 33), distribution.map { share -> share.percentage })
    }

    @Test
    fun `two of three readings is sixty-seven percent`() {
        val data = ReportData(
            bloodPressures = listOf(
                reading("2026-05-25", 115, 75),
                reading("2026-05-26", 110, 70),
                reading("2026-05-27", 130, 92),
            )
        )

        val normal = build(data).bloodPressure?.distribution?.first()

        assertEquals(67, normal?.percentage)
    }

    @Test
    fun `no readings gives no average and no distribution`() {
        val section = build(ReportData()).bloodPressure

        assertNull(section?.average)
        assertTrue(section?.distribution?.isEmpty() == true)
    }

    @Test
    fun `tags are ordered by days then name, with sorted dates, ignoring orphaned day tags`() {
        val summaries = build(ReportData(tags = tags, dayTags = dayTags)).tags ?: emptyList()

        assertEquals(listOf("Headache", "Allergies"), summaries.map { summary -> summary.name })
        assertEquals(listOf("2026-05-25", "2026-05-26"), summaries.first().dates)
        assertEquals(2, summaries.first().days)
    }

    @Test
    fun `journal notes are left out unless asked for`() {
        assertNull(build(ReportData()).journal)
    }

    @Test
    fun `journal lines skip blank notes and carry that day's tags in order`() {
        val data = ReportData(
            journals = listOf(
                JournalEntry("j1", "Had a great day.", "2026-05-25", 0),
                JournalEntry("j2", "", "2026-05-26", 0),
            ),
            tags = tags,
            dayTags = dayTags,
        )

        val lines = build(data, ReportOptions(journal = true)).journal ?: emptyList()

        assertEquals(1, lines.size)
        assertEquals("Had a great day.", lines.single().note)
        assertEquals(listOf("Allergies", "Headache"), lines.single().tags)
    }

    @Test
    fun `a feature turned off on the server is left out even if ticked`() {
        val report = build(ReportData(), features = allOn.copy(weight = false))

        assertNull(report.weight)
        assertNotNull(report.calories)
    }

    @Test
    fun `a report is blank when every feature is off or nothing is selected`() {
        val noFeatures = Features(false, false, false, false, false)
        val nothingSelected = ReportOptions(calories = false, weight = false, bloodPressure = false, tags = false)

        assertTrue(build(ReportData(), features = noFeatures).isBlank)
        assertTrue(build(ReportData(), options = nothingSelected).isBlank)
        assertFalse(build(ReportData()).isBlank)
    }

    private val oneOfEach = ReportData(
        dayCalories = listOf(DayCalories("2026-05-25", 100)),
        weights = listOf(weight("2026-05-26", 2000)),
        bloodPressures = listOf(reading("2026-05-27", 120, 80)),
        journals = listOf(JournalEntry("j1", "", "2026-05-25", 0)),
        tags = listOf(Tag("t-h", "Headache", 0)),
        dayTags = listOf(DayTag("d1", "t-h", "2026-05-28", 0)),
    )

    @Test
    fun `days logged counts distinct dates across features`() {
        assertEquals(4, build(oneOfEach).daysLogged)
    }

    @Test
    fun `days logged ignores features turned off on the server`() {
        assertEquals(3, build(oneOfEach, features = allOn.copy(weight = false)).daysLogged)
    }
}
