package com.onmi.data.repository

import com.onmi.data.datasource.TimeTableDataSource
import com.onmi.domain.model.school.SchoolType
import com.onmi.domain.repository.TimeTableRepository
import javax.inject.Inject

class TimeTableRepositoryImpl @Inject constructor(
    private val service: TimeTableDataSource,
) : TimeTableRepository {

    override suspend fun getTimeTable(
        schoolCode: String,
        schoolType: SchoolType,
        educationCode: String,
        grade: Int,
        `class`: Int,
        department: String?,
        date: String,
    ): List<String>? {
        return service.getTimeTable(
            schoolCode = schoolCode,
            schoolType = schoolType,
            educationCode = educationCode,
            grade = grade,
            `class` = `class`,
            department = department,
            date = date
        )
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
        return service.getTimeTableByDate(
            schoolCode = schoolCode,
            schoolType = schoolType,
            educationCode = educationCode,
            grade = grade,
            `class` = `class`,
            department = department,
            fromDate = fromDate,
            toDate = toDate
        )
    }
}