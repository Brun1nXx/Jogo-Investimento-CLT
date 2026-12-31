package br.com.rico.clt;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.List;

/** Gráfico leve, desenhado nativamente, para acompanhar a cotação das ações. */
public class MarketChartView extends View {
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float[] values = new float[0];
    private final float density;

    public MarketChartView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        initPaints();
    }

    public MarketChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        initPaints();
    }

    private void initPaints() {
        gridPaint.setColor(getResources().getColor(R.color.chart_grid));
        gridPaint.setStrokeWidth(Math.max(1f, density));

        int primary = getResources().getColor(R.color.primary);
        linePaint.setColor(primary);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(3 * density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setColor(Color.argb(45, Color.red(primary), Color.green(primary), Color.blue(primary)));
        fillPaint.setStyle(Paint.Style.FILL);

        pointPaint.setColor(getResources().getColor(R.color.gold));
        pointPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(getResources().getColor(R.color.muted));
        textPaint.setTextSize(14 * density);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setValues(List<Float> source) {
        if (source == null || source.isEmpty()) {
            values = new float[0];
        } else {
            values = new float[source.size()];
            for (int i = 0; i < source.size(); i++) {
                values[i] = source.get(i);
            }
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        float pad = 16 * density;
        float left = pad;
        float right = width - pad;
        float top = pad;
        float bottom = height - pad;

        for (int i = 0; i < 4; i++) {
            float y = top + (bottom - top) * i / 3f;
            canvas.drawLine(left, y, right, y, gridPaint);
        }

        if (values.length == 0) {
            canvas.drawText(getResources().getString(R.string.chart_waiting),
                    width / 2f, height / 2f, textPaint);
            return;
        }
        if (values.length == 1) {
            canvas.drawCircle(width / 2f, height / 2f, 5 * density, pointPaint);
            return;
        }

        float min = values[0];
        float max = values[0];
        for (float value : values) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        if (max - min < 0.01f) {
            min -= 1f;
            max += 1f;
        }
        float range = max - min;

        Path linePath = new Path();
        Path fillPath = new Path();
        float firstX = left;
        float lastX = right;
        for (int i = 0; i < values.length; i++) {
            float x = left + (right - left) * i / (values.length - 1f);
            float y = bottom - (values[i] - min) / range * (bottom - top);
            if (i == 0) {
                linePath.moveTo(x, y);
                fillPath.moveTo(x, bottom);
                fillPath.lineTo(x, y);
                firstX = x;
            } else {
                linePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
            lastX = x;
        }
        fillPath.lineTo(lastX, bottom);
        fillPath.lineTo(firstX, bottom);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);
        canvas.drawCircle(lastX, bottom - (values[values.length - 1] - min) / range * (bottom - top), 5 * density, pointPaint);
    }
}
