package com.likhodievskii.techdigest.presentation.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


@Composable
fun TechDigestTopAppBar(
    modifier: Modifier = Modifier,
    onClearButtonClick: () -> Unit,
    text : String
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(text = text)
        },
        actions = {
            IconButton(
                onClick = {
                    onClearButtonClick()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Clear,
                    contentDescription = "Clear all articles"
                )
            }
        }
    )
}