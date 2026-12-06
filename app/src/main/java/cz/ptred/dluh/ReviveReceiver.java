package cz.ptred.dluh;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Spustí se, když notifikaci smažeš → hned ji vrátí. */
public class ReviveReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (new Store(c).notifOn()) Notifs.sync(c);
    }
}
