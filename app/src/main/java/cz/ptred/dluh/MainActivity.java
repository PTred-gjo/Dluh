package cz.ptred.dluh;

import android.Manifest;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.math.BigDecimal;

public class MainActivity extends Activity {

    private Store store;
    private TextView preview;
    private EditText value, delta, label, currency, color;
    private Switch swNotif, swWLabel, swWBg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        store = new Store(this);

        preview = findViewById(R.id.preview);
        value = findViewById(R.id.value);
        delta = findViewById(R.id.delta);
        label = findViewById(R.id.set_label);
        currency = findViewById(R.id.set_currency);
        color = findViewById(R.id.set_color);
        swNotif = findViewById(R.id.sw_notif);
        swWLabel = findViewById(R.id.sw_wlabel);
        swWBg = findViewById(R.id.sw_wbg);

        // Hlavní okénko
        value.setSelectAllOnFocus(true);
        value.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) {}
            public void afterTextChanged(Editable e) {
                BigDecimal v = Store.parse(e.toString());
                preview.setText(store.format(v == null ? BigDecimal.ZERO : v));
            }
        });
        value.setOnEditorActionListener((v, actionId, ev) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) { saveValue(); return true; }
            return false;
        });
        findViewById(R.id.btn_save).setOnClickListener(v -> saveValue());

        // Rychlá úprava o částku
        findViewById(R.id.btn_pay).setOnClickListener(v -> adjust(-1));
        findViewById(R.id.btn_add).setOnClickListener(v -> adjust(+1));

        // Nastavení
        findViewById(R.id.btn_settings).setOnClickListener(v -> saveSettings());
        findViewById(R.id.btn_pin).setOnClickListener(v -> pinWidget());
        findViewById(R.id.btn_battery).setOnClickListener(v -> askBattery());
        findViewById(R.id.btn_notif_settings).setOnClickListener(v -> openNotifSettings());

        fillSettings();
        showStored();

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        refreshOutputs();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        refreshOutputs();
    }

    @Override
    protected void onResume() {
        super.onResume();
        value.requestFocus();
    }

    // ---------- logika ----------

    private void saveValue() {
        BigDecimal v = Store.parse(value.getText().toString());
        if (v == null) { toast(getString(R.string.err_number)); return; }
        store.setValue(v);
        showStored();
        refreshOutputs();
        hideKeyboard();
        toast(getString(R.string.saved));
    }

    private void adjust(int sign) {
        BigDecimal d = Store.parse(delta.getText().toString());
        if (d == null || d.signum() == 0) { toast(getString(R.string.err_number)); return; }
        BigDecimal n = store.value().add(d.abs().multiply(BigDecimal.valueOf(sign)));
        if (n.signum() < 0) n = BigDecimal.ZERO; // přeplatek = dluh 0
        store.setValue(n);
        delta.setText("");
        showStored();
        refreshOutputs();
        hideKeyboard();
        toast(getString(R.string.saved));
    }

    private void fillSettings() {
        label.setText(store.label());
        currency.setText(store.currency());
        color.setText(store.colorHex());
        swNotif.setChecked(store.notifOn());
        swWLabel.setChecked(store.widgetLabel());
        swWBg.setChecked(store.widgetBg());
    }

    private void saveSettings() {
        String hex = color.getText().toString().trim();
        if (hex.isEmpty()) hex = Store.DEF_COLOR;
        if (!hex.startsWith("#")) hex = "#" + hex;
        if (Store.parseColor(hex) == null) { toast(getString(R.string.err_color)); return; }
        store.saveSettings(
                label.getText().toString(),
                currency.getText().toString(),
                hex,
                swNotif.isChecked(),
                swWLabel.isChecked(),
                swWBg.isChecked());
        color.setText(hex);
        showStored();
        refreshOutputs();
        hideKeyboard();
        toast(getString(R.string.saved));
    }

    private void showStored() {
        preview.setTextColor(store.color());
        preview.setText(store.display());
        value.setText(store.value().stripTrailingZeros().toPlainString());
        value.setTextColor(store.color());
    }

    private void refreshOutputs() {
        DebtWidget.updateAll(this);
        Notifs.sync(this);
    }

    private void pinWidget() {
        AppWidgetManager m = getSystemService(AppWidgetManager.class);
        if (m != null && m.isRequestPinAppWidgetSupported()) {
            m.requestPinAppWidget(new ComponentName(this, DebtWidget.class), null, null);
        } else {
            toast(getString(R.string.pin_manual));
        }
    }

    private void askBattery() {
        PowerManager pm = getSystemService(PowerManager.class);
        if (pm != null && pm.isIgnoringBatteryOptimizations(getPackageName())) {
            toast(getString(R.string.battery_ok));
            return;
        }
        try {
            startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        }
    }

    private void openNotifSettings() {
        Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        startActivity(i);
    }

    private void hideKeyboard() {
        View f = getCurrentFocus();
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (f != null && imm != null) imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
