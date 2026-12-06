package cz.ptred.dluh;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

/** Widget na plochu: velké červené číslo, libovolně roztažitelný. */
public class DebtWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        RemoteViews v = views(c);
        for (int id : ids) m.updateAppWidget(id, v);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle opts) {
        m.updateAppWidget(id, views(c));
    }

    static RemoteViews views(Context c) {
        Store s = new Store(c);
        String label = s.label().trim();

        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.w_amount, s.display());
        v.setTextColor(R.id.w_amount, s.color());
        v.setTextViewText(R.id.w_label, label);
        v.setViewVisibility(R.id.w_label,
                s.widgetLabel() && !label.isEmpty() ? View.VISIBLE : View.GONE);
        v.setInt(R.id.w_root, "setBackgroundResource",
                s.widgetBg() ? R.drawable.widget_bg : R.drawable.widget_bg_none);

        PendingIntent open = PendingIntent.getActivity(c, 2,
                new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.w_root, open);
        return v;
    }

    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, DebtWidget.class));
        if (ids != null && ids.length > 0) m.updateAppWidget(ids, views(c));
    }
}
