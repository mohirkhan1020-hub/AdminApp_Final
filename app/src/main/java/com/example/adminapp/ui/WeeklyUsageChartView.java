package com.example.adminapp.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class WeeklyUsageChartView extends View {

    private final String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private float[] hours = {2.5f, 3.2f, 4.1f, 3.8f, 5.3f, 6.0f, 4.5f};

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WeeklyUsageChartView(Context context) {
        super(context);
        init();
    }

    public WeeklyUsageChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setColor(Color.parseColor("#4F46E5"));
        axisPaint.setColor(Color.parseColor("#CBD5E1"));
        axisPaint.setStrokeWidth(2f);
        labelPaint.setColor(Color.parseColor("#334155"));
        labelPaint.setTextSize(26f);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setWeeklyHours(float[] newHours) {
        if (newHours != null && newHours.length == 7) {
            this.hours = newHours;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#FFFFFF"));
        int w = getWidth();
        int h = getHeight();
        int bottomMargin = 44;
        int topMargin = 24;
        int chartH = Math.max(40, h - bottomMargin - topMargin);

        canvas.drawLine(20f, h - bottomMargin, w - 20f, h - bottomMargin, axisPaint);

        float maxVal = 1f;
        for (float v : hours) if (v > maxVal) maxVal = v;

        float slotW = (w - 40f) / 7f;
        float barW = Math.max(18f, slotW * 0.52f);

        for (int i = 0; i < 7; i++) {
            float ratio = Math.min(1f, Math.max(0.05f, hours[i] / maxVal));
            float bh = ratio * chartH;
            float left = 20f + i * slotW + (slotW - barW) / 2f;
            float top = (h - bottomMargin) - bh;
            canvas.drawRect(left, top, left + barW, h - bottomMargin, barPaint);
            canvas.drawText(days[i], left + barW / 2f, h - 12f, labelPaint);
        }
    }
}
