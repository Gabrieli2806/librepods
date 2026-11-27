package me.kavishdevar.librepods.presentation.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import me.kavishdevar.librepods.R
import me.kavishdevar.librepods.presentation.activities.MainActivity

class HeartRateWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        updateWidget(context, manager, appWidgetId)
    }

    companion object {
        private const val PREFS = "heart_rate_widget"
        fun publish(context: Context, bpm: Int, timestampMillis: Long) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt("bpm", bpm).putLong("timestamp", timestampMillis).apply()
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, HeartRateWidget::class.java))
                .forEach { updateWidget(context, manager, it) }
        }
        private fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val bpm = prefs.getInt("bpm", 0)
            val timestamp = prefs.getLong("timestamp", 0L)
            val views = RemoteViews(context.packageName, R.layout.heart_rate_widget)
            val options = manager.getAppWidgetOptions(id)
            val compact = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) < 120
            views.setInt(
                R.id.heart_rate_widget,
                "setOrientation",
                if (compact) android.widget.LinearLayout.VERTICAL else android.widget.LinearLayout.HORIZONTAL
            )
            views.setInt(
                R.id.heart_rate_widget,
                "setGravity",
                if (compact) android.view.Gravity.CENTER else android.view.Gravity.CENTER_VERTICAL
            )
            val density = context.resources.displayMetrics.density
            val outerPadding = ((if (compact) 6 else 16) * density).toInt()
            views.setViewPadding(R.id.heart_rate_widget, outerPadding, outerPadding, outerPadding, outerPadding)
            views.setViewLayoutMargin(
                R.id.heart_rate_content,
                RemoteViews.MARGIN_START,
                if (compact) 0f else 14f,
                android.util.TypedValue.COMPLEX_UNIT_DIP
            )
            views.setViewVisibility(R.id.heart_rate_title, if (compact) android.view.View.GONE else android.view.View.VISIBLE)
            views.setViewVisibility(R.id.heart_rate_unit, if (compact) android.view.View.GONE else android.view.View.VISIBLE)
            views.setViewVisibility(R.id.heart_rate_updated, if (compact) android.view.View.GONE else android.view.View.VISIBLE)
            views.setTextViewTextSize(R.id.heart_rate_value, 0, if (compact) 20f else 32f)
            views.setTextViewText(R.id.heart_rate_value, if (bpm > 0) bpm.toString() else "--")
            views.setTextViewText(R.id.heart_rate_updated, if (timestamp > 0L)
                context.getString(R.string.heart_rate_widget_updated, android.text.format.DateFormat.getTimeFormat(context).format(timestamp))
            else context.getString(R.string.heart_rate_widget_waiting))
            views.setOnClickPendingIntent(R.id.heart_rate_widget, PendingIntent.getActivity(
                context, id, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(id, views)
        }
    }
}
