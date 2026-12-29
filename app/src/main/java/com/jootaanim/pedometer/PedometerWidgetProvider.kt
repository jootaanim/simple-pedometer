package com.jootaanim.pedometer

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * 홈 화면 위젯(4×1) — 오늘 걸음 수·달성률·목표 막대를 보여 주고, 누르면 앱을 연다.
 * 걸음이 늘 때마다(서비스·Activity)와 날짜가 바뀔 때 [updateAll] 로 갱신한다.
 */
class PedometerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    override fun onEnabled(context: Context) {
        updateAll(context)
    }

    data class Content(val stepsText: String, val goalText: String, val percent: Int)

    companion object {
        fun contentFor(context: Context, steps: Long, goal: Int): Content {
            val stepsText = PedometerMath.formatNumber(steps)
            val goalText = if (PedometerMath.goalReached(steps, goal)) {
                context.getString(R.string.widget_goal_reached, PedometerMath.formatNumber(goal.toLong()))
            } else {
                context.getString(
                    R.string.widget_goal_summary,
                    PedometerMath.formatNumber(goal.toLong()),
                    PedometerMath.goalPercent(steps, goal),
                )
            }
            val percent = PedometerMath.goalPercent(steps, goal).coerceIn(0, 100)
            return Content(stepsText, goalText, percent)
        }

        fun updateAll(context: Context) {
            try {
                val mgr = AppWidgetManager.getInstance(context) ?: return
                val ids = mgr.getAppWidgetIds(ComponentName(context, PedometerWidgetProvider::class.java))
                for (id in ids) updateWidget(context, mgr, id)
            } catch (_: Throwable) {
            }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            try {
                val store = StepStore(context)
                val steps = store.todaySteps()
                val content = contentFor(context, steps, store.goal)
                val rv = RemoteViews(context.packageName, R.layout.widget_pedometer)
                rv.setTextViewText(R.id.widget_steps, content.stepsText)
                rv.setTextViewText(R.id.widget_goal, content.goalText)
                rv.setProgressBar(R.id.widget_progress, 100, content.percent, false)
                val pi = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                rv.setOnClickPendingIntent(R.id.widget_root, pi)
                mgr.updateAppWidget(widgetId, rv)
            } catch (_: Throwable) {
            }
        }
    }
}
