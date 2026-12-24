package com.hieuhlqb.hieunav;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Compact, non-interactive HUD to layer above the Google Android Auto map view. */
public final class TrafficOverlayView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private TrafficOverlayState state = TrafficOverlayState.empty();

    public TrafficOverlayView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
    }

    public void setTrafficState(TrafficOverlayState next) {
        state = next == null ? TrafficOverlayState.empty() : next;
        postInvalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        final float d = getResources().getDisplayMetrics().density;
        final float pad = 12f * d;
        final float left = pad;
        float top = pad;
        final float width = Math.max(0f, Math.min(getWidth() - 2f * pad, 220f * d));
        final float height = 76f * d;

        roundRect(canvas, left, top, left + width, top + height,
                Color.argb(225, 16, 24, 32), 14f * d);

        paint.setColor(Color.WHITE);
        paint.setTextSize(27f * d);
        paint.setFakeBoldText(true);
        canvas.drawText(String.format(Locale.getDefault(), "%.0f", state.currentSpeedKmh),
                left + 13f * d, top + 34f * d, paint);

        paint.setTextSize(11f * d);
        paint.setFakeBoldText(false);
        paint.setColor(Color.rgb(205, 216, 226));
        canvas.drawText("km/h", left + 66f * d, top + 33f * d, paint);

        paint.setTextSize(12f * d);
        paint.setFakeBoldText(true);
        paint.setColor(state.isOverSpeedLimit()
                ? Color.rgb(255, 95, 86) : Color.rgb(130, 220, 160));
        canvas.drawText(state.speedLimitKmh > 0
                ? "TỐI ĐA " + state.speedLimitKmh : "CHƯA CÓ GIỚI HẠN",
                left + 13f * d, top + 59f * d, paint);

        top += height + 8f * d;
        List<String> warnings = new ArrayList<>();
        if (state.noStopping) warnings.add("CẤM DỪNG");
        if (state.noParking) warnings.add("CẤM ĐỖ");
        if (state.noLeftTurn) warnings.add("CẤM RẼ TRÁI");
        if (state.noRightTurn) warnings.add("CẤM RẼ PHẢI");
        if (state.noUTurn) warnings.add("CẤM QUAY ĐẦU");
        if (state.speedCameraAhead) warnings.add(state.cameraDistanceMeters >= 0
                ? "CAMERA • " + state.cameraDistanceMeters + " m" : "CAMERA PHÍA TRƯỚC");

        for (String warning : warnings) {
            float h = 30f * d;
            roundRect(canvas, left, top, left + width, top + h,
                    Color.argb(230, 150, 35, 30), 9f * d);
            paint.setColor(Color.WHITE);
            paint.setTextSize(12f * d);
            paint.setFakeBoldText(true);
            canvas.drawText(warning, left + 10f * d, top + 20f * d, paint);
            top += h + 5f * d;
        }

        paint.setFakeBoldText(false);
        paint.setTextSize(9f * d);
        paint.setColor(Color.argb(210, 235, 240, 245));
        canvas.drawText("Nguồn: " + state.source, left,
                Math.min(getHeight() - pad, top + 12f * d), paint);
    }

    private void roundRect(Canvas canvas, float l, float t, float r, float b,
            int color, float radius) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(new RectF(l, t, r, b), radius, radius, paint);
    }
}
