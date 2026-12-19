package com.phoenix2000.radio.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoenix2000.radio.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

val ScreenGlow: Brush
    get() = Brush.radialGradient(listOf(P2K.BgGlow, P2K.Bg))

fun neonText(color: Color, size: Int, weight: FontWeight = FontWeight.ExtraBold) = TextStyle(
    color = color,
    fontSize = size.sp,
    fontWeight = weight,
    shadow = Shadow(color = color.copy(alpha = 0.6f), blurRadius = 18f),
)

/** En-tête : logo + titre (ou « Phoenix2000 / RADIO » sur l'écran principal). */
@Composable
fun Header(title: String? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painterResource(R.drawable.phoenix_logo),
            contentDescription = "Logo Phoenix2000",
            modifier = Modifier.size(40.dp, 45.dp).clip(RoundedCornerShape(8.dp))
        )
        if (title == null) {
            Column {
                Text("Phoenix2000", style = neonText(P2K.Magenta, 20))
                Text("RADIO", color = P2K.Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
            }
        } else {
            Text(title, style = neonText(P2K.Magenta, 24))
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = P2K.Muted) {
    Text(text, modifier = modifier, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
}

@Composable
fun NeonButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(52.dp)
            .shadow(if (enabled) 14.dp else 0.dp, shape, ambientColor = P2K.Magenta, spotColor = P2K.Magenta),
        shape = shape,
        border = BorderStroke(2.dp, if (enabled) P2K.Green else P2K.Border),
        colors = ButtonDefaults.buttonColors(
            containerColor = P2K.Magenta,
            contentColor = P2K.Bg,
            disabledContainerColor = P2K.Surface,
            disabledContentColor = P2K.Muted,
        )
    ) {
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

@Composable
fun NeonOutlineButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun NeonField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        isError = isError,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = P2K.Magenta,
            unfocusedBorderColor = P2K.Border,
            focusedContainerColor = P2K.Bg,
            unfocusedContainerColor = P2K.Bg,
            cursorColor = P2K.Green,
            focusedLabelColor = P2K.Green,
            unfocusedLabelColor = P2K.Muted,
            focusedTextColor = P2K.Text,
            unfocusedTextColor = P2K.Text,
            focusedPlaceholderColor = P2K.Muted,
            unfocusedPlaceholderColor = P2K.Muted,
            errorBorderColor = P2K.Error,
            errorLabelColor = P2K.Error,
            errorContainerColor = P2K.Bg,
        )
    )
}

/** Bouton « pastille » (durées du minuteur). */
@Composable
fun Chip(label: String, selected: Boolean, modifier: Modifier = Modifier, accent: Color? = null, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) P2K.Magenta else if (accent != null) Color.Transparent else P2K.Surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) P2K.Green else accent ?: P2K.Border),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                color = if (selected) P2K.Bg else accent ?: P2K.Text,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 14.sp,
            )
        }
    }
}

/** Petit égaliseur animé, figé quand rien ne joue. */
@Composable
fun Equalizer(active: Boolean) {
    val transition = rememberInfiniteTransition(label = "eq")
    Row(
        Modifier.height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(7) { i ->
            val level by transition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(420 + i * 85, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "bar$i"
            )
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight(if (active) level else 0.15f)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (active) P2K.Green else P2K.Border)
            )
        }
    }
}

fun formatDuration(ms: Long): String {
    val s = ceil(ms / 1000.0).toLong().coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, sec)
    else String.format(Locale.ROOT, "%02d:%02d", m, sec)
}

fun clockIn(ms: Long): String =
    SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(System.currentTimeMillis() + ms))
