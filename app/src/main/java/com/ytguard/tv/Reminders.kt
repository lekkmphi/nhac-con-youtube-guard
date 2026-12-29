package com.ytguard.tv

import kotlin.random.Random

object Reminders {
    val officerNotes = listOf(
        "Hôm nay con đã xem đủ giờ rồi.\nCon thử nhìn ra xa và tìm ba thứ màu xanh để đôi mắt được nghỉ nhé!",
        "Đến giờ cất điều khiển rồi con ơi!\nCon đứng dậy, vươn hai tay thật cao rồi cúi xuống chạm đầu gối cùng chú nhé!",
        "Giờ xem hôm nay đã hết rồi.\nĐiều gì làm con cười nhất lúc xem? Con kể cho cả nhà cùng cười nhé!",
        "Mình tạm biệt màn hình thôi nào!\nCon lấy giấy và bút màu, vẽ lại nhân vật mà con thích nhất hôm nay nhé!",
        "Hôm nay mình xem đến đây thôi, con nhé!\nCon chọn một cuốn truyện, rồi rủ bố mẹ cùng đọc một trang nào!",
        "Đã đến lúc cho mắt nghỉ rồi con ơi!\nCon uống một ngụm nước rồi thử nhắm mắt, lắng nghe ba âm thanh quanh mình nhé!",
        "Hết giờ xem rồi, mình chơi trò đoán con vật nào!\nCon thử đi lạch bạch như chú vịt xem cả nhà có đoán ra không nhé!"
    )

    // Keep the remaining choices across launches and avoid a repeat between rounds.
    data class OfficerDraw(val note: String, val remaining: Set<String>)

    fun drawOfficerNote(remaining: Set<String>, previous: String?, random: Random = Random.Default): OfficerDraw {
        val pool = officerNotes.filter { it in remaining }.ifEmpty { officerNotes }
        val note = pool.filterNot { it == previous }.ifEmpty { pool }.random(random)
        return OfficerDraw(note, pool.toSet() - note)
    }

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

enum class ReminderPlace { DASHBOARD, POPUP }
