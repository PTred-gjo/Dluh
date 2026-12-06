package cz.ptred.dluh;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Po restartu telefonu / aktualizaci aplikace obnoví widget i notifikaci. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        DebtWidget.updateAll(c);
        Notifs.sync(c);
    }
}
