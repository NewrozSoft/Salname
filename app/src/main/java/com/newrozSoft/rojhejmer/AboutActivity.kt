package com.newrozSoft.rojhejmer

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.newrozSoft.rojhejmer.ui.components.SalnameToast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.newrozSoft.rojhejmer.data.AppLanguage
import com.newrozSoft.rojhejmer.data.AppLocalization
import com.newrozSoft.rojhejmer.data.PreferencesManager
import com.newrozSoft.rojhejmer.ui.components.KurdishKilimBorder
import com.newrozSoft.rojhejmer.ui.components.VectorAppsIcon
import com.newrozSoft.rojhejmer.ui.components.VectorChevronIcon
import com.newrozSoft.rojhejmer.ui.components.VectorEmailIcon
import com.newrozSoft.rojhejmer.ui.components.VectorStarIcon
import com.newrozSoft.rojhejmer.ui.theme.KurdishSunGold
import com.newrozSoft.rojhejmer.ui.theme.SalnameTheme

class AboutActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = PreferencesManager(this)
        val lang = prefs.language
        val isDarkTheme = prefs.isDarkTheme
        val themeMode = prefs.themeMode

        setContent {
            SalnameTheme(
                darkTheme = isDarkTheme,
                themeMode = themeMode
            ) {
                AboutScreen(
                    lang = lang,
                    onBackClick = { finish() },
                    onContactClick = { sendEmail(this) },
                    onOtherProductsClick = { openOtherProducts(this) },
                    onRateAppClick = { rateApp(this) }
                )
            }
        }
    }

    private fun sendEmail(context: Context) {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:newroz.soft@gmail.com")
            putExtra(Intent.EXTRA_SUBJECT, "Salnameya Kurdî")
        }
        try {
            context.startActivity(emailIntent)
        } catch (_: Exception) {
            SalnameToast.show(context, "newroz.soft@gmail.com", isLong = true)
        }
    }

    private fun openOtherProducts(context: Context) {
        val playSearchUrl = "https://play.google.com/store/search?q=NewrozSoft&c=apps"
        val marketSearchUri = Uri.parse("market://search?q=NewrozSoft&c=apps")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, marketSearchUri))
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(playSearchUrl)))
            } catch (_: Exception) {
                SalnameToast.show(context, "Google Play Store")
            }
        }
    }

    private fun rateApp(context: Context) {
        val packageName = context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                SalnameToast.show(context, "Google Play Store")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    lang: AppLanguage,
    onBackClick: () -> Unit,
    onContactClick: () -> Unit,
    onOtherProductsClick: () -> Unit,
    onRateAppClick: () -> Unit
) {
    val layoutDir = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val pageTitle = AppLocalization.getAboutUsTitle(lang)
    val appTitle = AppLocalization.getAppTitle(lang)
    val tagline = AppLocalization.getAboutUsTagline(lang)
    val description = AppLocalization.getAboutUsDescription(lang)
    val developerTitle = AppLocalization.getAboutUsDeveloperLabel(lang)
    val developerName = stringResource(R.string.about_developer_name)
    val designerDevTitle = AppLocalization.getAboutUsDesignerDevLabel(lang)
    val designerDevName = stringResource(R.string.about_designer_dev_name)
    val emailTitle = AppLocalization.getAboutUsEmailLabel(lang)
    val emailAddress = stringResource(R.string.about_email_address)
    val btnContactUs = AppLocalization.getAboutUsContactUs(lang)
    val btnOtherProducts = AppLocalization.getAboutUsOtherProducts(lang)
    val btnRateApp = AppLocalization.getAboutUsRateApp(lang)
    val context = LocalContext.current
    val versionName = remember(context) {
        try {
            val packageInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            packageInfo.versionName ?: "2027.1.1"
        } catch (_: Exception) {
            "2027.1.1"
        }
    }
    val versionLabel = AppLocalization.getAboutUsVersion(lang, versionName)
    val appIconBitmap = remember(context) {
        try {
            val drawable = context.packageManager.getApplicationIcon(context.packageName)
            val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 120
            val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 120
            val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = pageTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            VectorChevronIcon(
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurface,
                                pointLeft = !lang.isRtl
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brand Hero Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // App Launcher Icon container with rounded corners, gold border & shadow
                            Surface(
                                modifier = Modifier.size(86.dp),
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                shadowElevation = 8.dp,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 2.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            KurdishSunGold,
                                            Color(0xFFFFD54F),
                                            KurdishSunGold
                                        )
                                    )
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(20.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (appIconBitmap != null) {
                                        Image(
                                            bitmap = appIconBitmap,
                                            contentDescription = appTitle,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_launcher_source),
                                            contentDescription = appTitle,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = appTitle,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = tagline,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = KurdishSunGold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Version Pill
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = versionLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Cultural Mission / Introduction Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        KurdishKilimBorder(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            height = 10.dp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = description,
                            fontSize = 15.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Developer Information Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        InfoRow(
                            label = developerTitle,
                            value = developerName,
                            labelColor = MaterialTheme.colorScheme.primary,
                            valueColor = MaterialTheme.colorScheme.onSurface
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            thickness = 0.75.dp
                        )

                        InfoRow(
                            label = designerDevTitle,
                            value = designerDevName,
                            labelColor = MaterialTheme.colorScheme.primary,
                            valueColor = MaterialTheme.colorScheme.onSurface
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            thickness = 0.75.dp
                        )

                        InfoRow(
                            label = emailTitle,
                            value = emailAddress,
                            labelColor = MaterialTheme.colorScheme.primary,
                            valueColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                DataSourcesCard(lang)

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons Section (3 distinct, beautiful buttons)
                AboutActionButton(
                    title = btnContactUs,
                    subtitle = emailAddress,
                    pointChevronLeft = lang.isRtl,
                    icon = {
                        VectorEmailIcon(
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    },
                    onClick = onContactClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                AboutActionButton(
                    title = btnOtherProducts,
                    subtitle = "Google Play",
                    pointChevronLeft = lang.isRtl,
                    icon = {
                        VectorAppsIcon(
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    },
                    onClick = onOtherProductsClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                AboutActionButton(
                    title = btnRateApp,
                    subtitle = "Google Play Store",
                    pointChevronLeft = lang.isRtl,
                    icon = {
                        VectorStarIcon(
                            modifier = Modifier.size(20.dp),
                            tint = KurdishSunGold
                        )
                    },
                    onClick = onRateAppClick
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Footer Copyright
                Text(
                    text = "© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} newrozSoft",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DataSourcesCard(lang: AppLanguage) {
    val context = LocalContext.current
    fun pick(kmr: String, ckb: String, fa: String, tr: String) = when (lang) {
        AppLanguage.KURMANJI -> kmr
        AppLanguage.SORANI -> ckb
        AppLanguage.PERSIAN -> fa
        AppLanguage.TURKISH -> tr
    }
    fun open(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            SalnameToast.show(context, url, isLong = true)
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Text(
                text = pick("Çavkaniyên daneyan", "سەرچاوەی زانیارییەکان", "منابع داده‌ها", "Veri kaynakları"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            val body = listOf(
                pick(
                    "Bûyerên dîrokî: Wîkîpediya Kurdî (CC BY-SA 4.0). Nivîs hatine kurtkirin û wergerandin; wergera Soranî bi makîneyê ye û dibe ku şaşî tê de hebin.",
                    "ڕووداوە مێژووییەکان: ویکیپیدیای کوردی (CC BY-SA 4.0). دەقەکان کورت کراونەتەوە و وەرگێڕدراون؛ وەرگێڕانی سۆرانی ماشینییە و لەوانەیە هەڵەی تێدا بێت.",
                    "رویدادهای تاریخی: ویکی‌پدیای کوردی (CC BY-SA 4.0). متن‌ها کوتاه و ترجمه شده‌اند؛ ترجمه‌ی سورانی ماشینی است و ممکن است خطا داشته باشد.",
                    "Tarihî olaylar: Kürtçe Vikipedi (CC BY-SA 4.0). Metinler kısaltıldı ve çevrildi; Sorani çeviri makine çevirisidir ve hata içerebilir."
                ),
                pick(
                    "Demên nimêjê: ji bo hin bajaran tabloyên amade yên muslim_db; ji bo cihên din hesabkirina astronomîk.",
                    "کاتەکانی بانگ: بۆ هەندێک شار خشتەی ئامادەی muslim_db؛ بۆ شوێنەکانی تر ژمێریاری گەردوونی.",
                    "اوقات شرعی: برای برخی شهرها جدول آماده‌ی muslim_db و برای بقیه محاسبه‌ی نجومی.",
                    "Namaz vakitleri: bazı şehirler için hazır muslim_db tabloları, diğer yerler için astronomik hesaplama."
                ),
                pick(
                    "Dîroka Hîcrî hesabkirî ye û dibe ku bi dîtina hîvê re rojek an du roj cuda be.",
                    "ڕێکەوتی کۆچی بە ژمێریارییە و لەوانەیە ڕۆژێک یان دوو لەگەڵ بینینی مانگ جیاواز بێت.",
                    "تاریخ قمری محاسباتی است و ممکن است یک یا دو روز با رؤیت هلال تفاوت داشته باشد.",
                    "Hicrî tarih hesaplamayla bulunur ve hilalin görülmesinden bir iki gün farklı olabilir."
                )
            )
            body.forEach {
                Text(
                    text = it,
                    fontSize = 13.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            listOf(
                "ku.wikipedia.org" to "https://ku.wikipedia.org",
                "CC BY-SA 4.0" to "https://creativecommons.org/licenses/by-sa/4.0/"
            ).forEach { (label, url) ->
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { open(url) }.padding(vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun AboutActionButton(
    title: String,
    subtitle: String,
    pointChevronLeft: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            VectorChevronIcon(
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                pointLeft = pointChevronLeft
            )
        }
    }
}
