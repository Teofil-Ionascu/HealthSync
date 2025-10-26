package com.example.healthapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class SoundBarVisualizerView extends View {
    private final int[] barHeights = new int[20]; // 20 bars
    private final Paint paint = new Paint();

    public SoundBarVisualizerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setColor(0xFF6b8061); // Dark green
    }

    public void updateVisualizer(int amplitude) {
        int maxHeight = getHeight();
        float boostFactor = 0.08f; // Increase to make bars higher

        // Ensure a minimum height, even if quiet
        int base = (int) (maxHeight * 0.05); // 20% base height

        // Amplify more aggressively for visible bars
        int boosted = (int) (amplitude * boostFactor);

        for (int i = 0; i < barHeights.length; i++) {
            int randomHeight = (int) (Math.random() * boosted);
            barHeights[i] = Math.min(base + randomHeight, maxHeight);
        }

        invalidate(); // Redraw the view
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int barWidth = getWidth() / barHeights.length;

        for (int i = 0; i < barHeights.length; i++) {
            int left = i * barWidth;
            int top = getHeight() - barHeights[i];
            canvas.drawRect(left, top, left + barWidth - 4, getHeight(), paint);
        }
    }
}
