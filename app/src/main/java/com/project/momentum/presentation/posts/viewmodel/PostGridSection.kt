package com.project.momentum.presentation.posts.viewmodel

import com.project.momentum.domain.posts.model.PostData
import java.time.LocalDate
import java.time.ZoneId

internal data class PostGridSection(
    val posts: List<PostData>,
    val date: LocalDate? = null,
    val startIndex: Int = 0
)

internal fun List<PostData>.groupByDate(
    zone: ZoneId = ZoneId.systemDefault()
): List<PostGridSection> {
    val groups = groupBy { it.createdAtInstantOrNull()?.atZone(zone)?.toLocalDate() }
    var startIndex = 0

    return groups.map { (date, posts) ->
        val section = PostGridSection(
            posts = posts,
            date = date,
            startIndex = startIndex
        )
        startIndex += posts.size
        section
    }
}
