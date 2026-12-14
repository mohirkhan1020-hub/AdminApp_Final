package com.example.adminapp.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Locale;

public class SafeZoneMapView extends View {

    private double lat = 29.2760;
    private double lng = 47.9585;
    private float safeRadiusMeters = 300f;
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zoneFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zoneStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SafeZoneMapView(Context context) {
        super(context);
        init();
    }

    public SafeZoneMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint.setColor(Color.parseColor("#E5E7EB"));
        gridPaint.setStrokeWidth(1.5f);

        zoneFill.setColor(Color.parseColor("#224F46E5"));
        zoneFill.setStyle(Paint.Style.FILL);

        zoneStroke.setColor(Color.parseColor("#4F46E5"));
        zoneStroke.setStyle(Paint.Style.STROKE);
        zoneStroke.setStrokeWidth(3f);

        pinPaint.setColor(Color.parseColor("#DC2626"));
        pinPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.parseColor("#111827"));
        textPaint.setTextSize(28f);
    }

    public void setLocationAndRadius(double lat, double lng, float radiusMeters) {
        this.lat = lat;
        this.lng = lng;
        this.safeRadiusMeters = Math.max(50f, radiusMeters);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        canvas.drawColor(Color.parseColor("#F8FAFC"));

        int step = 48;
        for (int x = 0; x < w; x += step) {
            canvas.drawLine(x, 0, x, h, gridPaint);
        }
        for (int y = 0; y < h; y += step) {
            canvas.drawLine(0, y, w, y, gridPaint);
        }

        float cx = w / 2f;
        float cy = h / 2f;
        float rPx = Math.min(w, h) * 0.32f;

        canvas.drawCircle(cx, cy, rPx, zoneFill);
        canvas.drawCircle(cx, cy, rPx, zoneStroke);
        canvas.drawCircle(cx, cy, 12f, pinPaint);

        String info = String.format(Locale.US, "Safe Zone: %.0fm  |  %.4f, %.4f", safeRadiusMeters, lat, lng);
        canvas.drawText(info, 16f, 36f, textPaint);
    }
}
