package com.onmi.domain.repository

import com.onmi.domain.model.school.SchoolType

interface TimeTableRepository {

    suspend fun getTimeTable(
        schoolCode: String,
        schoolType: SchoolType,
        educationCode: String,
        grade: Int,
        `class`: Int,
        department: String?,
        date: String,
    ): List<String>?

    /** 날짜(yyyyMMdd)별 과목 목록. 목록의 index는 교시 - 1이고 수업이 없는 교시는 빈 문자열이다. */
    suspend fun getTimeTableByDate(
        schoolCode: String,
        schoolType: SchoolType,
        educationCode: String,
        grade: Int,
        `class`: Int,
        department: String?,
        fromDate: String,
        toDate: String,
    ): Map<String, List<String>>?
}