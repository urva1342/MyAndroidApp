package com.fusionadapps.voiceapplock.voicescreenlock.pinlockview;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.fusionadapps.voiceapplock.voicescreenlock.R;

public class PinLockAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_DELETE = 1;
    private static final int VIEW_TYPE_NUMBER = 0;
    private Context mContext;
    private CustomizationOptionsBundle mCustomizationOptionsBundle;
    private int[] mKeyValues = getAdjustKeyValues(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 0});
    private OnDeleteClickListener mOnDeleteClickListener;
    private OnNumberClickListener mOnNumberClickListener;
    private int mPinLength;


    public interface OnDeleteClickListener {
        void onDeleteClicked();

        void onDeleteLongClicked();
    }

    public interface OnNumberClickListener {
        void onNumberClicked(int i);
    }

    @Override
    public int getItemCount() {
        return 12;
    }

    public PinLockAdapter(Context context) {
        this.mContext = context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        LayoutInflater from = LayoutInflater.from(viewGroup.getContext());
        if (i == 0) {
            return new NumberViewHolder(from.inflate(R.layout.layout_number_item, viewGroup, false));
        }
        return new DeleteViewHolder(from.inflate(R.layout.layout_delete_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        if (viewHolder.getItemViewType() == 0) {
            configureNumberButtonHolder((NumberViewHolder) viewHolder, i);
        } else if (viewHolder.getItemViewType() == 1) {
            configureDeleteButtonHolder((DeleteViewHolder) viewHolder);
        }
    }

    private void configureNumberButtonHolder(NumberViewHolder numberViewHolder, int i) {
        if (numberViewHolder != null) {
            if (i == 9) {
                numberViewHolder.mNumberButton.setVisibility(View.GONE);
            } else {
                numberViewHolder.mNumberButton.setText(String.valueOf(this.mKeyValues[i]));
                numberViewHolder.mNumberButton.setVisibility(View.VISIBLE);
                numberViewHolder.mNumberButton.setTag(Integer.valueOf(this.mKeyValues[i]));
            }
            if (this.mCustomizationOptionsBundle != null) {
                numberViewHolder.mNumberButton.setTextColor(this.mCustomizationOptionsBundle.getTextColor());
                if (this.mCustomizationOptionsBundle.getButtonBackgroundDrawable() != null) {
                    numberViewHolder.mNumberButton.setBackground(this.mCustomizationOptionsBundle.getButtonBackgroundDrawable());
                }
                numberViewHolder.mNumberButton.setTextSize(0, this.mCustomizationOptionsBundle.getTextSize());
                numberViewHolder.mNumberButton.setLayoutParams(new LinearLayout.LayoutParams(this.mCustomizationOptionsBundle.getButtonSize(), this.mCustomizationOptionsBundle.getButtonSize()));
            }
        }
    }

    private void configureDeleteButtonHolder(DeleteViewHolder deleteViewHolder) {
        if (deleteViewHolder != null) {
            if (this.mCustomizationOptionsBundle.isShowDeleteButton() && this.mPinLength > 0) {
                deleteViewHolder.mButtonImage.setVisibility(View.VISIBLE);
                if (this.mCustomizationOptionsBundle.getDeleteButtonDrawable() != null) {
                    deleteViewHolder.mButtonImage.setImageDrawable(this.mCustomizationOptionsBundle.getDeleteButtonDrawable());
                }
                deleteViewHolder.mButtonImage.setColorFilter(this.mCustomizationOptionsBundle.getTextColor(), PorterDuff.Mode.SRC_ATOP);
                deleteViewHolder.mButtonImage.setLayoutParams(new LinearLayout.LayoutParams(this.mCustomizationOptionsBundle.getDeleteButtonSize(), this.mCustomizationOptionsBundle.getDeleteButtonSize()));
                return;
            }
            deleteViewHolder.mButtonImage.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemViewType(int i) {
        return i == getItemCount() - 1 ? 1 : 0;
    }

    public int getPinLength() {
        return this.mPinLength;
    }

    public void setPinLength(int i) {
        this.mPinLength = i;
    }

    public int[] getKeyValues() {
        return this.mKeyValues;
    }

    public void setKeyValues(int[] iArr) {
        this.mKeyValues = getAdjustKeyValues(iArr);
        notifyDataSetChanged();
    }

    private int[] getAdjustKeyValues(int[] iArr) {
        int[] iArr2 = new int[iArr.length + 1];
        for (int i = 0; i < iArr.length; i++) {
            if (i < 9) {
                iArr2[i] = iArr[i];
            } else {
                iArr2[i] = -1;
                iArr2[i + 1] = iArr[i];
            }
        }
        return iArr2;
    }

    public OnNumberClickListener getOnItemClickListener() {
        return this.mOnNumberClickListener;
    }

    public void setOnItemClickListener(OnNumberClickListener onNumberClickListener) {
        this.mOnNumberClickListener = onNumberClickListener;
    }

    public OnDeleteClickListener getOnDeleteClickListener() {
        return this.mOnDeleteClickListener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener onDeleteClickListener) {
        this.mOnDeleteClickListener = onDeleteClickListener;
    }

    public CustomizationOptionsBundle getCustomizationOptions() {
        return this.mCustomizationOptionsBundle;
    }

    public void setCustomizationOptions(CustomizationOptionsBundle customizationOptionsBundle) {
        this.mCustomizationOptionsBundle = customizationOptionsBundle;
    }

    public class NumberViewHolder extends RecyclerView.ViewHolder {
        TextView mNumberButton;

        public NumberViewHolder(View view) {
            super(view);
            TextView textView = (TextView) view.findViewById(R.id.button);
            this.mNumberButton = textView;
            textView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view2) {
                    if (PinLockAdapter.this.mOnNumberClickListener != null) {
                        PinLockAdapter.this.mOnNumberClickListener.onNumberClicked(((Integer) view2.getTag()).intValue());
                    }
                }
            });
        }
    }

    public class DeleteViewHolder extends RecyclerView.ViewHolder {
        ImageView mButtonImage;
        LinearLayout mDeleteButton;

        public DeleteViewHolder(View view) {
            super(view);
            this.mDeleteButton = (LinearLayout) view.findViewById(R.id.button);
            this.mButtonImage = (ImageView) view.findViewById(R.id.buttonImage);
            if (!PinLockAdapter.this.mCustomizationOptionsBundle.isShowDeleteButton() || PinLockAdapter.this.mPinLength <= 0) {
                return;
            }
            this.mDeleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view2) {
                    if (PinLockAdapter.this.mOnDeleteClickListener != null) {
                        PinLockAdapter.this.mOnDeleteClickListener.onDeleteClicked();
                    }
                }
            });
            this.mDeleteButton.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view2) {
                    if (PinLockAdapter.this.mOnDeleteClickListener != null) {
                        PinLockAdapter.this.mOnDeleteClickListener.onDeleteLongClicked();
                        return true;
                    }
                    return true;
                }
            });
            this.mDeleteButton.setOnTouchListener(new View.OnTouchListener() {
                private Rect rect;

                @Override
                public boolean onTouch(View view2, MotionEvent motionEvent) {
                    if (motionEvent.getAction() == 0) {
                        DeleteViewHolder.this.mButtonImage.setColorFilter(PinLockAdapter.this.mCustomizationOptionsBundle.getDeleteButtonPressesColor());
                        this.rect = new Rect(view2.getLeft(), view2.getTop(), view2.getRight(), view2.getBottom());
                    }
                    if (motionEvent.getAction() == 1) {
                        DeleteViewHolder.this.mButtonImage.clearColorFilter();
                    }
                    if (motionEvent.getAction() != 2 || this.rect.contains(view2.getLeft() + ((int) motionEvent.getX()), view2.getTop() + ((int) motionEvent.getY()))) {
                        return false;
                    }
                    DeleteViewHolder.this.mButtonImage.clearColorFilter();
                    return false;
                }
            });
        }
    }
}
