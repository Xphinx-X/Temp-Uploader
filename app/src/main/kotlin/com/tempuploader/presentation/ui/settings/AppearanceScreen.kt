package com.tempuploader.presentation.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TextFormat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tempuploader.data.preferences.FontOption
import com.tempuploader.data.preferences.ThemeMode
import com.tempuploader.data.preferences.ThemePreferencesRepository
import kotlinx.coroutines.launch

@Composable
fun AppearanceScreen() {
    val context = LocalContext.current
    val repository = remember { ThemePreferencesRepository(context) }
    val preferences by repository.themePreferencesFlow.collectAsStateWithLifecycle(
        initialValue = com.tempuploader.data.preferences.ThemePreferences()
    )
    val coroutineScope = rememberCoroutineScope()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 88.dp,
            bottom = 100.dp
        )
    ) {
        item {
            PreferenceCategory(title = "Theming")
        }
        
        item {
            ThemeSelector(
                selectedTheme = preferences.themeMode,
                onThemeChange = { mode ->
                    coroutineScope.launch {
                        repository.setThemeMode(mode)
                    }
                },
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
            )
        }
        
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        item {
            FontSelector(
                selectedFont = preferences.fontOption,
                onFontChange = { font ->
                    coroutineScope.launch {
                        repository.setFontOption(font)
                    }
                },
                shape = RoundedCornerShape(8.dp)
            )
        }
        
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        item {
            SettingsToggle(
                title = "Dynamic Color",
                description = "Apply system wallpaper colors (Android 12+)",
                checked = preferences.dynamicColor,
                onCheckedChange = { enabled ->
                    coroutineScope.launch {
                        repository.setDynamicColor(enabled)
                    }
                },
                icon = Icons.Outlined.Palette,
                shape = RoundedCornerShape(8.dp)
            )
        }
        
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        item {
            SettingsToggle(
                title = "Amoled Mode",
                description = "Pure black background for AMOLED screens",
                checked = preferences.amoledMode,
                onCheckedChange = { enabled ->
                    coroutineScope.launch {
                        repository.setAmoledMode(enabled)
                    }
                },
                icon = Icons.Outlined.DarkMode,
                shape = RoundedCornerShape(8.dp)
            )
        }
        
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        item {
            SettingsToggle(
                title = "Expressive Color Set",
                description = "Tone down backgrounds and make containers standout",
                checked = preferences.expressiveColors,
                onCheckedChange = { enabled ->
                    coroutineScope.launch {
                        repository.setExpressiveColors(enabled)
                    }
                },
                icon = Icons.Outlined.Layers,
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
            )
        }
    }
}

@Composable
private fun PreferenceCategory(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun ThemeSelector(
    selectedTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    shape: Shape = RoundedCornerShape(24.dp)
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Theme Mode",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val themeOptions = listOf(
                ThemeMode.FOLLOW_SYSTEM to "System",
                ThemeMode.LIGHT to "Light",
                ThemeMode.DARK to "Dark"
            )
            
            val selectedIndex = themeOptions.indexOfFirst { it.first == selectedTheme }
            val scope = rememberCoroutineScope()
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                themeOptions.forEachIndexed { index, (mode, label) ->
                    val isSelected = index == selectedIndex
                    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    var isTapped by remember { mutableStateOf(false) }
                    
                    val animatedWeight by animateFloatAsState(
                        targetValue = when {
                            isPressed || isTapped -> 1.4f
                            isSelected -> 1.2f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "weight_$index"
                    )
                    
                    val baseR = 20.dp
                    val smallR = 8.dp
                    val startR by animateDpAsState(
                        targetValue = if (isPressed || isTapped) baseR * 0.6f else if (isSelected || index == 0) baseR else smallR,
                        label = "startR_$index"
                    )
                    val endR by animateDpAsState(
                        targetValue = if (isPressed || isTapped) baseR * 0.6f else if (isSelected || index == themeOptions.size - 1) baseR else smallR,
                        label = "endR_$index"
                    )
                    
                    Surface(
                        onClick = {
                            scope.launch {
                                isTapped = true
                                kotlinx.coroutines.delay(100)
                                isTapped = false
                            }
                            onThemeChange(mode)
                        },
                        modifier = Modifier
                            .weight(animatedWeight)
                            .graphicsLayer {
                                scaleX = if (isPressed) 0.95f else 1f
                                scaleY = if (isPressed) 0.95f else 1f
                            },
                        shape = RoundedCornerShape(
                            topStart = startR,
                            bottomStart = startR,
                            topEnd = endR,
                            bottomEnd = endR
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        interactionSource = interactionSource
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FontSelector(
    selectedFont: FontOption,
    onFontChange: (FontOption) -> Unit,
    shape: Shape = RoundedCornerShape(24.dp)
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TextFormat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Font Style",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val fontOptions = listOf(
                FontOption.SYSTEM to "System",
                FontOption.NUNITO to "Nunito"
            )
            
            val selectedIndex = fontOptions.indexOfFirst { it.first == selectedFont }
            val scope = rememberCoroutineScope()
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                fontOptions.forEachIndexed { index, (font, label) ->
                    val isSelected = index == selectedIndex
                    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    var isTapped by remember { mutableStateOf(false) }
                    
                    val animatedWeight by animateFloatAsState(
                        targetValue = when {
                            isPressed || isTapped -> 1.4f
                            isSelected -> 1.2f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "weight_$index"
                    )
                    
                    val baseR = 20.dp
                    val smallR = 8.dp
                    val startR by animateDpAsState(
                        targetValue = if (isPressed || isTapped) baseR * 0.6f else if (isSelected || index == 0) baseR else smallR,
                        label = "startR_$index"
                    )
                    val endR by animateDpAsState(
                        targetValue = if (isPressed || isTapped) baseR * 0.6f else if (isSelected || index == fontOptions.size - 1) baseR else smallR,
                        label = "endR_$index"
                    )
                    
                    Surface(
                        onClick = {
                            scope.launch {
                                isTapped = true
                                kotlinx.coroutines.delay(100)
                                isTapped = false
                            }
                            onFontChange(font)
                        },
                        modifier = Modifier
                            .weight(animatedWeight)
                            .graphicsLayer {
                                scaleX = if (isPressed) 0.95f else 1f
                                scaleY = if (isPressed) 0.95f else 1f
                            },
                        shape = RoundedCornerShape(
                            topStart = startR,
                            bottomStart = startR,
                            topEnd = endR,
                            bottomEnd = endR
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        interactionSource = interactionSource
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    shape: Shape = RoundedCornerShape(24.dp),
    enabled: Boolean = true
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    Surface(
        onClick = { if (enabled) onCheckedChange(!checked) },
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        enabled = enabled,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            val thumbSize by animateDpAsState(
                targetValue = if (checked) 28.dp else 24.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "thumb_size"
            )
            
            val iconColor by animateColorAsState(
                targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "switch_icon_color"
            )
            
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = {
                    Box(
                        modifier = Modifier.size(thumbSize),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = checked,
                            transitionSpec = {
                                (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                        scaleIn(initialScale = 0.5f, animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow)))
                                    .togetherWith(fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                            scaleOut(targetScale = 0.5f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                            },
                            label = "switch_icon_anim"
                        ) { isChecked ->
                            Icon(
                                imageVector = if (isChecked) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(if (isChecked) 18.dp else 16.dp),
                                tint = iconColor
                            )
                        }
                    }
                }
            )
        }
    }
}