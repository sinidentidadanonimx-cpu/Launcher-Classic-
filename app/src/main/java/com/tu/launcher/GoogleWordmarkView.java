package com.tu.launcher;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.widget.TextView;

public class GoogleWordmarkView extends TextView {
    public GoogleWordmarkView(Context context, AttributeSet attrs) {
        super(context, attrs);
        SpannableString wordmark = new SpannableString("Google");
        int[] colors = {
                Color.rgb(66, 133, 244),
                Color.rgb(234, 67, 53),
                Color.rgb(251, 188, 5),
                Color.rgb(66, 133, 244),
                Color.rgb(52, 168, 83),
                Color.rgb(234, 67, 53)
        };
        for (int i = 0; i < colors.length; i++) {
            wordmark.setSpan(new ForegroundColorSpan(colors[i]), i, i + 1, 0);
        }
        setText(wordmark);
    }
}
