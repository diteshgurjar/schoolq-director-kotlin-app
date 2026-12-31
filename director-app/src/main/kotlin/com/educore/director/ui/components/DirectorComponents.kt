package com.educore.director.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.director.ui.theme.LocalDirectorColors

@Composable
fun DirectorTopHeader(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    unreadAlerts: Int = 0,
    onNotificationsClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val d = LocalDirectorColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(d.headerGradientStart, d.headerGradientEnd)))
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            }
            if (onNotificationsClick != null) {
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(onClick = onNotificationsClick, modifier = Modifier.size(38.dp)) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    if (unreadAlerts > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp, end = 4.dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(d.absentFg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadAlerts > 9) "9+" else unreadAlerts.toString(),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorCard(
    modifier: Modifier = Modifier,
    padding: Dp = 14.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val d = LocalDirectorColors.current
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = if (onClick != null) modifier.clip(shape).clickable(onClick = onClick) else modifier,
        shape = shape,
        color = containerColor,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, d.cardBorder)
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun DirectorDashboardTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val d = LocalDirectorColors.current
    DirectorCard(
        modifier = modifier,
        padding = 10.dp,
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconTint.copy(alpha = 0.11f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(d.absentFg)
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DirectorPillBadge(label: String, fgColor: Color, bgColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(text = label, color = fgColor, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun DirectorSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val d = LocalDirectorColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(d.mutedTileBg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private object DirectorAvatarCache {
    private val cache = android.util.LruCache<String, android.graphics.Bitmap>(48)
    fun get(url: String): android.graphics.Bitmap? = cache.get(url)
    fun put(url: String, bmp: android.graphics.Bitmap) { cache.put(url, bmp) }
}

@Composable
fun rememberDirectorRemoteBitmap(photoUrl: String?): ImageBitmap? {
    val raw = photoUrl?.trim()?.replace("\\", "/").orEmpty()
    if (raw.isBlank() || raw.equals("null", ignoreCase = true)) return null
    if (raw.startsWith("data:image", ignoreCase = true)) {
        val commaIdx = raw.indexOf(',')
        if (commaIdx > 0) {
            return remember(raw) {
                runCatching {
                    val decoded = android.util.Base64.decode(raw.substring(commaIdx + 1), android.util.Base64.DEFAULT)
                    android.graphics.BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
                }.getOrNull()
            }
        }
        return null
    }
    val base = com.educore.director.ui.DirectorViewModel.DEFAULT_SERVER_URL.trimEnd('/')
    val normalized = when {
        raw.startsWith("https://") -> raw
        raw.startsWith("http://") -> if (raw.contains("onrender.com")) raw.replaceFirst("http://", "https://") else raw
        raw.startsWith("/") -> "$base$raw"
        else -> "$base/$raw"
    }.replace(" ", "%20")
    val context = LocalContext.current
    var bitmap by remember(normalized) { mutableStateOf(DirectorAvatarCache.get(normalized)?.asImageBitmap()) }
    LaunchedEffect(normalized) {
        if (bitmap == null) {
            val loaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val cacheDir = java.io.File(context.cacheDir, "dir_img_cache").apply { mkdirs() }
                    val key = java.security.MessageDigest.getInstance("SHA-256")
                        .digest(normalized.toByteArray())
                        .joinToString("") { "%02x".format(it) }
                    val diskFile = java.io.File(cacheDir, "$key.img")
                    var bytes: ByteArray? = if (diskFile.exists() && diskFile.length() > 0L) diskFile.readBytes() else null
                    var downloadedNow = false
                    if (bytes == null) {
                        val conn = (java.net.URL(normalized).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 8000
                            readTimeout = 8000
                            instanceFollowRedirects = true
                        }
                        if (conn.responseCode in 200..299) {
                            bytes = conn.inputStream.use { it.readBytes() }
                            downloadedNow = true
                        }
                    }
                    val rawImg = bytes ?: return@runCatching null
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeByteArray(rawImg, 0, rawImg.size, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                        if (diskFile.exists()) diskFile.delete()
                        return@runCatching null
                    }
                    var sample = 1
                    while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) sample *= 2
                    val decoded = android.graphics.BitmapFactory.decodeByteArray(
                        rawImg,
                        0,
                        rawImg.size,
                        android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                    )
                    if (decoded != null && downloadedNow) diskFile.writeBytes(rawImg)
                    decoded
                }.getOrNull()
            }
            if (loaded != null) {
                DirectorAvatarCache.put(normalized, loaded)
                bitmap = loaded.asImageBitmap()
            }
        }
    }
    return bitmap
}

@Composable
fun DirectorInitialsAvatar(
    name: String,
    size: Dp = 44.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f),
    contentColor: Color = MaterialTheme.colorScheme.primary,
    photoUrl: String? = null
) {
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() && !it.endsWith(".") }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "D" }
    val remoteBmp = rememberDirectorRemoteBitmap(photoUrl)
    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.5.dp, contentColor.copy(alpha = 0.25f))
    ) {
        if (remoteBmp != null) {
            Image(
                bitmap = remoteBmp,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(text = initials, color = contentColor, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.36f).sp)
            }
        }
    }
}
