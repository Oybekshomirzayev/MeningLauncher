package uz.mening.launcher;

import android.app.*;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.*;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final List<ResolveInfo> apps = new ArrayList<>();
    private Background background;
    private GridView grid;
    private LinearLayout panel;
    private BaseAdapter adapter;
    private SeekBar volume;
    private boolean torch;
    private float startX, startY;

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        background = new Background(this);
        root.addView(background);

        grid = new GridView(this);
        // ustunlar soni ekran kengligiga qarab tanlanadi
        int width = getResources().getConfiguration().screenWidthDp;
        grid.setNumColumns(Math.max(4, width / 90));
        grid.setVerticalSpacing(dp(20));
        grid.setPadding(dp(8), dp(24), dp(8), dp(24));
        grid.setClipToPadding(false);
        adapter = new BaseAdapter() {
            public int getCount() { return apps.size(); }
            public Object getItem(int i) { return apps.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View old, ViewGroup parent) {
                LinearLayout box = new LinearLayout(MainActivity.this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setGravity(Gravity.CENTER);
                ImageView icon = new ImageView(MainActivity.this);
                icon.setImageDrawable(apps.get(i).loadIcon(getPackageManager()));
                box.addView(icon, dp(56), dp(56));
                TextView name = new TextView(MainActivity.this);
                name.setText(apps.get(i).loadLabel(getPackageManager()));
                name.setTextColor(-1);
                name.setTextSize(12);
                name.setSingleLine(true);
                name.setGravity(Gravity.CENTER);
                box.addView(name);
                return box;
            }
        };
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, i, id) -> open(v, apps.get(i)));
        root.addView(grid);

        panel = buildPanel();
        panel.setVisibility(View.GONE);
        root.addView(panel);

        // status va navigatsiya panellari ostida qolmasligi uchun
        root.setOnApplyWindowInsetsListener((v, in) -> {
            int top = in.getSystemWindowInsetTop(), bottom = in.getSystemWindowInsetBottom();
            ((FrameLayout.LayoutParams) grid.getLayoutParams()).setMargins(0, top, 0, bottom);
            panel.setPadding(dp(24), top + dp(24), dp(24), bottom);
            grid.requestLayout();
            return in;
        });
        setContentView(root);
    }

    private void loadApps() {
        Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        apps.clear();
        apps.addAll(getPackageManager().queryIntentActivities(main, 0));
        apps.sort(new ResolveInfo.DisplayNameComparator(getPackageManager()));
        adapter.notifyDataSetChanged();
    }

    private void open(View v, ResolveInfo app) {
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(app.activityInfo.packageName, app.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        background.animate().scaleX(1.35f).scaleY(1.35f).setDuration(350).start();
        grid.animate().scaleX(0.85f).scaleY(0.85f).alpha(0).setDuration(300).start();
        Bundle anim = ActivityOptions.makeScaleUpAnimation(v, 0, 0, v.getWidth(), v.getHeight()).toBundle();
        try { startActivity(i, anim); } catch (Exception e) { toast(); settle(); }
    }

    /** Ilovadan qaytganda fon va ikonkalar joyiga qaytadi. */
    private void settle() {
        background.animate().scaleX(1).scaleY(1).setDuration(500)
                .setInterpolator(new DecelerateInterpolator()).start();
        grid.animate().scaleX(1).scaleY(1).alpha(1).setDuration(450)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    @Override protected void onResume() {
        super.onResume();
        loadApps();
        settle();
    }

    private LinearLayout buildPanel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setBackgroundColor(0xDD000000);
        p.setClickable(true);
        tile(p, "Wi-Fi", () -> go(new Intent(Settings.Panel.ACTION_WIFI)));
        tile(p, "Bluetooth", () -> go(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        tile(p, "Mobil internet", () -> go(new Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)));
        tile(p, "Fonar", this::toggleTorch);
        tile(p, "Kamera", () -> go(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)));
        tile(p, "Yorqinlik", () -> go(new Intent(Settings.ACTION_DISPLAY_SETTINGS)));
        TextView label = new TextView(this);
        label.setText("Ovoz balandligi");
        label.setTextColor(-1);
        p.addView(label);
        AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        volume = new SeekBar(this);
        volume.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (user) audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0);
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        p.addView(volume, -1, dp(48));
        return p;
    }

    private void tile(LinearLayout parent, String text, Runnable action) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(-1);
        t.setTextSize(16);
        t.setGravity(Gravity.CENTER);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0x44FFFFFF);
        shape.setCornerRadius(dp(28));
        t.setBackground(shape);
        t.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(56));
        lp.bottomMargin = dp(10);
        parent.addView(t, lp);
    }

    private void go(Intent i) {
        try { startActivity(i); } catch (Exception e) { toast(); }
    }

    private void toast() { Toast.makeText(this, "Ochib bo‘lmadi", Toast.LENGTH_SHORT).show(); }

    private void toggleTorch() {
        CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
        try {
            for (String id : cm.getCameraIdList()) {
                Boolean flash = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash != null && flash) {
                    cm.setTorchMode(id, !torch);
                    torch = !torch;
                    return;
                }
            }
        } catch (Exception e) { toast(); }
    }

    private void showPanel(boolean show) {
        if (show) {
            AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
            volume.setProgress(audio.getStreamVolume(AudioManager.STREAM_MUSIC));
            panel.setVisibility(View.VISIBLE);
            panel.setTranslationY(-panel.getRootView().getHeight());
            panel.animate().translationY(0).setDuration(300).start();
        } else {
            panel.setVisibility(View.GONE);
        }
    }

    // pastga surish: panel ochiladi, yuqoriga surish: yopiladi
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            startX = e.getX();
            startY = e.getY();
        } else if (e.getAction() == MotionEvent.ACTION_UP) {
            float dx = e.getX() - startX, dy = e.getY() - startY;
            if (Math.abs(dy) > dp(100) && Math.abs(dy) > Math.abs(dx)) {
                boolean open = panel.getVisibility() == View.VISIBLE;
                if (!open && dy > 0 && !grid.canScrollVertically(-1)) showPanel(true);
                else if (open && dy < 0) showPanel(false);
            }
        }
        return super.dispatchTouchEvent(e);
    }

    @Override public void onBackPressed() { showPanel(false); }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        showPanel(false);
    }
}
