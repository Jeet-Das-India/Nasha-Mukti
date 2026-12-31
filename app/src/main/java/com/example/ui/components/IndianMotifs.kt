package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

fun formatInr(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

fun formatInr(amount: Int): String = formatInr(amount.toLong())

fun dialNumber(context: Context, number: String) {
    val cleaned = number.replace("-", "").replace(" ", "")
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Dial $number on your phone app", Toast.LENGTH_LONG).show()
    }
}

fun openYouTubeSearch(context: Context, query: String) {
    val encoded = URLEncoder.encode(query, "UTF-8")
    val url = "https://www.youtube.com/results?search_query=$encoded"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Open YouTube and search: $query", Toast.LENGTH_LONG).show()
    }
}

fun shareSosMessage(context: Context, buddyName: String, userName: String) {
    val greeting = if (buddyName.isNotBlank()) "Namaste $buddyName" else "Namaste"
    val sender = if (userName.isNotBlank()) " — $userName" else ""
    val message = "$greeting, I'm feeling a strong tobacco craving right now and staying strong with Nasha Mukt. Could we talk for 2 minutes?$sender"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Send SOS Message"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
}

@Composable
fun LotusDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val lineGap = 24.dp.toPx()

        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(0f, cy),
            end = Offset((cx - lineGap).coerceAtLeast(0f), cy),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset((cx + lineGap).coerceAtMost(size.width), cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.5.dp.toPx()
        )

        // Small center lotus diamond motif
        val petalR = 8.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx, cy - petalR)
            quadraticTo(cx + petalR * 0.7f, cy, cx, cy + petalR)
            quadraticTo(cx - petalR * 0.7f, cy, cx, cy - petalR)
            close()
        }
        drawPath(diamond, color = color)

        val sideOffset = 12.dp.toPx()
        drawCircle(color = color.copy(alpha = 0.65f), radius = 3.dp.toPx(), center = Offset(cx - sideOffset, cy))
        drawCircle(color = color.copy(alpha = 0.65f), radius = 3.dp.toPx(), center = Offset(cx + sideOffset, cy))
    }
}

@Composable
fun MandalaWatermark(
    modifier: Modifier = Modifier,
    color: Color = Color(0x28FFD89B)
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.85f, size.height * 0.2f)
        val maxR = size.minDimension * 0.75f
        for (ring in 1..3) {
            drawCircle(
                color = color,
                radius = maxR * (ring / 3f),
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        val petals = 12
        for (i in 0 until petals) {
            val angle = (2 * Math.PI * i) / petals
            val px = center.x + (maxR * 0.62f * cos(angle)).toFloat()
            val py = center.y + (maxR * 0.62f * sin(angle)).toFloat()
            drawCircle(
                color = color,
                radius = maxR * 0.14f,
                center = Offset(px, py),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
fun MedicalDisclaimerBanner(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
