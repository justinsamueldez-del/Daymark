package com.daymark.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class AttendanceWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_MARK) {
            AttendanceStore.set(context, AttendanceStore.today(), "PRESENT")
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, AttendanceWidget::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }
    }

    companion object {
        const val ACTION_MARK = "com.daymark.app.MARK_PRESENT"

        fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.daymark_widget)
            val status = AttendanceStore.get(context, AttendanceStore.today())
            views.setTextViewText(
                R.id.widget_status,
                if (status == "PRESENT") "You're marked present ✓" else "Not marked today"
            )
            views.setTextViewText(
                R.id.widget_mark,
                if (status == "PRESENT") "PRESENT ✓" else "MARK PRESENT"
            )
            val markIntent = Intent(context, AttendanceWidget::class.java).apply { action = ACTION_MARK }
            val markPending = PendingIntent.getBroadcast(
                context, 100, markIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_mark, markPending)

            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context, 101, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_status, openPending)
            manager.updateAppWidget(id, views)
        }
    }
}
