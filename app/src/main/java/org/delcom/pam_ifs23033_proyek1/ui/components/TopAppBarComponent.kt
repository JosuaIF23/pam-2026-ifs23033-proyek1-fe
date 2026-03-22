package org.delcom.pam_ifs23033_proyek1.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_ifs23033_proyek1.helper.RouteHelper

data class TopAppBarMenuItem(val text: String, val icon: ImageVector, val route: String? = null, val onClick: (() -> Unit)? = null, val isDestructive: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarComponent(
    navController: NavHostController, title: String = "Home", showBackButton: Boolean = true,
    customMenuItems: List<TopAppBarMenuItem>? = null, onBackClick: (() -> Unit)? = null,
    withSearch: Boolean = false, searchQuery: TextFieldValue = TextFieldValue(""),
    onSearchQueryChange: (TextFieldValue) -> Unit = {}, onSearchAction: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    val queryFocusRequester = remember { FocusRequester() }

    Surface(
        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp), color = MaterialTheme.colorScheme.surface
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showBackButton && !isSearching) {
                        IconButton(onClick = { onBackClick?.invoke() ?: RouteHelper.back(navController) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    }
                    if (isSearching) {
                        TextField(
                            value = searchQuery, onValueChange = onSearchQueryChange, placeholder = { Text("Cari...") },
                            singleLine = true, modifier = Modifier.fillMaxWidth().focusRequester(queryFocusRequester),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            // PERBAIKAN DI SINI: Membungkus onSearchAction dengan { }
                            keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent)
                        )
                        LaunchedEffect(Unit) { queryFocusRequester.requestFocus() }
                    } else { Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal)) }
                }
            },
            actions = {
                if (isSearching) {
                    IconButton(onClick = { isSearching = false; onSearchQueryChange(TextFieldValue("")); onSearchAction() }) { Icon(Icons.Filled.Close, "Tutup") }
                } else {
                    if (withSearch) IconButton(onClick = { isSearching = true }) { Icon(Icons.Filled.Search, "Cari") }
                    if (customMenuItems != null) {
                        IconButton(onClick = { expanded = true }) { Icon(Icons.Filled.MoreVert, "Menu") }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            customMenuItems.forEach { item ->
                                DropdownMenuItem(
                                    text = { Row { Icon(item.icon, null, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text(item.text) } },
                                    onClick = { expanded = false; if (item.route != null) RouteHelper.to(navController, item.route); item.onClick?.invoke() }
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}