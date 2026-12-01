package com.iqonli.ezcu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.util.ArrayList;

public final class CopyActivity extends Activity {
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
                ArrayList<String> parts = new ArrayList<>();
                Object text = i.getExtras() == null ? null : i.getExtras().get(Intent.EXTRA_TEXT);
                if (text instanceof Iterable<?>) {
                    for (Object item : (Iterable<?>) text) {
                        if (item instanceof CharSequence) parts.add(item.toString());
                    }
                } else if (text instanceof CharSequence) {
                    parts.add(text.toString());
                }
                // EXTRA_TEXT and ClipData often carry the same payload. Prefer EXTRA_TEXT.
                if (parts.isEmpty()) {
                    ClipData clips = i.getClipData();
                    if (clips != null) for (int n = 0; n < clips.getItemCount(); n++) {
                        ClipData.Item item = clips.getItemAt(n);
                        if (item.getText() != null) parts.add(item.getText().toString());
                        else if (item.getUri() != null) parts.add(item.getUri().toString());
                    }
                }
                value = android.text.TextUtils.join("\n", parts);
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

}
