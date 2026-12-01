package com.iqonli.ezcu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import android.text.TextUtils;
import java.util.LinkedHashSet;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public final class CopyActivity extends Activity {
    private static final Pattern URL = Pattern.compile("(?:https?://|ftps?://|magnet:|ed2k://|thunder://)[^\\s<>\"\\u0000-\\u001f]+", Pattern.CASE_INSENSITIVE);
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
                LinkedHashSet<String> texts = new LinkedHashSet<>();
                Object text = i.getExtras() == null ? null : i.getExtras().get(Intent.EXTRA_TEXT);
                if (text instanceof Iterable<?>) for (Object item : (Iterable<?>) text) addText(urls, texts, item);
                else addText(urls, texts, text);
                ClipData clips = i.getClipData();
                if (clips != null) for (int n = 0; n < clips.getItemCount(); n++) {
                    addText(urls, texts, clips.getItemAt(n).getText());
                    add(urls, clips.getItemAt(n).getUri());
                }
                value = TextUtils.join("\n", urls.isEmpty() ? texts : urls);
            }
            if (!value.isEmpty()) {
                getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("URL", value));
                showPreview(value);
            }
        } catch (RuntimeException ignored) {
            // Invalid external intent or unavailable clipboard: do not show success.
        }
        close();
    }

    private void showPreview(String value) {
        int end = value.offsetByCodePoints(0, Math.min(200, value.codePointCount(0, value.length())));
        String preview = value.substring(0, end).replace('\n', ' ').replace('\r', ' ');
        Toast toast = Toast.makeText(this, preview + (end < value.length() ? "…" : ""), Toast.LENGTH_SHORT);
        Handler handler = new Handler(Looper.getMainLooper());
        if (Build.VERSION.SDK_INT >= 30) {
            toast.addCallback(new Toast.Callback() {
                @Override public void onToastShown() {
                    handler.postDelayed(toast::cancel, 1000);
                }
            });
            toast.show();
        } else {
            toast.show();
            handler.postDelayed(toast::cancel, 1000);
        }
    }

    private void close() {
        finish();
        overridePendingTransition(0, 0);
    }

    private static void addText(LinkedHashSet<String> urls, LinkedHashSet<String> texts, Object text) {
        if (text instanceof CharSequence) {
            texts.add(text.toString());
            add(urls, text);
        }
    }

    private static void add(LinkedHashSet<String> urls, Object text) {
        if (text == null) return;
        Matcher m = URL.matcher(text.toString());
        while (m.find()) urls.add(m.group());
    }
}
