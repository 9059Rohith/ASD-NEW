package com.team96.speakeasy

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import java.time.ZonedDateTime

class Reminder: BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        if(!c.getSharedPreferences("garden",0).getBoolean("reminders",false)) return
        if(Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val n = c.getSystemService(NotificationManager::class.java)
        n.createNotificationChannel(NotificationChannel("garden","Practice reminders",NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(c,0,Intent(c,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
        n.notify(71,Notification.Builder(c,"garden").setContentTitle("VaakMitra")
            .setContentText("Ready for a little Tamil practice?").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true).setContentIntent(open).build())
        schedule(c,true)
    }
    companion object {
        fun schedule(c:Context,on:Boolean) {
            val a = c.getSystemService(AlarmManager::class.java)
            val p = PendingIntent.getBroadcast(c,71,Intent(c,Reminder::class.java),PendingIntent.FLAG_IMMUTABLE)
            a.cancel(p)
            if(on) {
                val now = ZonedDateTime.now()
                val time = now.withHour(17).withMinute(0).withSecond(0)
                a.set(AlarmManager.RTC_WAKEUP, (if(time>now) time else time.plusDays(1)).toInstant().toEpochMilli(),p)
            } else c.getSystemService(NotificationManager::class.java).cancel(71)
        }
    }
}
