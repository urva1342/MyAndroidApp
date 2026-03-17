package com.fusionadapps.voiceapplock.voicescreenlock.pinlockview;

import android.animation.LayoutTransition;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import androidx.core.view.ViewCompat;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class IndicatorDots extends LinearLayout {
    private static final int DEFAULT_PIN_LENGTH = 4;
    private int mDotDiameter;
    private int mDotSpacing;
    private int mEmptyDrawable;
    private int mFillDrawable;
    private int mIndicatorType;
    private int mPinLength;
    private int mPreviousLength;

    @Retention(RetentionPolicy.SOURCE)

    public @interface IndicatorType {
        public static final int FILL = 1;
        public static final int FILL_WITH_ANIMATION = 2;
        public static final int FIXED = 0;
    }

    public IndicatorDots(Context context) {
        this(context, null);
    }

    public IndicatorDots(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public IndicatorDots(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.PinLockView);
        try {
            this.mDotDiameter = (int) obtainStyledAttributes.getDimension(0, ResourceUtils.getDimensionInPx(getContext(), R.dimen.default_dot_diameter));
            this.mDotSpacing = (int) obtainStyledAttributes.getDimension(3, ResourceUtils.getDimensionInPx(getContext(), R.dimen.default_dot_spacing));
            this.mFillDrawable = obtainStyledAttributes.getResourceId(2, R.drawable.dot_filled);
            this.mEmptyDrawable = obtainStyledAttributes.getResourceId(1, R.drawable.dot_empty);
            this.mPinLength = obtainStyledAttributes.getInt(15, 4);
            this.mIndicatorType = obtainStyledAttributes.getInt(4, 0);
            obtainStyledAttributes.recycle();
            initView(context);
        } catch (Throwable th) {
            obtainStyledAttributes.recycle();
            throw th;
        }
    }

    private void initView(Context context) {
        ViewCompat.setLayoutDirection(this, ViewCompat.LAYOUT_DIRECTION_LTR);
        int i = this.mIndicatorType;
        if (i != 0) {
            if (i == 2) {
                setLayoutTransition(new LayoutTransition());
                return;
            }
            return;
        }
        for (int i2 = 0; i2 < this.mPinLength; i2++) {
            View view = new View(context);
            emptyDot(view);
            int i3 = this.mDotDiameter;
            LayoutParams layoutParams = new LayoutParams(i3, i3);
            int i4 = this.mDotSpacing;
            layoutParams.setMargins(i4, 0, i4, 0);
            view.setLayoutParams(layoutParams);
            addView(view);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (this.mIndicatorType != 0) {
            getLayoutParams().height = this.mDotDiameter;
            requestLayout();
        }
    }

    public void updateDot(int i) {
        if (this.mIndicatorType == 0) {
            if (i > 0) {
                if (i > this.mPreviousLength) {
                    fillDot(getChildAt(i - 1));
                } else {
                    emptyDot(getChildAt(i));
                }
                this.mPreviousLength = i;
                return;
            }
            for (int i2 = 0; i2 < getChildCount(); i2++) {
                emptyDot(getChildAt(i2));
            }
            this.mPreviousLength = 0;
        } else if (i > 0) {
            if (i > this.mPreviousLength) {
                View view = new View(getContext());
                fillDot(view);
                int i3 = this.mDotDiameter;
                LayoutParams layoutParams = new LayoutParams(i3, i3);
                int i4 = this.mDotSpacing;
                layoutParams.setMargins(i4, 0, i4, 0);
                view.setLayoutParams(layoutParams);
                addView(view, i - 1);
            } else {
                removeViewAt(i);
            }
            this.mPreviousLength = i;
        } else {
            removeAllViews();
            this.mPreviousLength = 0;
        }
    }

    private void emptyDot(View view) {
        view.setBackgroundResource(this.mEmptyDrawable);
    }

    private void fillDot(View view) {
        view.setBackgroundResource(this.mFillDrawable);
    }

    public int getPinLength() {
        return this.mPinLength;
    }

    public void setPinLength(int i) {
        this.mPinLength = i;
        removeAllViews();
        initView(getContext());
    }

    public int getIndicatorType() {
        return this.mIndicatorType;
    }

    public void setIndicatorType(int i) {
        this.mIndicatorType = i;
        removeAllViews();
        initView(getContext());
    }
}
