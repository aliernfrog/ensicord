package com.aliernfrog.ensicord.util.staticutil

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.di.appModules
import com.aliernfrog.ensicord.ui.activity.MainActivity
import org.koin.core.context.loadKoinModules
import org.koin.core.context.unloadKoinModules
import java.time.Clock
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class GeneralUtil {
    companion object {
        fun formatTimestamp(
            timeMillis: Long,
            context: Context,
            clock: Clock = Clock.systemDefaultZone(),
        ): String {
            val is24h = DateFormat.is24HourFormat(context)
            val zoneId = clock.zone
            val today = Instant.now(clock).atZone(zoneId).toLocalDate()
            val dateTime = Instant.ofEpochMilli(timeMillis).atZone(zoneId)
            val date = dateTime.toLocalDate()
            val time = dateTime.format(
                DateTimeFormatter.ofPattern(
                    if (is24h) "HH:mm" else "hh:mm a"
                )
            )

            return when (date) {
                today -> time
                today.minusDays(1) -> "${context.getString(R.string.yesterday)} $time"
                else -> {
                    val formattedDate = date.format(
                        DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                    )
                    "$formattedDate $time"
                }
            }
        }

        fun restartApp(context: Context, withModules: Boolean = true) {
            val intent = Intent(context, MainActivity::class.java)
            (context as Activity).finish()
            if (withModules) {
                unloadKoinModules(appModules)
                loadKoinModules(appModules)
            }
            context.startActivity(intent)
        }
    }
}