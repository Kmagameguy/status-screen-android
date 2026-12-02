package com.kgameguy.statusscreen.ui.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kgameguy.statusscreen.R
import androidx.compose.ui.res.pluralStringResource
import com.kgameguy.statusscreen.model.report.Report
import com.kgameguy.statusscreen.model.report.ReportLimits
import com.kgameguy.statusscreen.ui.common.SectionCard
import java.time.LocalDate

@Composable
fun ReportScreen(vm: ReportViewModel, onBack: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val report = state.report

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
            }

            ReportControls(vm, state)

            if (report != null) {
                ReportBody(report, state.today)
            }
        }
    }
}

@Composable
private fun ReportBody(report: Report, generatedOn: LocalDate) {
    val range = report.range

    SectionCard(stringResource(R.string.report_title)) {
        Text(
            stringResource(
                R.string.report_range_line,
                range.start.format(reportFullDate),
                range.end.format(reportFullDate),
                pluralStringResource(R.plurals.count_days, range.dayCount, range.dayCount),
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        MutedText(
            stringResource(
                R.string.report_days_logged,
                report.daysLogged,
                range.dayCount,
                generatedOn.format(reportFullDate),
            )
        )

        if (range.truncated) {
            Text(
                stringResource(R.string.report_truncated, ReportLimits.MAX_RANGE_DAYS),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (report.isBlank) {
            Text(stringResource(R.string.report_blank))
        }
    }

    val calories = report.calories
    if (calories != null) {
        CaloriesReport(calories)
    }

    val weight = report.weight
    if (weight != null) {
        WeightReport(weight)
    }

    val bloodPressure = report.bloodPressure
    if (bloodPressure != null) {
        BloodPressureReport(bloodPressure)
    }

    val tags = report.tags
    if (tags != null) {
        TagsReport(tags)
    }

    val journal = report.journal
    if (journal != null) {
        JournalReport(journal)
    }

    SectionCard(stringResource(R.string.report_about_title)) {
        MutedText(stringResource(R.string.report_about_1))
        MutedText(stringResource(R.string.report_about_2))
    }
}
