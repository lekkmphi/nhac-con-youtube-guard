package com.ytguard.tv

import kotlin.random.Random

object Reminders {
    const val RANDOM = -1
    // The first five positions are stored by older app versions.
    val messages = listOf(
        "Mình nghỉ mắt một chút nhé!",
        "Cùng đứng dậy vươn vai nào!",
        "Mình đi uống nước nhé!",
        "Cùng chơi với cả nhà nào!",
        "Mình nghỉ ngơi cho mắt khỏe nhé!",
        "Con thử nhìn ra xa một chút nhé!",
        "Con kể bố mẹ nghe điều vừa học nhé!",
        "Cùng đi tìm một cuốn sách hay nào!",
        "Con thử vẽ điều con thích nhất nhé!",
        "Mình chớp mắt vài lần cho đỡ mỏi nhé!"
    )
    val choices = messages.indices.toList() + RANDOM

    fun pick(selected: Int, previous: Int, random: Random = Random.Default): Int {
        if (selected != RANDOM) return selected.takeIf { it in messages.indices } ?: 0
        if (previous !in messages.indices) return random.nextInt(messages.size)
        val index = random.nextInt(messages.size - 1)
        return if (index >= previous) index + 1 else index
    }
}

enum class ReminderPlace { DASHBOARD, POPUP, LOCK }
