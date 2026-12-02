package com.kgameguy.statusscreen.data.repository

import com.kgameguy.statusscreen.data.local.dao.ReportDao
import com.kgameguy.statusscreen.model.report.ReportData
import com.kgameguy.statusscreen.model.report.ResolvedRange

interface ReportRepository {
    suspend fun load(range: ResolvedRange): ReportData
}

class RoomReportRepository(private val dao: ReportDao) : ReportRepository {

    override suspend fun load(range: ResolvedRange): ReportData {
        return dao.loadReportData(range.start.toString(), range.end.toString())
    }
}
