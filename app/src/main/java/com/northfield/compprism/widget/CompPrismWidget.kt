package com.northfield.compprism.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.compprism.MainActivity
import com.northfield.compprism.R
import com.northfield.compprism.data.local.CompPrismDatabase
import com.northfield.compprism.domain.engine.CompensationEngine
import java.text.NumberFormat
import java.util.Locale

class CompPrismWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val offers = runCatching {
            CompPrismDatabase.getInstance(context).jobOfferDao().getAllOnce().map { it.toDomain() }
        }.getOrDefault(emptyList())

        val summary = CompensationEngine.compareOffers(offers)
        val topProjection = summary.projections.firstOrNull { it.offer.id == summary.winnerOfferId }
            ?: summary.projections.firstOrNull()

        provideContent {
            GlanceTheme {
                WidgetContent(
                    appTitle = context.getString(R.string.app_name),
                    emptyLabel = context.getString(R.string.widget_empty_state),
                    topCompany = topProjection?.offer?.companyName,
                    fourYearCola = topProjection?.fourYearColaNormalizedTotal,
                    y1Cliff = topProjection?.yearOneCliffAmount,
                )
            }
        }
    }
}

@Composable
private fun WidgetContent(
    appTitle: String,
    emptyLabel: String,
    topCompany: String?,
    fourYearCola: Double?,
    y1Cliff: Double?,
) {
    val fmt = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
    ) {
        Text(
            text = appTitle,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(6.dp))
        if (topCompany != null && fourYearCola != null && y1Cliff != null) {
            Text(
                text = topCompany,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "4Y COLA: ${fmt.format(fourYearCola)}",
                style = TextStyle(
                    color = GlanceTheme.colors.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Text(
                text = "Y1 RSU: ${fmt.format(y1Cliff)}",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
            )
        } else {
            Text(
                text = emptyLabel,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 13.sp,
                ),
            )
        }
    }
}

class CompPrismWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompPrismWidget()
}
