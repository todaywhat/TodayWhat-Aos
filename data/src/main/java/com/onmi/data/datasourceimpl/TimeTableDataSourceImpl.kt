package com.onmi.data.datasourceimpl

import com.onmi.data.dto.timetable.response.GetElementarySchoolTimTableResponse
import com.onmi.data.dto.timetable.response.GetHighSchoolTimeTableResponse
import com.onmi.data.dto.timetable.response.GetMiddleSchoolTimeTableResponse
import com.onmi.data.dto.timetable.response.GetSpecialSchoolTimeTableResponse
import com.onmi.data.dto.timetable.response.GetTimeTableResponse
import com.onmi.data.datasource.TimeTableDataSource
import com.onmi.data.utils.bodyOrThrow
import com.onmi.domain.model.school.SchoolType
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import javax.inject.Inject

class TimeTableDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient,
) : TimeTableDataSource {

    override suspend fun getTimeTable(
        schoolCode: String,
        schoolType: SchoolType,
        educationCode: String,
        grade: Int,
        `class`: Int,
        department: String?,
        date: String,
    ): List<String>? {
        val response = httpClient.get {
            url("/hub/${schoolType.key}Timetable")
            parameter("ATPT_OFCDC_SC_CODE", educationCode)
            parameter("SD_SCHUL_CODE", schoolCode)
            if (department != null) parameter("DDDEP_NM", department)
            parameter("GRADE", grade)
            parameter("CLASS_NM", `class`)
            parameter("ALL_TI_YMD", date)
        }

        return response.timeTableRows(schoolType)
            ?.distinctBy { it.period }
            ?.map { it.subject }
    }

    override suspend fun getTimeTableByDate(
        schoolCode: String,
        schoolType: SchoolType,
        educationCode: String,
        grade: Int,
        `class`: Int,
        department: String?,
        fromDate: String,
        toDate: String,
    ): Map<String, List<String>>? {
        val response = httpClient.get {
            url("/hub/${schoolType.key}Timetable")
            parameter("ATPT_OFCDC_SC_CODE", educationCode)
            parameter("SD_SCHUL_CODE", schoolCode)
            if (department != null) parameter("DDDEP_NM", department)
            parameter("GRADE", grade)
            parameter("CLASS_NM", `class`)
            parameter("TI_FROM_YMD", fromDate)
            parameter("TI_TO_YMD", toDate)
            parameter("pSize", WEEKLY_PAGE_SIZE)
        }

        return response.timeTableRows(schoolType)
            ?.groupBy { it.date }
            ?.mapValues { (_, rows) -> rows.toSubjectsByPeriod() }
    }

    private suspend fun HttpResponse.timeTableRows(schoolType: SchoolType): List<GetTimeTableResponse>? {
        return when (schoolType) {
            SchoolType.Elementary -> bodyOrThrow<GetElementarySchoolTimTableResponse>().timetable

            SchoolType.Middle -> bodyOrThrow<GetMiddleSchoolTimeTableResponse>().timetable

            SchoolType.High -> bodyOrThrow<GetHighSchoolTimeTableResponse>().timetable

            SchoolType.Special -> bodyOrThrow<GetSpecialSchoolTimeTableResponse>().timetable
        }?.getOrNull(1)?.row
    }

    /** index가 교시 - 1인 과목 목록으로 변환한다. 수업이 없는 교시는 빈 문자열로 채운다. */
    private fun List<GetTimeTableResponse>.toSubjectsByPeriod(): List<String> {
        val subjectByPeriod = mapNotNull { row -> row.period.toIntOrNull()?.let { it to row.subject } }
            .filter { (period, _) -> period >= 1 }
            .distinctBy { (period, _) -> period }
            .toMap()
        val lastPeriod = subjectByPeriod.keys.maxOrNull() ?: 0

        return List(lastPeriod) { index -> subjectByPeriod[index + 1].orEmpty() }
    }

    private companion object {
        const val WEEKLY_PAGE_SIZE = 100
    }
}