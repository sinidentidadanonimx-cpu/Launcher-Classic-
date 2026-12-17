package com.tu.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.widget.ImageView;

public class RoundedIconView extends ImageView {
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF iconBounds = new RectF();
    private final float cornerRadius;

    public RoundedIconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        cornerRadius = 16 * density;
        shadowPaint.setColor(Color.TRANSPARENT);
        shadowPaint.setShadowLayer(4 * density, 0, 2 * density, 0x66000000);
        tilePaint.setColor(Color.rgb(208, 232, 255));
        setLayerType(LAYER_TYPE_SOFTWARE, null);

        ColorMatrix colors = new ColorMatrix();
        colors.setSaturation(1.15f);
        setColorFilter(new ColorMatrixColorFilter(colors));
    }

    public void setTileColor(int color) {
        tilePaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        iconBounds.set(2, 2, getWidth() - 2, getHeight() - 2);
        canvas.drawRoundRect(iconBounds, cornerRadius, cornerRadius, shadowPaint);
        canvas.drawRoundRect(iconBounds, cornerRadius, cornerRadius, tilePaint);

        clipPath.reset();
        clipPath.addRoundRect(iconBounds, cornerRadius, cornerRadius, Path.Direction.CW);
        int saveCount = canvas.save();
        canvas.clipPath(clipPath);
        super.onDraw(canvas);
        canvas.restoreToCount(saveCount);
    }
}
