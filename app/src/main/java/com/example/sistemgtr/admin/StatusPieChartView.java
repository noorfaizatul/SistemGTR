package com.example.sistemgtr.admin;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class StatusPieChartView extends View {

    private Paint paint;
    private Paint textPaint;
    private RectF rectF;

    private int baru = 0;
    private int dalamProses = 0;
    private int selesai = 0;
    private int batal = 0;

    private final int[] colors = {
            0xFF2196F3,
            0xFFFFC107,
            0xFF29966B,
            0xFFB7473A
    };

    public StatusPieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTextSize(30f);
        textPaint.setFakeBoldText(true);
        textPaint.setTextAlign(Paint.Align.CENTER);

        rectF = new RectF();
    }

    public void setStatusCounts(
            int baru,
            int dalamProses,
            int selesai,
            int batal) {

        this.baru = baru;
        this.dalamProses = dalamProses;
        this.selesai = selesai;
        this.batal = batal;

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int[] values = {
                baru, dalamProses, selesai, batal
        };

        int total = baru + dalamProses + selesai + batal;

        if (total == 0) {
            paint.setColor(0xFFCCCCCC);

            float radius = Math.min(getWidth(), getHeight()) / 3f;

            canvas.drawCircle(
                    getWidth() / 2f,
                    getHeight() / 2f,
                    radius,
                    paint
            );

            return;
        }

        float size = Math.min(getWidth(), getHeight()) * 0.85f;

        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;

        rectF.set(left, top, left + size, top + size);

        float startAngle = -90f;

        for (int i = 0; i < values.length; i++) {

            if (values[i] > 0) {

                float sweepAngle =
                        (values[i] * 360f) / total;

                paint.setColor(colors[i]);

                canvas.drawArc(
                        rectF,
                        startAngle,
                        sweepAngle,
                        true,
                        paint
                );

                // Kira peratus
                float percentage =
                        (values[i] * 100f) / total;

                String label = String.format(
                        java.util.Locale.getDefault(),
                        "%.0f%%",
                        percentage
                );

                // Tentukan kedudukan teks
                float middleAngle =
                        startAngle + (sweepAngle / 2f);

                double radians = Math.toRadians(middleAngle);

                float radius = size * 0.30f;

                float centerX = getWidth() / 2f;
                float centerY = getHeight() / 2f;

                float textX = centerX +
                        (float) Math.cos(radians) * radius;

                float textY = centerY +
                        (float) Math.sin(radians) * radius;

                // Paparkan peratus
                canvas.drawText(
                        label,
                        textX,
                        textY + 10f,
                        textPaint
                );

                startAngle += sweepAngle;
            }
        }
    }
}
