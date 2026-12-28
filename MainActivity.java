package com.saeed.androidsecurity;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.Manifest;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root, results;
    private TextView status;
    private final Set<String> risky = new HashSet<>(Arrays.asList(
        "android.permission.READ_SMS", "android.permission.RECEIVE_SMS",
        "android.permission.SEND_SMS", "android.permission.READ_CALL_LOG",
        "android.permission.WRITE_CALL_LOG", "android.permission.RECORD_AUDIO",
        "android.permission.CAMERA", "android.permission.READ_CONTACTS",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.READ_PHONE_STATE"
    ));

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(0xFF17233A);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.RIGHT);
        t.setPadding(8, 12, 8, 12);
        return t;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24); root.setBackgroundColor(0xFFF3F6FB);
        scroll.addView(root); setContentView(scroll);

        TextView title = text("🛡️ Saeed Android Security", 25, true);
        title.setGravity(Gravity.CENTER); title.setTextColor(0xFF123B70);
        root.addView(title);
        TextView sub = text("مرکز بررسی امنیت گوشی • اندروید ۱۶ به بالا", 15, false);
        sub.setGravity(Gravity.CENTER); root.addView(sub);

        status = text("وضعیت: هنوز اسکن انجام نشده است", 17, true);
        status.setBackgroundColor(0xFFFFFFFF); root.addView(status);

        Button scan = new Button(this); scan.setText("شروع اسکن برنامه‌های نصب‌شده");
        root.addView(scan); scan.setOnClickListener(v -> scanApps());

        Button messaging = new Button(this); messaging.setText("بررسی امنیت تلگرام و ایتا");
        root.addView(messaging); messaging.setOnClickListener(v -> checkMessengers());

        results = new LinearLayout(this); results.setOrientation(LinearLayout.VERTICAL);
        root.addView(results);

        TextView note = text("توجه: این نسخه تحلیل اولیه مجوزها و اطلاعات قابل‌مشاهده برنامه‌ها را انجام می‌دهد؛ اسکن فایل‌های خصوصی برنامه‌ها، تشخیص قطعی هک یا بدافزار و بررسی نشست‌های حساب‌ها از طریق API عمومی اندروید ممکن نیست.", 13, false);
        note.setBackgroundColor(0xFFE7EEF8); root.addView(note);
    }

    private void scanApps() {
        results.removeAllViews();
        PackageManager pm = getPackageManager();
        List<PackageInfo> packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
        int flagged = 0;
        for (PackageInfo p : packages) {
            if (p.applicationInfo == null) continue;
            boolean system = (p.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            List<String> found = new ArrayList<>();
            if (p.requestedPermissions != null) {
                for (String perm : p.requestedPermissions) if (risky.contains(perm)) found.add(perm);
            }
            if (!system || !found.isEmpty()) {
                String label;
                try { label = pm.getApplicationLabel(p.applicationInfo).toString(); }
                catch (Exception e) { label = p.packageName; }
                TextView item = text((found.isEmpty() ? "✓ " : "⚠ ") + label +
                    "\n" + p.packageName +
                    (found.isEmpty() ? "\nمجوز پرخطرِ فهرست‌شده‌ای درخواست نکرده است." :
                    "\nمجوزهای نیازمند بررسی: " + found.size() + "\n" + String.join("\n", found)), 13, false);
                item.setBackgroundColor(found.isEmpty() ? 0xFFFFFFFF : 0xFFFFF1D9);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.setMargins(0, 8, 0, 8); results.addView(item, lp);
                if (!found.isEmpty()) flagged++;
            }
        }
        status.setText("اسکن اولیه تمام شد • " + packages.size() + " برنامه بررسی شد • " +
            flagged + " برنامه دارای مجوزهای نیازمند بازبینی");
    }

    private void checkMessengers() {
        results.removeAllViews();
        checkPackage("تلگرام", new String[]{"org.telegram.messenger", "org.telegram.messenger.web"});
        checkPackage("ایتا", new String[]{"ir.eitaa.messenger", "ir.eitaa.eitaa"});
        TextView disclaimer = text("این بررسی فقط وجود بسته و مجوزهای اعلام‌شده در مانیفست را می‌سنجد؛ به پیام‌ها، نشست‌ها یا وضعیت ورود حساب دسترسی ندارد.", 13, false);
        disclaimer.setBackgroundColor(0xFFE7EEF8); results.addView(disclaimer);
    }

    private void checkPackage(String label, String[] candidates) {
        PackageManager pm = getPackageManager();
        for (String pkg : candidates) {
            try {
                PackageInfo info = pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS);
                String perms = info.requestedPermissions == null ? "اطلاعات مجوز موجود نیست" :
                    String.join("\n", info.requestedPermissions);
                TextView t = text("✓ " + label + " نصب است\nنسخه: " +
                    (info.versionName == null ? "نامشخص" : info.versionName) +
                    "\nشناسه: " + pkg + "\nمجوزهای اعلام‌شده:\n" + perms, 13, false);
                t.setBackgroundColor(0xFFFFFFFF); results.addView(t);
                return;
            } catch (PackageManager.NameNotFoundException ignored) {}
        }
        TextView t = text("! " + label + " پیدا نشد یا شناسه بسته آن متفاوت است.", 14, true);
        t.setBackgroundColor(0xFFFFF1D9); results.addView(t);
    }
}
