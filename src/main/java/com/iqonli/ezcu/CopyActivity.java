package com.iqonli.ezcu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.text.TextUtils;
import java.util.LinkedHashSet;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public final class CopyActivity extends Activity {
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\"\\u0000-\\u001f]+", Pattern.CASE_INSENSITIVE);
    private boolean copied;

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused || copied) return;
        copied = true;
        try {
            Intent i = getIntent();
            String value = Intent.ACTION_VIEW.equals(i.getAction()) ? i.getDataString() : null;
            if (Intent.ACTION_PROCESS_TEXT.equals(i.getAction())) {
                CharSequence selected = i.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
                value = selected == null ? "" : selected.toString();
            }
            if (value == null) {
                LinkedHashSet<String> urls = new LinkedHashSet<>();
                Object text = i.getExtras() == null ? null : i.getExtras().get(Intent.EXTRA_TEXT);
                if (text instanceof Iterable<?>) for (Object item : (Iterable<?>) text) add(urls, item);
                else add(urls, text);
                ClipData clips = i.getClipData();
                if (clips != null) for (int n = 0; n < clips.getItemCount(); n++) {
                    add(urls, clips.getItemAt(n).getText());
                    add(urls, clips.getItemAt(n).getUri());
                }
                value = TextUtils.join("\n", urls);
            }
            if (!value.isEmpty()) {
                getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("URL", value));
                showPreview(value);
                return;
            }
        } catch (RuntimeException ignored) {
            // Invalid external intent or unavailable clipboard: do not show success.
        }
        close();
    }

    private void showPreview(String value) {
        FrameLayout root = new FrameLayout(this);
        TextView bubble = new TextView(this);
        int end = value.offsetByCodePoints(0, Math.min(200, value.codePointCount(0, value.length())));
        String preview = value.substring(0, end).replace('\n', ' ').replace('\r', ' ');
        bubble.setText("已复制：" + preview + (end < value.length() ? "…" : ""));
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(14);
        bubble.setMaxLines(2);
        bubble.setEllipsize(TextUtils.TruncateAt.END);
        bubble.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xE6333333);
        background.setCornerRadius(dp(20));
        bubble.setBackground(background);
        FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        layout.setMargins(dp(16), 0, dp(16), dp(64));
        root.addView(bubble, layout);
        setContentView(root);
        bubble.postDelayed(this::close, 1000);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void close() {
        finish();
        overridePendingTransition(0, 0);
    }

    private static void add(LinkedHashSet<String> urls, Object text) {
        if (text == null) return;
        Matcher m = URL.matcher(text.toString());
        while (m.find()) urls.add(m.group());
    }
}
