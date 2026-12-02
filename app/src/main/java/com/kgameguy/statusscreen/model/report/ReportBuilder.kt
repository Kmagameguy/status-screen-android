package com.kgameguy.statusscreen.model.report

import com.kgameguy.statusscreen.model.entity.BloodPressureReading
import com.kgameguy.statusscreen.model.entity.BpCategory
import com.kgameguy.statusscreen.model.entity.DayTag
import com.kgameguy.statusscreen.model.settings.Features
import com.kgameguy.statusscreen.model.entity.JournalEntry

object ReportBuilder {

    fun build(
        range: ResolvedRange,
        options: ReportOptions,
        features: Features,
        goal: Int,
        data: ReportData,
    ): Report {
        val showCalories = options.calories && features.calories
        val showWeight = options.weight && features.weight
        val showBloodPressure = options.bloodPressure && features.bloodPressure
        val showTags = options.tags && features.tags
        val showJournal = options.journal && features.journal

        val tagNames = data.tags.associate { tag -> tag.uuid to tag.name }

        val dayTags = data.dayTags.filter { dayTag -> dayTag.tagUuid in tagNames }

        return Report(
            range = range,
            daysLogged = countDaysLogged(features, data, dayTags),
            isBlank = features.allDisabled ||
                    !(showCalories || showWeight || showBloodPressure || showTags || showJournal),
            calories = if (showCalories) calorieSection(data.dayCalories, goal) else null,
            weight = if (showWeight) WeightSection(data.weights) else null,
            bloodPressure = if (showBloodPressure) bloodPressureSection(data.bloodPressures) else null,
            tags = if (showTags) tagSummaries(dayTags, tagNames) else null,
            journal = if (showJournal) journalLines(data.journals, dayTags, tagNames) else null,
        )
    }

    fun roundedAverage(sum: Int, count: Int): Int {
        return ((2L * sum + count) / (2L * count)).toInt()
    }

    private fun countDaysLogged(features: Features, data: ReportData, dayTags: List<DayTag>): Int {
        val dates = mutableSetOf<String>()

        if (features.calories) {
            for (day in data.dayCalories) {
                dates.add(day.date)
            }
        }
        if (features.weight) {
            for (entry in data.weights) {
                dates.add(entry.date)
            }
        }
        if (features.bloodPressure) {
            for (reading in data.bloodPressures) {
                dates.add(reading.date)
            }
        }
        if (features.journal) {
            for (entry in data.journals) {
                dates.add(entry.date)
            }
        }
        if (features.tags) {
            for (dayTag in dayTags) {
                dates.add(dayTag.date)
            }
        }
        return dates.size
    }

    private fun calorieSection(days: List<DayCalories>, goal: Int): CalorieSection {
        if (days.isEmpty()) {
            return CalorieSection(goal, null)
        }

        var highest = days.first()
        for (day in days) {
            if (day.total > highest.total) {
                highest = day
            }
        }

        val total = days.sumOf { day -> day.total }
        val over = days.count { day -> day.total > goal }

        return CalorieSection(
            goal,
            CalorieSummary(
                avgDaily = roundedAverage(total, days.size),
                loggedDays = days.size,
                daysOver = over,
                daysAtOrUnder = days.size - over,
                highestDate = highest.date,
                highestTotal = highest.total,
            ),
        )
    }

    private val severity = compareBy<BloodPressureReading>(
        { reading -> reading.category.ordinal },
        { reading -> reading.systolic },
        { reading -> reading.diastolic },
    )

    private fun bloodPressureSection(readings: List<BloodPressureReading>): BloodPressureSection {
        if (readings.isEmpty()) {
            return BloodPressureSection(0, null, null, null, emptyList())
        }

        val count = readings.size
        val average = BpAverage(
            systolic = roundedAverage(readings.sumOf { reading -> reading.systolic }, count),
            diastolic = roundedAverage(readings.sumOf { reading -> reading.diastolic }, count),
        )

        val counts = readings.groupingBy { reading -> reading.category }.eachCount()
        val distribution = BpCategory.entries.map { category ->
            val inCategory = counts[category] ?: 0
            CategoryShare(category, inCategory, roundedAverage(inCategory * 100, count))
        }

        return BloodPressureSection(
            count = count,
            average = average,
            mostSevere = readings.maxWithOrNull(severity),
            leastSevere = readings.minWithOrNull(severity),
            distribution = distribution,
        )
    }

    private fun tagSummaries(dayTags: List<DayTag>, tagNames: Map<String, String>): List<TagSummary> {
        val summaries = dayTags
            .groupBy { dayTag -> dayTag.tagUuid }
            .map { (tagUuid, rows) ->
                TagSummary(
                    name = tagNames.getValue(tagUuid),
                    dates = rows.map { row -> row.date }.distinct().sorted(),
                )
            }

        return summaries.sortedWith(
            compareBy<TagSummary>({ summary -> -summary.days }, { summary -> summary.name })
        )
    }

    private fun journalLines(
        journals: List<JournalEntry>,
        dayTags: List<DayTag>,
        tagNames: Map<String, String>,
    ): List<JournalLine> {
        val namesByDate = dayTags
            .groupBy { dayTag -> dayTag.date }
            .mapValues { entry ->
                entry.value.map { dayTag -> tagNames.getValue(dayTag.tagUuid) }.sorted()
            }

        return journals
            .filter { entry -> entry.note.isNotEmpty() }
            .sortedBy { entry -> entry.date }
            .map { entry -> JournalLine(entry.date, entry.note, namesByDate[entry.date] ?: emptyList()) }
    }
}
