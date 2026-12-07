package com.xiaoyu.aodquickfix;

import android.Manifest;
import android.app.Activity;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String SETTING_KEY = "aod_display_mode";
    private static final String ADB_COMMAND =
            "adb shell pm grant com.xiaoyu.aodquickfix android.permission.WRITE_SECURE_SETTINGS";

    private TextView permissionValue;
    private TextView currentValue;
    private TextView resultMessage;

    private final int black = Color.rgb(0, 0, 0);
    private final int cardColor = Color.rgb(19, 19, 19);
    private final int secondaryColor = Color.rgb(155, 155, 155);
    private final int green = Color.rgb(67, 209, 122);
    private final int red = Color.rgb(255, 100, 100);
    private final int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureSystemBars();
        setContentView(createContent());
        refreshStatus();
    }

    private void configureSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(black);
        window.setNavigationBarColor(black);
        window.getDecorView().setSystemUiVisibility(0);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
    }

    private View createContent() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(black);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(22), dp(22), dp(28));
        scrollView.addView(page, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView title = text("AOD 设置工具", 25, white, true);
        page.addView(title, matchWrap());
        TextView subtitle = text("一键恢复息屏显示参数", 13, secondaryColor, false);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.topMargin = dp(7);
        page.addView(subtitle, subtitleParams);

        LinearLayout permissionCard = card();
        addSectionTitle(permissionCard, "授权状态");
        LinearLayout permissionRow = new LinearLayout(this);
        permissionRow.setGravity(Gravity.CENTER_VERTICAL);
        permissionRow.setOrientation(LinearLayout.HORIZONTAL);

        permissionValue = text("正在检测…", 15, secondaryColor, true);
        permissionRow.addView(permissionValue, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));
        TextView refreshPermission = text("刷新", 13, green, true);
        refreshPermission.setPadding(dp(12), dp(8), 0, dp(8));
        refreshPermission.setOnClickListener(v -> refreshStatus());
        permissionRow.addView(refreshPermission);
        permissionCard.addView(permissionRow);
        addCard(page, permissionCard);

        LinearLayout adbCard = card();
        addSectionTitle(adbCard, "一次性 ADB 授权命令");
        TextView adbHint = text("复制后，在电脑的 CMD 或 PowerShell 中执行", 12, secondaryColor, false);
        adbCard.addView(adbHint, matchWrap());

        TextView command = text(ADB_COMMAND, 12, white, false);
        command.setTypeface(Typeface.MONOSPACE);
        command.setTextIsSelectable(true);
        command.setPadding(dp(12), dp(13), dp(12), dp(13));
        command.setBackground(roundRect(Color.rgb(8, 8, 8), dp(10), Color.rgb(45, 45, 45), dp(1)));
        LinearLayout.LayoutParams commandParams = matchWrap();
        commandParams.topMargin = dp(13);
        adbCard.addView(command, commandParams);

        TextView copyButton = actionButton("复制 ADB 命令", Color.rgb(42, 42, 42), white);
        LinearLayout.LayoutParams copyParams = matchWrap();
        copyParams.topMargin = dp(12);
        adbCard.addView(copyButton, copyParams);
        copyButton.setOnClickListener(v -> copyAdbCommand());
        addCard(page, adbCard);

        LinearLayout valueCard = card();
        LinearLayout valueHeader = new LinearLayout(this);
        valueHeader.setGravity(Gravity.CENTER_VERTICAL);
        valueHeader.setOrientation(LinearLayout.HORIZONTAL);
        TextView valueTitle = text("当前参数值", 15, white, true);
        valueHeader.addView(valueTitle, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));
        TextView refreshValue = text("刷新数值", 13, green, true);
        refreshValue.setPadding(dp(10), dp(8), 0, dp(8));
        refreshValue.setOnClickListener(v -> refreshStatus());
        valueHeader.addView(refreshValue);
        valueCard.addView(valueHeader);

        TextView keyName = text(SETTING_KEY, 12, secondaryColor, false);
        LinearLayout.LayoutParams keyParams = matchWrap();
        keyParams.topMargin = dp(13);
        valueCard.addView(keyName, keyParams);

        currentValue = text("—", 42, white, true);
        currentValue.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        LinearLayout.LayoutParams currentParams = matchWrap();
        currentParams.topMargin = dp(3);
        valueCard.addView(currentValue, currentParams);

        TextView target = text("目标值：1", 12, secondaryColor, false);
        LinearLayout.LayoutParams targetParams = matchWrap();
        targetParams.topMargin = dp(3);
        valueCard.addView(target, targetParams);
        addCard(page, valueCard);

        TextView applyButton = actionButton("一键设定为 1", green, black);
        applyButton.setTextSize(16);
        applyButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams applyParams = matchWrap();
        applyParams.topMargin = dp(4);
        page.addView(applyButton, applyParams);
        applyButton.setOnClickListener(v -> setAodMode());

        resultMessage = text("写入后会自动重新读取，验证是否成功。", 12, secondaryColor, false);
        resultMessage.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams messageParams = matchWrap();
        messageParams.topMargin = dp(14);
        page.addView(resultMessage, messageParams);

        TextView footer = text("无需后台常驻 · 无网络权限 · 不使用 Shizuku", 11,
                Color.rgb(105, 105, 105), false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = matchWrap();
        footerParams.topMargin = dp(22);
        page.addView(footer, footerParams);

        return scrollView;
    }

    private void refreshStatus() {
        refreshStatus(true);
    }

    private void refreshStatus(boolean updateMessage) {
        boolean granted = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;

        if (permissionValue != null) {
            permissionValue.setText(granted ? "● 已获得系统设置写入权限" : "● 尚未授权");
            permissionValue.setTextColor(granted ? green : red);
        }

        String rawValue = null;
        try {
            rawValue = Settings.Secure.getString(getContentResolver(), SETTING_KEY);
        } catch (SecurityException ignored) {
            // Some vendor ROMs may restrict reading selected secure keys.
        }

        if (currentValue != null) {
            currentValue.setText(rawValue == null || rawValue.trim().isEmpty()
                    ? "未设置" : rawValue.trim());
        }

        if (updateMessage && resultMessage != null) {
            if (!granted) {
                resultMessage.setText("请先完成上方的一次性 ADB 授权。");
                resultMessage.setTextColor(secondaryColor);
            } else if ("1".equals(rawValue)) {
                resultMessage.setText("当前已经是目标值 1。");
                resultMessage.setTextColor(green);
            } else {
                resultMessage.setText("点击下方按钮即可将参数修改为 1。");
                resultMessage.setTextColor(secondaryColor);
            }
        }
    }

    private void setAodMode() {
        boolean granted = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;

        if (!granted) {
            if (resultMessage != null) {
                resultMessage.setText("尚未授权。请复制 ADB 命令，在电脑上执行后再回来刷新。");
                resultMessage.setTextColor(red);
            }
            Toast.makeText(this, "请先完成一次性 ADB 授权", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            boolean writeResult = Settings.Secure.putInt(getContentResolver(), SETTING_KEY, 1);
            String actual = Settings.Secure.getString(getContentResolver(), SETTING_KEY);

            if ("1".equals(actual)) {
                resultMessage.setText("设置成功，已验证当前数值为 1。");
                resultMessage.setTextColor(green);
                Toast.makeText(this, "AOD 参数已设为 1", Toast.LENGTH_SHORT).show();
            } else {
                resultMessage.setText("写入未能验证成功（返回：" + actual + "，写入状态：" + writeResult + "）。");
                resultMessage.setTextColor(red);
                Toast.makeText(this, "系统未确认写入，请检查 ROM 是否允许修改此项", Toast.LENGTH_LONG).show();
            }
            currentValue.setText(actual == null ? "未设置" : actual);
        } catch (SecurityException e) {
            resultMessage.setText("权限不足：请重新检查 ADB 授权状态。");
            resultMessage.setTextColor(red);
            Toast.makeText(this, "没有 WRITE_SECURE_SETTINGS 权限", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            resultMessage.setText("修改失败：" + e.getClass().getSimpleName());
            resultMessage.setTextColor(red);
        }

        refreshStatus(false);
    }

    private void copyAdbCommand() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("AOD ADB grant command", ADB_COMMAND));
            Toast.makeText(this, "ADB 命令已复制", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "无法访问剪贴板", Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(17), dp(16), dp(17), dp(16));
        layout.setBackground(roundRect(cardColor, dp(15), Color.rgb(35, 35, 35), dp(1)));
        return layout;
    }

    private void addCard(LinearLayout parent, View child) {
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(17);
        parent.addView(child, params);
    }

    private void addSectionTitle(LinearLayout parent, String label) {
        TextView title = text(label, 14, white, true);
        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(12);
        parent.addView(title, params);
    }

    private TextView actionButton(String label, int backgroundColor, int textColor) {
        TextView button = text(label, 14, textColor, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(14), dp(14), dp(14), dp(14));
        button.setBackground(roundRect(backgroundColor, dp(12), backgroundColor, 0));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable roundRect(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) drawable.setStroke(strokeWidth, strokeColor);
        return drawable;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }
}
