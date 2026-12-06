package cz.ptred.dluh;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

/** Trvalá notifikace: když ji smažeš, deleteIntent ji okamžitě vrátí zpět. */
final class Notifs {

    static final String CHANNEL = "dluh_pin";
    static final int ID = 1;

    private Notifs() {}

    static void ensureChannel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm.getNotificationChannel(CHANNEL) != null) return;
        NotificationChannel ch = new NotificationChannel(
                CHANNEL, c.getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription(c.getString(R.string.channel_desc));
        ch.setSound(null, null);          // žádný zvuk = žádný spam
        ch.enableVibration(false);
        ch.setShowBadge(false);
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);
    }

    static Notification build(Context c) {
        ensureChannel(c);
        Store s = new Store(c);
        String amount = s.display();
        String label = s.label().trim();

        Intent openI = new Intent(c, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent open = PendingIntent.getActivity(c, 0, openI,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        PendingIntent revive = PendingIntent.getBroadcast(c, 1,
                new Intent(c, ReviveReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        RemoteViews small = new RemoteViews(c.getPackageName(), R.layout.notif);
        small.setTextViewText(R.id.n_amount, amount);
        small.setTextColor(R.id.n_amount, s.color());
        small.setTextViewText(R.id.n_label, label);
        small.setViewVisibility(R.id.n_label, label.isEmpty() ? View.GONE : View.VISIBLE);

        Notification.Builder b = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(amount)
                .setContentText(label)
                .setCustomContentView(small)
                .setCustomBigContentView(small)
                .setStyle(new Notification.DecoratedCustomViewStyle())
                .setColor(s.color())
                .setOngoing(true)
                .setAutoCancel(false)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(open)
                .setDeleteIntent(revive);

        if (Build.VERSION.SDK_INT >= 31) {
            b.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }
        Notification n = b.build();
        n.flags |= Notification.FLAG_NO_CLEAR | Notification.FLAG_ONGOING_EVENT;
        return n;
    }

    /** Okamžitě (znovu) vyvěsí notifikaci. */
    static void post(Context c) {
        try {
            c.getSystemService(NotificationManager.class).notify(ID, build(c));
        } catch (SecurityException ignored) {
            // chybí povolení notifikací
        }
    }

    static void cancel(Context c) {
        c.getSystemService(NotificationManager.class).cancel(ID);
    }

    /** Zapne/vypne službu podle nastavení a obnoví obsah notifikace. */
    static void sync(Context c) {
        Store s = new Store(c);
        Intent svc = new Intent(c, PinService.class);
        if (!s.notifOn()) {
            c.stopService(svc);
            cancel(c);
            return;
        }
        post(c);
        try {
            c.startForegroundService(svc);
        } catch (Exception ignored) {
            // na pozadí to Android 12+ někdy nedovolí – notifikace už je vyvěšená výš
        }
    }
}
