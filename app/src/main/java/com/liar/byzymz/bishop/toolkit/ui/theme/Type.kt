/*
 * Liar-Bishop-toolkit - Android toolkit for Bishop file formats
 * Copyright (c) 2026 BYZYMZ
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.liar.byzymz.bishop.tookit.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppTypography {
    val titleTopBar      = TextStyle(fontSize = 22.sp, lineHeight = 18.sp, fontWeight = FontWeight.W600)
    val titleSubTopBar   = TextStyle(fontSize = 14.sp, lineHeight = 18.sp)
    val titleLarge       = TextStyle(fontSize = 19.sp, lineHeight = 26.sp, fontWeight = FontWeight.W600)
    val titleMedium      = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.W600)
    val titleSmall       = TextStyle(fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.W600)
    val titleVerySmall   = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.W600)
    val bodyLarge        = TextStyle(fontSize = 15.sp, lineHeight = 24.sp)
    val bodyMedium       = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
    val bodySmall        = TextStyle(fontSize = 13.sp, lineHeight = 17.sp)
    val labelLarge       = TextStyle(fontSize = 16.sp, lineHeight = 20.sp)
    val labelMedium      = TextStyle(fontSize = 14.sp, lineHeight = 18.sp)
    val labelSmall       = TextStyle(fontSize = 13.sp, lineHeight = 15.sp)
    val dropDownItem     = TextStyle(fontSize = 16.sp, lineHeight = 22.sp)

    val preferenceTitle = TextStyle(
        fontSize   = 16.sp,
        lineHeight  = 18.sp,
        fontWeight = FontWeight.Medium
    )

    val preferenceDescription = TextStyle(
        fontSize   = 12.sp,
        lineHeight  = 14.sp,
        fontWeight = FontWeight.Normal
    )
    
    val preferenceDescription2 = TextStyle(
        fontSize   = 14.sp,
        lineHeight  = 14.sp,
        fontWeight = FontWeight.Medium
    )
}