package com.owlex.devmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.owlex.devmanager.R
import com.owlex.devmanager.ui.theme.AppTheme
import com.owlex.devmanager.ui.theme.IconSize

/** Round floating "add" button shared by the list screens. */
@Composable
fun AddFab(onClick: () -> Unit, description: String, modifier: Modifier = Modifier) {
    val p = AppTheme.palette
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .pressScale(source, 0.92f)
            .size(56.dp)
            .background(p.ink, CircleShape)
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ix_linear_add), description, tint = p.onInk, modifier = Modifier.size(IconSize.lg))
    }
}
