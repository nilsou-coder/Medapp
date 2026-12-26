package fr.medapp

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray

/** Rappels hors application. Le texte ne contient que le numéro du blessé, jamais le nom. */
class Rappel : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("rappels", "Rappels", NotificationManager.IMPORTANCE_HIGH))
        val ouvrir = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        nm.notify(i.getIntExtra("n", 0), Notification.Builder(c, "rappels").setSmallIcon(R.drawable.icone)
            .setContentTitle("Medapp").setContentText(i.getStringExtra("t")).setContentIntent(ouvrir).setAutoCancel(true).build())
    }

    companion object {
        private const val MAX = 30

        fun programmer(c: Context, json: String) {
            val am = c.getSystemService(AlarmManager::class.java)
            val l = JSONArray(json)
            for (k in 0 until MAX) {
                val i = Intent(c, Rappel::class.java).putExtra("n", k)
                if (k < l.length()) i.putExtra("t", l.getJSONArray(k).getString(1))
                val p = PendingIntent.getBroadcast(c, k, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                am.cancel(p)
                if (k >= l.length()) continue
                val t = l.getJSONArray(k).getLong(0)
                if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p)
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p)
            }
        }
    }
}
