package cz.ptred.dluh;

import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

/** Foreground služba – drží notifikaci a proces naživu. */
public class PinService extends Service {

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!new Store(this).notifOn()) {
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(Notifs.ID, Notifs.build(this),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(Notifs.ID, Notifs.build(this));
            }
        } catch (Exception e) {
            Notifs.post(this);
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
