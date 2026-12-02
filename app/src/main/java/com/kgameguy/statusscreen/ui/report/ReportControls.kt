package com.kgameguy.statusscreen.ui.report

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.ui.common.SectionCard

@Composable
internal fun ReportControls(vm: ReportViewModel, state: ReportUiState) {
    val context = LocalContext.current
    val range = state.range
    val options = state.options
    val features = state.features
    val quickRanges = listOf(
        R.string.report_last_30_days to 30,
        R.string.report_last_90_days to 90,
        R.string.report_last_6_months to 182,
        R.string.report_last_year to 365,
    )

    SectionCard(stringResource(R.string.report_range_title)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { pickDate(context, range.start, state.today) { picked -> vm.setStart(picked) } },
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.report_from, range.start.format(reportFullDate))) }

            OutlinedButton(
                onClick = { pickDate(context, range.end, state.today) { picked -> vm.setEnd(picked) } },
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.report_to, range.end.format(reportFullDate))) }
        }

        Row(Modifier.horizontalScroll(rememberScrollState())) {
            for ((labelRes, days) in quickRanges) {
                TextButton(onClick = { vm.useLastDays(days) }) { Text(stringResource(labelRes)) }
            }
        }

        if (features.calories) {
            OptionRow(stringResource(R.string.report_include_calories), options.calories) { checked ->
                vm.updateOptions(options.copy(calories = checked))
            }
        }
        if (features.weight) {
            OptionRow(stringResource(R.string.report_include_weight), options.weight) { checked ->
                vm.updateOptions(options.copy(weight = checked))
            }
        }
        if (features.bloodPressure) {
            OptionRow(stringResource(R.string.report_include_bp), options.bloodPressure) { checked ->
                vm.updateOptions(options.copy(bloodPressure = checked))
            }
        }
        if (features.tags) {
            OptionRow(stringResource(R.string.report_include_tags), options.tags) { checked ->
                vm.updateOptions(options.copy(tags = checked))
            }
        }
        if (features.journal) {
            OptionRow(stringResource(R.string.report_include_journal), options.journal) { checked ->
                vm.updateOptions(options.copy(journal = checked))
            }
        }
    }
}
