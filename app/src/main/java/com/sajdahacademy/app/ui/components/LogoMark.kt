package com.sajdahacademy.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sajdahacademy.app.R
import com.sajdahacademy.app.ui.theme.BrandBlue400
import com.sajdahacademy.app.ui.theme.BrandBlue500

/* The official logo, used everywhere a brand mark is needed: splash,
   login header, app-bar leading slot, profile header.

   Two forms:
   - [LogoMark]      — just the four-square mark (icon-sized contexts)
   - [LogoLockup]    — mark + "SIJDAH" / "ACADEMY" wordmark stacked
                       (login screen, splash, empty states)

   Both point at R.drawable.ic_logo_mark, which currently carries the
   GEOMETRY of the official mark with a placeholder centre square.
   When the real artwork lands, replace that drawable and these
   composables pick it up with no other changes. The wordmark is
   rendered as text (system font, bold) tinted with the brand blue —
   close enough to the logo's wordmark; swap for an image asset if a
   pixel-exact wordmark is required. */

@Composable
fun LogoMark(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 40.dp,
) {
    Image(
        painter = painterResource(R.drawable.ic_logo_mark),
        contentDescription = "Sijdah Academy",
        modifier = modifier.size(width = size * 1.5f, height = size),
    )
}

@Composable
fun LogoLockup(
    modifier: Modifier = Modifier,
    markHeight: androidx.compose.ui.unit.Dp = 56.dp,
    wordmarkSize: androidx.compose.ui.unit.TextUnit = 34.sp,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LogoMark(size = markHeight)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "SIJDAH",
                fontWeight = FontWeight.ExtraBold,
                fontSize = wordmarkSize,
                color = BrandBlue500,
                letterSpacing = 1.sp,
            )
            Text(
                text = "ACADEMY",
                fontWeight = FontWeight.SemiBold,
                fontSize = wordmarkSize * 0.42f,
                color = BrandBlue400,
                letterSpacing = 4.sp,
            )
        }
    }
}

/* Compact horizontal lockup for app bars: mark + "Sijdah Academy". */
@Composable
fun LogoBar(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        LogoMark(size = 24.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = "Sijdah Academy",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BrandBlue500,
        )
    }
}
