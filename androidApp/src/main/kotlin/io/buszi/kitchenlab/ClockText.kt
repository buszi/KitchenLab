package io.buszi.kitchenlab

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/** For notifications: "14:30", or "Sat 14:30" if that isn't today. */
internal fun clockText(instant: Instant): String {
    val time = instant.toJavaInstant().atZone(ZoneId.systemDefault())
    val pattern = if (time.toLocalDate() == LocalDate.now()) "HH:mm" else "EEE HH:mm"
    return DateTimeFormatter.ofPattern(pattern).format(time)
}
