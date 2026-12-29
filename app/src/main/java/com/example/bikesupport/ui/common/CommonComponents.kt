package com.example.bikesupport.ui.common

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.bikesupport.R
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeBlueSoft
import com.example.bikesupport.ui.theme.BikeBorderLight
import com.example.bikesupport.ui.theme.BikeNavyDark
import com.example.bikesupport.ui.theme.BikeNavyRing
import com.example.bikesupport.ui.theme.BikeOnSurfaceLight
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikeOutlineLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.ui.theme.BikeSurfaceVariantLight
import com.example.bikesupport.ui.theme.StatusError
import com.example.bikesupport.ui.theme.StatusErrorContainer
import com.example.bikesupport.ui.theme.StatusInfo
import com.example.bikesupport.ui.theme.StatusInfoContainer
import com.example.bikesupport.ui.theme.StatusNeutral
import com.example.bikesupport.ui.theme.StatusNeutralContainer
import com.example.bikesupport.ui.theme.StatusSuccess
import com.example.bikesupport.ui.theme.StatusSuccessContainer
import com.example.bikesupport.ui.theme.StatusWarning
import com.example.bikesupport.ui.theme.StatusWarningContainer

enum class BadgeType {
    SUCCESS,
    WARNING,
    ERROR,
    INFO,
    NEUTRAL
}

@Composable
fun TopBarCircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BikeBlueSoft,
    contentColor: Color = BikeBluePrimary
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BikeSupportTopBar(
    title: String,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                if (onNavigateBack != null) {
                    TopBarCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                    )
                }
            },
            actions = {
                actions()
                Spacer(modifier = Modifier.width(6.dp))
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = BikeSurfaceLight,
                titleContentColor = BikeOnSurfaceLight,
                navigationIconContentColor = BikeBluePrimary
            )
        )
        HorizontalDivider(thickness = 1.dp, color = BikeBorderLight)
    }
}

/**
 * Wadah hero berwarna Dark Navy dengan dekorasi lingkaran konsentris halus sesuai desain Figma.
 */
@Composable
fun NavyConcentricHero(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    ringCenterXFraction: Float = 0.88f,
    ringCenterYFraction: Float = 0.25f,
    showBottomLeftRings: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(BikeNavyDark)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 1.2.dp.toPx()
            val primaryCenter = Offset(
                x = size.width * ringCenterXFraction,
                y = size.height * ringCenterYFraction
            )
            val radii = listOf(0.18f, 0.34f, 0.50f, 0.68f)
            radii.forEach { factor ->
                drawCircle(
                    color = BikeNavyRing.copy(alpha = 0.55f),
                    radius = size.maxDimension * factor,
                    center = primaryCenter,
                    style = Stroke(width = strokePx)
                )
            }
            if (showBottomLeftRings) {
                val secondaryCenter = Offset(
                    x = size.width * 0.08f,
                    y = size.height * 0.94f
                )
                listOf(0.22f, 0.38f).forEach { factor ->
                    drawCircle(
                        color = BikeNavyRing.copy(alpha = 0.45f),
                        radius = size.maxDimension * factor,
                        center = secondaryCenter,
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }
        content()
    }
}

/**
 * Header bagian berpola Figma: eyebrow huruf kapital biru + judul tegas + subjudul abu-abu.
 */
@Composable
fun BikeSectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = BikeBluePrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = BikeOnSurfaceLight,
            fontWeight = FontWeight.Bold
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = BikeOnSurfaceVariantLight
            )
        }
    }
}

/**
 * Kartu putih standar Figma dengan sudut membulat 16dp dan garis tepi halus.
 */
@Composable
fun BikeCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    containerColor: Color = BikeSurfaceLight,
    borderColor: Color = BikeBorderLight,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Input formulir bergaya Figma: label tegas di atas kolom + border halus + validasi di bawah.
 */
@Composable
fun BikeLabeledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    helperText: String? = null,
    errorText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    readOnly: Boolean = false,
    enabled: Boolean = true
) {
    val isError = !errorText.isNullOrBlank()
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BikePlaceholderLight
                )
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            readOnly = readOnly,
            enabled = enabled,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BikeSurfaceLight,
                unfocusedContainerColor = BikeSurfaceLight,
                disabledContainerColor = BikeSurfaceVariantLight,
                errorContainerColor = BikeSurfaceLight,
                focusedBorderColor = BikeBluePrimary,
                unfocusedBorderColor = BikeOutlineLight,
                disabledBorderColor = BikeBorderLight,
                errorBorderColor = StatusError,
                focusedTextColor = BikeOnSurfaceLight,
                unfocusedTextColor = BikeOnSurfaceLight
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (isError) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorText!!,
                style = MaterialTheme.typography.bodySmall,
                color = StatusError
            )
        } else if (!helperText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
        }
    }
}

/**
 * Kolom pencarian bergaya Figma: putih bersih dengan sudut membulat 14dp dan ikon hapus.
 */
@Composable
fun BikeSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = BikePlaceholderLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = BikePlaceholderLight,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = BikeOnSurfaceVariantLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BikeSurfaceLight,
            unfocusedContainerColor = BikeSurfaceLight,
            focusedBorderColor = BikeBluePrimary,
            unfocusedBorderColor = BikeBorderLight,
            focusedTextColor = BikeOnSurfaceLight,
            unfocusedTextColor = BikeOnSurfaceLight
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Chip filter pil sesuai Figma (biru solid saat aktif, putih berbingkai saat nonaktif).
 */
@Composable
fun BikeFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) BikeBluePrimary else BikeSurfaceLight,
        border = if (selected) null else BorderStroke(1.dp, BikeBorderLight)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else BikeOnSurfaceVariantLight,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

/**
 * Banner info/peringatan pastel bergaya Figma.
 */
@Composable
fun BikeInfoBanner(
    text: String,
    type: BadgeType = BadgeType.INFO,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val (bg, fg, defaultIcon) = when (type) {
        BadgeType.SUCCESS -> Triple(StatusSuccessContainer, StatusSuccess, Icons.Default.Info)
        BadgeType.WARNING -> Triple(StatusWarningContainer, StatusWarning, Icons.Default.WarningAmber)
        BadgeType.ERROR -> Triple(StatusErrorContainer, StatusError, Icons.Default.WarningAmber)
        BadgeType.INFO -> Triple(StatusInfoContainer, StatusInfo, Icons.Default.Info)
        BadgeType.NEUTRAL -> Triple(StatusNeutralContainer, StatusNeutral, Icons.Default.Info)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon ?: defaultIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = fg
            )
        }
    }
}

@Composable
fun BikePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BikeBluePrimary,
            contentColor = Color.White,
            disabledContainerColor = BikeSurfaceVariantLight,
            disabledContentColor = BikePlaceholderLight
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.2.dp,
                color = Color.White
            )
        } else {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun BikeSoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val bg = if (isDestructive) StatusErrorContainer else BikeBlueSoft
    val fg = if (isDestructive) StatusError else BikeBluePrimary

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = BikeSurfaceVariantLight,
            disabledContentColor = BikePlaceholderLight
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun LoadingView(
    message: String = stringResource(R.string.loading_data),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = BikeBluePrimary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = BikeOnSurfaceVariantLight,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Grid skeleton memuat 2 kolom sesuai desain Figma (04 / Katalog — Memuat).
 */
@Composable
fun CatalogSkeletonGrid(
    label: String = "Memuat produk...",
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "catalogSkeleton")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(
                color = BikeBluePrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = BikeOnSurfaceVariantLight
            )
        }

        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(2) {
                    BikeCard(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(pulseAlpha),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BikeSurfaceVariantLight)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(BikeSurfaceVariantLight)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(BikeSurfaceVariantLight)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    title: String = "Data belum dapat dimuat"
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        BikeCard(
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(BikeBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = BikeBluePrimary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BikeOnSurfaceVariantLight,
                    textAlign = TextAlign.Center
                )
                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BikeOutlineLight),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.btn_retry),
                            style = MaterialTheme.typography.labelLarge,
                            color = BikeBluePrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = BikeBluePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String = stringResource(R.string.empty_data_title),
    subtitle: String? = null,
    icon: ImageVector = Icons.Default.Inbox,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        BikeCard(
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 30.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(BikeBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = BikeBluePrimary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight,
                    textAlign = TextAlign.Center
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BikeOnSurfaceVariantLight,
                        textAlign = TextAlign.Center
                    )
                }
                if (!actionText.isNullOrBlank() && onAction != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    BikePrimaryButton(
                        text = actionText,
                        onClick = onAction
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    type: BadgeType,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = when (type) {
        BadgeType.SUCCESS -> StatusSuccessContainer to StatusSuccess
        BadgeType.WARNING -> StatusWarningContainer to StatusWarning
        BadgeType.ERROR -> StatusErrorContainer to StatusError
        BadgeType.INFO -> StatusInfoContainer to StatusInfo
        BadgeType.NEUTRAL -> StatusNeutralContainer to StatusNeutral
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String = stringResource(R.string.btn_confirm),
    cancelText: String = stringResource(R.string.btn_cancel),
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    warningText: String? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = BikeSurfaceLight,
            border = BorderStroke(1.dp, BikeBorderLight),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDestructive) StatusErrorContainer else BikeBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDestructive) Icons.Default.DeleteOutline else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isDestructive) StatusError else BikeBluePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BikeOnSurfaceLight
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BikeOnSurfaceVariantLight
                )

                if (!warningText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BikeInfoBanner(
                        text = warningText,
                        type = if (isDestructive) BadgeType.ERROR else BadgeType.INFO
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BikeOutlineLight),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Text(
                            text = cancelText,
                            style = MaterialTheme.typography.labelLarge,
                            color = BikeOnSurfaceLight
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDestructive) StatusError else BikeBluePrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Text(
                            text = confirmText,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

data class KeyValuePair(
    val key: String = "",
    val value: String = ""
)

@Composable
fun DynamicKeyValueInput(
    items: List<KeyValuePair>,
    onItemsChange: (List<KeyValuePair>) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.attr_section_title),
    keyLabel: String = stringResource(R.string.attr_key_label),
    valueLabel: String = stringResource(R.string.attr_value_label),
    addButtonText: String = stringResource(R.string.btn_add_attribute),
    enabled: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = BikeOnSurfaceLight
        )

        items.forEachIndexed { index, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = pair.key,
                    onValueChange = { newKey ->
                        val updated = items.toMutableList()
                        updated[index] = pair.copy(key = newKey)
                        onItemsChange(updated)
                    },
                    placeholder = {
                        Text(
                            text = keyLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = BikePlaceholderLight
                        )
                    },
                    singleLine = true,
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BikeSurfaceLight,
                        unfocusedContainerColor = BikeSurfaceLight,
                        focusedBorderColor = BikeBluePrimary,
                        unfocusedBorderColor = BikeOutlineLight
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = pair.value,
                    onValueChange = { newValue ->
                        val updated = items.toMutableList()
                        updated[index] = pair.copy(value = newValue)
                        onItemsChange(updated)
                    },
                    placeholder = {
                        Text(
                            text = valueLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = BikePlaceholderLight
                        )
                    },
                    singleLine = true,
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BikeSurfaceLight,
                        unfocusedContainerColor = BikeSurfaceLight,
                        focusedBorderColor = BikeBluePrimary,
                        unfocusedBorderColor = BikeOutlineLight
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        val updated = items.toMutableList()
                        updated.removeAt(index)
                        onItemsChange(updated)
                    },
                    enabled = enabled,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_remove_attribute),
                        tint = BikeOnSurfaceVariantLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Button(
            onClick = { onItemsChange(items + KeyValuePair()) },
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BikeBlueSoft,
                contentColor = BikeBluePrimary,
                disabledContainerColor = BikeSurfaceVariantLight,
                disabledContentColor = BikePlaceholderLight
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = addButtonText,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}