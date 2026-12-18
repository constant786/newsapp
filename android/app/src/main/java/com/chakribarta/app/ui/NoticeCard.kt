package com.chakribarta.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chakribarta.app.R
import com.chakribarta.app.data.Notice
import com.chakribarta.app.data.NoticeType
import com.chakribarta.app.ui.theme.AccentLavender
import com.chakribarta.app.ui.theme.CanvasCharcoal
import com.chakribarta.app.ui.theme.CardDark
import com.chakribarta.app.ui.theme.CardElevated
import com.chakribarta.app.ui.theme.ChakriBartaTheme
import com.chakribarta.app.ui.theme.DemoBadgeBg
import com.chakribarta.app.ui.theme.DemoBadgeBorder
import com.chakribarta.app.ui.theme.DemoBadgeText
import com.chakribarta.app.ui.theme.LavenderBorder
import com.chakribarta.app.ui.theme.LavenderSurface
import com.chakribarta.app.ui.theme.SoftBorder
import com.chakribarta.app.ui.theme.TextMuted
import com.chakribarta.app.ui.theme.TextOffWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoticeCard(
    notice: Notice,
    position: Int,
    totalCount: Int,
    onOpenOfficialUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, SoftBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp)
        ) {
            // Scrollable content area keeps long text accessible on small phones & large font sizes.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top metadata: Agency, Notice Type, optional DEMO badge, and card counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NoticePill(
                            text = notice.agency,
                            background = CardElevated,
                            contentColor = TextOffWhite,
                            borderColor = SoftBorder
                        )
                        NoticePill(
                            text = notice.type.labelEn,
                            background = LavenderSurface,
                            contentColor = AccentLavender,
                            borderColor = LavenderBorder
                        )
                        if (notice.isDemo) {
                            NoticePill(
                                text = stringResource(R.string.demo_badge),
                                background = DemoBadgeBg,
                                contentColor = DemoBadgeText,
                                borderColor = DemoBadgeBorder
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "${position + 1} / $totalCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Existing stored headline displayed verbatim
                Text(
                    text = notice.headlineBn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextOffWhite
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Existing stored summary displayed verbatim
                Text(
                    text = notice.summaryBn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Clear deadline panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = LavenderSurface,
                    border = BorderStroke(1.dp, LavenderBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = AccentLavender.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = AccentLavender,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.deadline_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentLavender
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = notice.deadline ?: stringResource(R.string.deadline_missing),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextOffWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SoftBorder.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(14.dp))

            // Official Notice CTA
            Button(
                onClick = { onOpenOfficialUrl(notice.officialUrl) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentLavender,
                    contentColor = CanvasCharcoal
                )
            ) {
                Text(
                    text = stringResource(R.string.official_notice_cta),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (position == 0 && totalCount > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = TextMuted.copy(alpha = 0.75f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.swipe_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticePill(
    text: String,
    background: Color,
    contentColor: Color,
    borderColor: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = background,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

@Preview(
    name = "Notice Card — Dark Editorial",
    showBackground = true,
    backgroundColor = 0xFF101015,
    widthDp = 390,
    heightDp = 680
)
@Composable
private fun NoticeCardPreview() {
    ChakriBartaTheme {
        NoticeCard(
            notice = Notice(
                id = "demo-1",
                headlineBn = "পশ্চিমবঙ্গ পুলিশ কনস্টেবল নিয়োগ ২০২৬",
                summaryBn = "মোট ১০,০০০ শূন্যপদে আবেদন শুরু হয়েছে।\nঅনলাইনে আবেদন করা যাবে অফিশিয়াল পোর্টালে।",
                agency = "WBPRB",
                type = NoticeType.RECRUITMENT,
                deadline = "2026-12-31",
                officialUrl = "https://prb.wb.gov.in/",
                isDemo = true,
                publishedAtMillis = 1766000000000L
            ),
            position = 0,
            totalCount = 4,
            onOpenOfficialUrl = {}
        )
    }
}
