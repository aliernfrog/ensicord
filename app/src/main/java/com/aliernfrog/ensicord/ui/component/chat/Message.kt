package com.aliernfrog.ensicord.ui.component.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aliernfrog.ensicord.data.Message
import com.aliernfrog.ensicord.util.staticutil.GeneralUtil

@Composable
fun Message(
    message: Message,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val formattedTimestamp = remember(message.timestamp) {
        GeneralUtil.formatTimestamp(message.timestamp, context)
    }

    Row(
        modifier = modifier
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AsyncImage(
            model = message.author.avatarModel,
            contentDescription = null,
            modifier = Modifier
                .padding(end = 6.dp)
                .size(42.dp)
                .clip(CircleShape)
        )

        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = message.author.name,
                    style = MaterialTheme.typography.titleMediumEmphasized
                )

                Text(
                    text = formattedTimestamp,
                    style = MaterialTheme.typography.labelSmallEmphasized.copy(
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                )
            }

            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMediumEmphasized
            )
        }
    }
}