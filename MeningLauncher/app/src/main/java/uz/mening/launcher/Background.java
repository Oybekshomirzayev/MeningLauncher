package uz.mening.launcher;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** Sekin qimirlab turadigan rangli orqa fon. */
public class Background extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] colors = {0xFF7B2FF7, 0xFFFF7A18, 0xFF0FB5BA};

    public Background(Context c) { super(c); }

    @Override protected void onDraw(Canvas canvas) {
        canvas.drawColor(0xFF0B0714);
        float w = getWidth(), h = getHeight();
        double t = SystemClock.uptimeMillis() / 4000.0;
        for (int i = 0; i < colors.length; i++) {
            float x = w * (0.5f + 0.4f * (float) Math.sin(t + i * 2.1));
            float y = h * (0.2f + 0.3f * i + 0.1f * (float) Math.cos(t * 0.8 + i));
            paint.setShader(new RadialGradient(x, y, w * 0.9f,
                    colors[i] & 0xAAFFFFFF, colors[i] & 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        }
        postInvalidateDelayed(32);
    }
}
