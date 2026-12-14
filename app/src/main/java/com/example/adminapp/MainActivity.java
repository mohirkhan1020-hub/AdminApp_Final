package com.example.adminapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_ADMIN = "admin_smart_prefs";
    private static final String KEY_LAST_GMAIL = "last_linked_gmail";

    private EditText etTargetGmail;
    private Button btnConnect, btnLock, btnUnlock, btnSync;
    private Button tabGallery, tabCalls, tabSms, tabWhatsApp, tabYtDevice;
    private TextView tvBanner, tvOnline, tvLockInfo, tvFeedOut;
    private LinearLayout layoutGmailAccountsList;

    private AdminFirebaseController controller;
    private DataSnapshot latestSnapshot;
    private final List<AdminFirebaseController.LinkedChildAccount> allAccounts = new ArrayList<>();
    private String currentDeviceId = "";
    private int activeTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_smart);

        controller = new AdminFirebaseController();
        bindViews();
        setupActions();

        SharedPreferences sp = getSharedPreferences(PREFS_ADMIN, Context.MODE_PRIVATE);
        String saved = sp.getString(KEY_LAST_GMAIL, "");
        if (!TextUtils.isEmpty(saved)) {
            etTargetGmail.setText(saved);
        }

        controller.ensureAuth((ok, msg) -> {
            if (!ok) {
                tvFeedOut.setText("Auth issue: " + msg + "\nEnable Anonymous Sign-In in Firebase Authentication.");
            }
            controller.listenAllChildGmails(new AdminFirebaseController.ChildAccountsListener() {
                @Override
                public void onAccountsLoaded(@NonNull List<AdminFirebaseController.LinkedChildAccount> accounts) {
                    allAccounts.clear();
                    allAccounts.addAll(accounts);
                    renderGmailAccountButtons(etTargetGmail.getText() != null ? etTargetGmail.getText().toString().trim() : "");
                }

                @Override
                public void onPermissionOrDbError(@NonNull String message) {
                    tvFeedOut.setText("Firebase Permission / DB Error:\n" + message
                            + "\n\nFix:\n1. Firebase Console -> Authentication -> Sign-in method -> Enable Anonymous.\n"
                            + "2. Realtime Database -> Rules -> Allow read/write.");
                }
            });

            if (!TextUtils.isEmpty(saved)) {
                connectToTarget(saved, false);
            }
        });
    }

    private String snapStr(@NonNull DataSnapshot parent, @NonNull String key, @NonNull String fallback) {
        Object val = parent.child(key).getValue();
        if (val == null) return fallback;
        String s = String.valueOf(val);
        return TextUtils.isEmpty(s) || "null".equalsIgnoreCase(s) ? fallback : s;
    }

    private void bindViews() {
        etTargetGmail = findViewById(R.id.etTargetGmail);
        btnConnect = findViewById(R.id.btnConnectDevice);
        btnLock = findViewById(R.id.btnStrictLock);
        btnUnlock = findViewById(R.id.btnStrictUnlock);
        btnSync = findViewById(R.id.btnForceSyncAll);

        tabGallery = findViewById(R.id.tabGallery);
        tabCalls = findViewById(R.id.tabCalls);
        tabSms = findViewById(R.id.tabSms);
        tabWhatsApp = findViewById(R.id.tabWhatsApp);
        tabYtDevice = findViewById(R.id.tabYtDevice);

        tvBanner = findViewById(R.id.tvDeviceStatusBanner);
        tvOnline = findViewById(R.id.tvOnlineBadge);
        tvLockInfo = findViewById(R.id.tvLockModeInfo);
        tvFeedOut = findViewById(R.id.tvFeatureFeedOutput);

        layoutGmailAccountsList = findViewById(R.id.layoutGmailAccountsList);
    }

    private void setupActions() {
        etTargetGmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderGmailAccountButtons(s != null ? s.toString().trim() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnConnect.setOnClickListener(v -> {
            String input = etTargetGmail.getText() != null ? etTargetGmail.getText().toString().trim() : "";
            if (TextUtils.isEmpty(input)) {
                Toast.makeText(this, "Enter Child Gmail first", Toast.LENGTH_SHORT).show();
                return;
            }
            getSharedPreferences(PREFS_ADMIN, Context.MODE_PRIVATE).edit().putString(KEY_LAST_GMAIL, input).apply();
            connectToTarget(input, true);
        });

        btnLock.setOnClickListener(v -> controller.setStrictLock(
                currentDeviceId,
                true,
                "Locked by Admin. Unlock from Admin App first.",
                (ok, msg) -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        ));

        btnUnlock.setOnClickListener(v -> controller.setStrictLock(
                currentDeviceId,
                false,
                "Admin unlocked.",
                (ok, msg) -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        ));

        btnSync.setOnClickListener(v -> controller.triggerForceSync(
                currentDeviceId,
                (ok, msg) -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        ));

        tabGallery.setOnClickListener(v -> selectTab(0));
        tabCalls.setOnClickListener(v -> selectTab(1));
        tabSms.setOnClickListener(v -> selectTab(2));
        tabWhatsApp.setOnClickListener(v -> selectTab(3));
        tabYtDevice.setOnClickListener(v -> selectTab(4));
    }

    private void renderGmailAccountButtons(@NonNull String filterQuery) {
        if (layoutGmailAccountsList == null) return;
        layoutGmailAccountsList.removeAllViews();

        String q = filterQuery.toLowerCase(Locale.ROOT);
        int shown = 0;

        for (AdminFirebaseController.LinkedChildAccount acc : allAccounts) {
            boolean matches = TextUtils.isEmpty(q)
                    || acc.gmail.toLowerCase(Locale.ROOT).contains(q)
                    || acc.deviceName.toLowerCase(Locale.ROOT).contains(q)
                    || acc.deviceId.toLowerCase(Locale.ROOT).contains(q);
            if (!matches) continue;

            shown++;
            Button itemBtn = new Button(this);
            itemBtn.setAllCaps(false);
            itemBtn.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            itemBtn.setTextColor(Color.WHITE);
            itemBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1E2436")));
            String statusDot = acc.online ? "ONLINE" : "OFFLINE";
            itemBtn.setText(acc.gmail + "  •  " + acc.deviceName + " (" + statusDot + ")");

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 0, 8);
            itemBtn.setLayoutParams(lp);

            final String targetEmail = acc.gmail;
            itemBtn.setOnClickListener(v -> {
                etTargetGmail.setText(targetEmail);
                getSharedPreferences(PREFS_ADMIN, Context.MODE_PRIVATE).edit().putString(KEY_LAST_GMAIL, targetEmail).apply();
                connectToTarget(targetEmail, true);
            });
            layoutGmailAccountsList.addView(itemBtn);
        }

        if (shown == 0) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText("No Child Gmail logged in yet. Sign in with Gmail on ChildApp first.");
            emptyTv.setTextColor(Color.parseColor("#9AA3B8"));
            emptyTv.setTextSize(12sp);
            layoutGmailAccountsList.addView(emptyTv);
        }
    }

    private void selectTab(int idx) {
        activeTab = idx;
        Button[] tabs = {tabGallery, tabCalls, tabSms, tabWhatsApp, tabYtDevice};
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setBackgroundTintList(ColorStateList.valueOf(
                    Color.parseColor(i == idx ? "#FF2E4C" : "#1E2230")
            ));
        }
        renderActiveTab();
    }

    private void connectToTarget(String gmailOrId, boolean showToast) {
        currentDeviceId = AdminFirebaseController.gmailToDeviceId(gmailOrId);
        tvBanner.setText("Connecting to: " + gmailOrId);
        controller.attachDevice(currentDeviceId, new AdminFirebaseController.DeviceSnapshotListener() {
            @Override
            public void onDeviceUpdated(@NonNull DataSnapshot snapshot) {
                latestSnapshot = snapshot;
                updateHeaderFromSnapshot(snapshot);
                renderActiveTab();
                if (showToast) {
                    Toast.makeText(MainActivity.this, "Connected: " + gmailOrId, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(@NonNull String message) {
                tvFeedOut.setText("Firebase Error: " + message);
            }
        });
    }

    private void updateHeaderFromSnapshot(DataSnapshot s) {
        if (!s.exists()) {
            tvBanner.setText("Child Gmail: " + etTargetGmail.getText().toString().trim() + " (Waiting for Child login...)");
            tvOnline.setText("WAITING");
            tvOnline.setTextColor(Color.parseColor("#FACC15"));
            return;
        }
        String devName = snapStr(s, "deviceName", "Child Device");
        String email = snapStr(s, "childEmail", "");
        Boolean online = s.child("online").getValue(Boolean.class);
        boolean isOnline = Boolean.TRUE.equals(online);

        tvBanner.setText((!TextUtils.isEmpty(email) ? email : devName) + " • " + devName);
        tvOnline.setText(isOnline ? "ONLINE" : "OFFLINE");
        tvOnline.setTextColor(Color.parseColor(isOnline ? "#4ADE80" : "#FF5263"));

        boolean locked = false;
        Object lockVal = s.child("adminLock").child("locked").getValue();
        if (lockVal instanceof Boolean) locked = (Boolean) lockVal;
        else if (s.child("locked").getValue() instanceof Boolean) locked = (Boolean) s.child("locked").getValue();

        tvLockInfo.setText(locked
                ? "STRICT LOCK ACTIVE: Child device blocked until Admin unlocks"
                : "ADMIN UNLOCKED: Child must pass phone lock/PIN if enabled");
    }

    private void renderActiveTab() {
        if (latestSnapshot == null || !latestSnapshot.exists()) {
            tvFeedOut.setText("No records found yet. Log in with Gmail on ChildApp and tap Connect.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (activeTab == 0) {
            sb.append("=== GALLERY MEDIA ===\n\n");
            int idx = 0;
            for (DataSnapshot item : latestSnapshot.child("gallery").getChildren()) {
                idx++;
                String name = snapStr(item, "name", "Image");
                String folder = snapStr(item, "folder", "Gallery");
                Long sz = item.child("sizeBytes").getValue(Long.class);
                long kb = sz != null ? sz / 1024L : 0L;
                sb.append(idx).append(". ").append(name).append(" [").append(folder).append("] • ").append(kb).append(" KB\n");
            }
            if (idx == 0) sb.append("No gallery items synced yet.");
        } else if (activeTab == 1) {
            sb.append("=== 3-MONTH CALL LOGS ===\n\n");
            int idx = 0;
            for (DataSnapshot item : latestSnapshot.child("callLogs3Months").getChildren()) {
                idx++;
                String num = snapStr(item, "number", "");
                String cname = snapStr(item, "name", "");
                String type = snapStr(item, "type", "CALL");
                Long durVal = item.child("durationSec").getValue(Long.class);
                long dur = durVal != null ? durVal : 0L;
                sb.append(idx).append(". [").append(type).append("] ")
                        .append(!TextUtils.isEmpty(cname) ? cname + " (" + num + ")" : num)
                        .append(" • ").append(dur).append("s\n");
            }
            if (idx == 0) sb.append("No 3-month call logs synced yet.");
        } else if (activeTab == 2) {
            sb.append("=== 3-MONTH SMS LOGS ===\n\n");
            int idx = 0;
            for (DataSnapshot item : latestSnapshot.child("smsLogs3Months").getChildren()) {
                idx++;
                String addr = snapStr(item, "address", "");
                String box = snapStr(item, "box", "SMS");
                String body = snapStr(item, "body", "");
                sb.append(idx).append(". [").append(box).append("] ").append(addr).append(":\n   ").append(body).append("\n\n");
            }
            if (idx == 0) sb.append("No 3-month SMS logs synced yet.");
        } else if (activeTab == 3) {
            sb.append("=== WHATSAPP & MESSAGE LOGS ===\n\n");
            int idx = 0;
            DataSnapshot waSnap = latestSnapshot.child("whatsappMessages").exists()
                    ? latestSnapshot.child("whatsappMessages")
                    : latestSnapshot.child("messages");
            for (DataSnapshot item : waSnap.getChildren()) {
                idx++;
                String sender = snapStr(item, "sender", "Chat");
                String msg = snapStr(item, "message", "");
                Long tsVal = item.child("timestamp").getValue(Long.class);
                long ts = tsVal != null ? tsVal : 0L;
                String dt = ts > 0 ? DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault()).format(new Date(ts)) : "";
                sb.append(idx).append(". ").append(sender).append(" (").append(dt).append("):\n   ").append(msg).append("\n\n");
            }
            if (idx == 0) sb.append("No post-setup WhatsApp/message logs captured yet.");
        } else {
            sb.append("=== YOUTUBE & DEVICE TELEMETRY ===\n\n");
            Object bat = latestSnapshot.child("batteryPercent").getValue();
            Object net = latestSnapshot.child("networkType").getValue();
            sb.append("Battery: ").append(bat != null ? bat + "%" : "N/A").append(" • Network: ").append(net != null ? net : "N/A").append("\n\n");
            sb.append("Installed Apps Count: ").append(latestSnapshot.child("installedApps").getChildrenCount()).append("\n");
            sb.append("YouTube Logs Count: ").append(latestSnapshot.child("youtubeLogs").getChildrenCount()).append("\n");
        }
        tvFeedOut.setText(sb.toString());
    }

    @Override
    protected void onDestroy() {
        if (controller != null) controller.detachAll();
        super.onDestroy();
    }
}