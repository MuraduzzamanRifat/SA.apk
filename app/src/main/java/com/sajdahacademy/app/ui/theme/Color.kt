package com.sajdahacademy.app.ui.theme

import androidx.compose.ui.graphics.Color

/* OFFICIAL BRAND PALETTE — derived from the Sijdah Academy logo:
   a plus-shaped mark of four squares (blue top / green left / white-
   with-calligraphy center / red right) above the "SIJDAH ACADEMY"
   wordmark in cornflower blue.

   Primary = the cornflower blue of the wordmark + top square.
   The green and red are accent-only (used sparingly: status chips,
   category tags, the logo mark itself) — they are NOT general UI
   colors. Neutrals stay slate so text contrast is reliable.

   If/when the web app is rebranded to match, these are the source
   values to port into tokens.css. */

// --- Brand blue (primary) ---
val BrandBlue50  = Color(0xFFEEF3FB)
val BrandBlue100 = Color(0xFFD7E2F5)
val BrandBlue200 = Color(0xFFB3C7EB)
val BrandBlue300 = Color(0xFF8FACE0)
val BrandBlue400 = Color(0xFF6E90D2)
val BrandBlue500 = Color(0xFF4E72C0)   // logo wordmark + top square — the brand colour
val BrandBlue600 = Color(0xFF3F5FA8)
val BrandBlue700 = Color(0xFF334E8C)
val BrandBlue800 = Color(0xFF293F72)
val BrandBlue900 = Color(0xFF1F2F56)
val BrandBlue950 = Color(0xFF131D38)   // deepest — dark-mode canvas

// --- Logo accent triad (sparingly used) ---
val BrandGreen = Color(0xFF36A85A)     // left square
val BrandRed   = Color(0xFFE7493B)     // right square
val BrandInk   = Color(0xFF121212)     // calligraphy stroke / center mark on white

// --- Slate neutrals (text, surfaces, borders) ---
val Slate50  = Color(0xFFF8FAFC)
val Slate100 = Color(0xFFF1F5F9)
val Slate200 = Color(0xFFE2E8F0)
val Slate400 = Color(0xFF94A3B8)
val Slate500 = Color(0xFF64748B)
val Slate600 = Color(0xFF475569)
val Slate700 = Color(0xFF334155)
val Slate900 = Color(0xFF0F172A)

// --- Semantic state colours (attendance / status chips) ---
val StatePresent = BrandGreen
val StateLate    = Color(0xFFE0A800)   // amber-ish — distinct from brand red
val StateAbsent  = BrandRed
val StateExcused = Slate500
