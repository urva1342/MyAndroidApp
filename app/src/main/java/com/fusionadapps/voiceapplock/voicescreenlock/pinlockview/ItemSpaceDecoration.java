package com.fusionadapps.voiceapplock.voicescreenlock.pinlockview;

import android.graphics.Rect;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

public class ItemSpaceDecoration extends RecyclerView.ItemDecoration {
    private final int mHorizontalSpaceWidth;
    private final boolean mIncludeEdge;
    private final int mSpanCount;
    private final int mVerticalSpaceHeight;

    public ItemSpaceDecoration(int i, int i2, int i3, boolean z) {
        this.mHorizontalSpaceWidth = i;
        this.mVerticalSpaceHeight = i2;
        this.mSpanCount = i3;
        this.mIncludeEdge = z;
    }

    @Override
    public void getItemOffsets(Rect rect, View view, RecyclerView recyclerView, RecyclerView.State state) {
        int childAdapterPosition = recyclerView.getChildAdapterPosition(view);
        int i = this.mSpanCount;
        int i2 = childAdapterPosition % i;
        if (this.mIncludeEdge) {
            int i3 = this.mHorizontalSpaceWidth;
            rect.left = i3 - ((i2 * i3) / i);
            rect.right = ((i2 + 1) * this.mHorizontalSpaceWidth) / this.mSpanCount;
            if (childAdapterPosition < this.mSpanCount) {
                rect.top = this.mVerticalSpaceHeight;
            }
            rect.bottom = this.mVerticalSpaceHeight;
            return;
        }
        rect.left = (this.mHorizontalSpaceWidth * i2) / i;
        int i4 = this.mHorizontalSpaceWidth;
        rect.right = i4 - (((i2 + 1) * i4) / this.mSpanCount);
        if (childAdapterPosition >= this.mSpanCount) {
            rect.top = this.mVerticalSpaceHeight;
        }
    }
}
