package com.kgameguy.statusscreen.ui.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.model.format.formatCount
import com.kgameguy.statusscreen.model.format.formatSignedTenths
import com.kgameguy.statusscreen.model.format.formatTenths
import androidx.compose.ui.res.pluralStringResource
import com.kgameguy.statusscreen.model.report.BloodPressureSection
import com.kgameguy.statusscreen.model.report.CalorieSection
import com.kgameguy.statusscreen.model.report.JournalLine
import com.kgameguy.statusscreen.model.report.TagSummary
import com.kgameguy.statusscreen.model.report.WeightSection
import com.kgameguy.statusscreen.ui.common.SectionCard
import com.kgameguy.statusscreen.ui.common.labelRes
import java.time.LocalDate

@Composable
internal fun CaloriesReport(section: CalorieSection) {
    SectionCard(stringResource(R.string.report_calories_title)) {
        val summary = section.summary

        if (summary == null) {
            MutedText(stringResource(R.string.report_calories_none))
        } else {
            StatGrid(
                listOf(
                    StatItem(
                        stringResource(R.string.report_avg_intake),
                        stringResource(R.string.calories_amount, formatCount(summary.avgDaily)),
                        stringResource(R.string.report_across, pluralStringResource(R.plurals.count_logged_days, summary.loggedDays, summary.loggedDays)),
                    ),
                    StatItem(
                        stringResource(R.string.report_daily_goal),
                        stringResource(R.string.calories_amount, formatCount(section.goal)),
                    ),
                    StatItem(
                        stringResource(R.string.report_days_over),
                        stringResource(R.string.report_x_of_y, summary.daysOver, summary.loggedDays),
                    ),
                    StatItem(
                        stringResource(R.string.report_days_under),
                        stringResource(R.string.report_x_of_y, summary.daysAtOrUnder, summary.loggedDays),
                    ),
                )
            )
            MutedText(
                stringResource(
                    R.string.report_highest_intake,
                    formatCount(summary.highestTotal),
                    shortDateText(summary.highestDate),
                )
            )
        }
    }
}

@Composable
internal fun WeightReport(section: WeightSection) {
    SectionCard(stringResource(R.string.report_weight_title)) {
        val first = section.first
        val last = section.last

        if (first == null || last == null) {
            MutedText(stringResource(R.string.report_weight_none))
        } else {
            val change = section.changeTenths
            val changeText = if (change == null) {
                "--"
            } else {
                stringResource(R.string.weight_value, formatSignedTenths(change))
            }
            val low = formatTenths(section.minTenths ?: first.tenths)
            val high = formatTenths(section.maxTenths ?: first.tenths)

            StatGrid(
                listOf(
                    StatItem(
                        stringResource(R.string.report_start_weight),
                        stringResource(R.string.weight_value, first.label),
                        shortDateText(first.date),
                    ),
                    StatItem(
                        stringResource(R.string.report_end_weight),
                        stringResource(R.string.weight_value, last.label),
                        shortDateText(last.date),
                    ),
                    StatItem(stringResource(R.string.report_change), changeText),
                    StatItem(
                        stringResource(R.string.report_range),
                        stringResource(R.string.report_weight_range, low, high),
                    ),
                )
            )

            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MutedText(stringResource(R.string.report_col_date))
                MutedText(stringResource(R.string.report_col_weight))
            }
            for (entry in section.entries) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        LocalDate.parse(entry.date).format(reportFullDate),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(entry.label, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
internal fun BloodPressureReport(section: BloodPressureSection) {
    SectionCard(stringResource(R.string.bp_title)) {
        val average = section.average
        val highest = section.mostSevere
        val lowest = section.leastSevere

        if (average == null || highest == null || lowest == null) {
            MutedText(stringResource(R.string.report_bp_none))
        } else {
            StatGrid(
                listOf(
                    StatItem(
                        stringResource(R.string.report_average),
                        stringResource(R.string.bp_value, average.label),
                    ),
                    StatItem(
                        stringResource(R.string.report_highest_category),
                        stringResource(highest.category.labelRes()),
                        stringResource(R.string.report_bp_detail, highest.label, shortDateText(highest.date)),
                    ),
                    StatItem(
                        stringResource(R.string.report_lowest_category),
                        stringResource(lowest.category.labelRes()),
                        stringResource(R.string.report_bp_detail, lowest.label, shortDateText(lowest.date)),
                    ),
                    StatItem(stringResource(R.string.report_readings), section.count.toString()),
                )
            )

            Text(stringResource(R.string.report_distribution), style = MaterialTheme.typography.titleSmall)
            for (share in section.distribution) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(share.category.labelRes()), style = MaterialTheme.typography.bodySmall)
                        Text(
                            stringResource(R.string.report_share, share.count, share.percentage),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    PercentBar(share.percentage)
                }
            }
        }
    }
}

@Composable
internal fun TagsReport(summaries: List<TagSummary>) {
    SectionCard(stringResource(R.string.report_tags_title)) {
        if (summaries.isEmpty()) {
            MutedText(stringResource(R.string.report_tags_none))
        }
        for (summary in summaries) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(R.string.report_tag_line, summary.name, pluralStringResource(R.plurals.count_days, summary.days, summary.days)),
                    style = MaterialTheme.typography.titleSmall,
                )
                MutedText(summary.dates.joinToString(", ") { date -> shortDateText(date) })
            }
        }
    }
}

@Composable
internal fun JournalReport(lines: List<JournalLine>) {
    SectionCard(stringResource(R.string.report_journal_title)) {
        if (lines.isEmpty()) {
            MutedText(stringResource(R.string.report_journal_none))
        }
        for (line in lines) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val tagText = if (line.tags.isEmpty()) "" else " (${line.tags.joinToString(", ")})"
                MutedText(LocalDate.parse(line.date).format(reportFullDate) + tagText)
                Text(line.note)
            }
        }
    }
}
