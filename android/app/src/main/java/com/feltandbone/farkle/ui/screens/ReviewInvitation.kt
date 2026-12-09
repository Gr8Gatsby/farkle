package com.feltandbone.farkle.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.feltandbone.farkle.R
import com.feltandbone.farkle.ui.theme.*

/** A voluntary link, enabled only when the Android app has a real published listing. */
@Composable
internal fun ReviewInvitation() {
    val url = stringResource(R.string.review_listing_url)
    if (url.isBlank()) return
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth().clickable { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.heightIn(min = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Enjoy the game?", color = Ink2, fontFamily = PlexSans, fontSize = 12.uiSp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.StarOutline, null, Modifier.size(20.dp), tint = Walnut)
            Text("Leave a 5-star review", color = Walnut, fontFamily = PlexSans, fontSize = 13.uiSp)
        }
    }
}
