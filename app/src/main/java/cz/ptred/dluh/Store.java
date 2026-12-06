package cz.ptred.dluh;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Veškerá data a nastavení aplikace (SharedPreferences). */
final class Store {

    static final String DEF_LABEL = "Dluh";
    static final String DEF_CURRENCY = "Kč";
    static final String DEF_COLOR = "#E53935";

    private final SharedPreferences p;

    Store(Context c) {
        p = c.getApplicationContext().getSharedPreferences("dluh", Context.MODE_PRIVATE);
    }

    // ---- hodnota dluhu ----
    String raw() { return p.getString("value", "0"); }

    void setValue(BigDecimal v) {
        if (v.signum() < 0) v = v.negate();
        p.edit().putString("value", v.stripTrailingZeros().toPlainString()).commit();
    }

    BigDecimal value() {
        BigDecimal v = parse(raw());
        return v == null ? BigDecimal.ZERO : v.abs();
    }

    // ---- nastavení ----
    String label() { return p.getString("label", DEF_LABEL); }
    String currency() { return p.getString("currency", DEF_CURRENCY); }
    String colorHex() { return p.getString("color", DEF_COLOR); }
    boolean notifOn() { return p.getBoolean("notif", true); }
    boolean widgetLabel() { return p.getBoolean("wlabel", true); }
    boolean widgetBg() { return p.getBoolean("wbg", true); }

    void saveSettings(String label, String currency, String color,
                      boolean notif, boolean wlabel, boolean wbg) {
        p.edit()
                .putString("label", label)
                .putString("currency", currency)
                .putString("color", color)
                .putBoolean("notif", notif)
                .putBoolean("wlabel", wlabel)
                .putBoolean("wbg", wbg)
                .commit();
    }

    int color() {
        Integer c = parseColor(colorHex());
        return c == null ? 0xFFE53935 : c;
    }

    // ---- formátování ----
    String display() { return format(value()); }

    /** "−12 345,5 Kč" (u nuly bez mínusu). */
    String format(BigDecimal v) {
        v = v.abs();
        DecimalFormat f = new DecimalFormat("#,##0.##",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("cs-CZ")));
        String s = (v.signum() == 0 ? "" : "−") + f.format(v);
        String cur = currency().trim();
        return cur.isEmpty() ? s : s + " " + cur;
    }

    // ---- pomocné ----
    static BigDecimal parse(String s) {
        if (s == null) return null;
        String t = s.replace(" ", "")
                .replace(" ", "")
                .replace(" ", "")
                .replace(',', '.')
                .replace('−', '-')
                .trim();
        if (t.isEmpty()) return null;
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Integer parseColor(String hex) {
        if (hex == null) return null;
        String h = hex.trim();
        if (!h.startsWith("#")) h = "#" + h;
        try {
            return Color.parseColor(h);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
