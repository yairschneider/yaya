package com.example.theproject.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.example.theproject.Utils;
import com.example.theproject.model.Expense;

// [AI] נכתב בעזרת Claude
/** גרף עמודות שציירנו בעצמנו (יורש מ-View): עמודה לכל קטגוריית הוצאה. */
public class BudgetChartView extends View {
    private double[] values = new double[Expense.CATEGORIES.length];
    private final Paint barPaint = new Paint();
    private final Paint textPaint = new Paint();

    public BudgetChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        barPaint.setColor(Color.rgb(242, 125, 22)); // כתום
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity); // 12sp
    }

    /** מקבל את הסכום של כל קטגוריה ומצייר מחדש. */
    public void setValues(double[] values) {
        this.values = values;
        invalidate(); // גורם ל-onDraw לרוץ שוב
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // הערך הגדול ביותר יהיה העמודה הכי גבוהה
        double max = 0;
        for (double value : values) {
            if (value > max) {
                max = value;
            }
        }

        float textSpace = textPaint.getTextSize() * 1.6f; // מקום לטקסט מעל ומתחת לעמודות
        float chartHeight = getHeight() - 2 * textSpace;
        float columnWidth = getWidth() / (float) values.length;

        for (int i = 0; i < values.length; i++) {
            // הקטגוריה הראשונה בצד ימין, כי קוראים מימין לשמאל
            float centerX = getWidth() - columnWidth * i - columnWidth / 2;
            float barHeight = 0;
            if (max > 0) {
                barHeight = (float) (values[i] / max * chartHeight);
            }
            float bottom = textSpace + chartHeight;
            float top = bottom - barHeight;

            canvas.drawRect(centerX - columnWidth / 4, top, centerX + columnWidth / 4, bottom, barPaint);
            canvas.drawText(Expense.CATEGORIES[i], centerX, getHeight() - 8, textPaint);
            if (values[i] > 0) {
                canvas.drawText(Utils.money(values[i]), centerX, top - 8, textPaint);
            }
        }
    }
}
