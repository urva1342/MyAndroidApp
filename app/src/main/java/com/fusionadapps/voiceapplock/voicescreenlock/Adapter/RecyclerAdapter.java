package com.fusionadapps.voiceapplock.voicescreenlock.Adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.ThemesActivity;
import java.util.ArrayList;

public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerAdapter.ImageViewHolder> {

    Context c;
    ArrayList<Integer> image;
    Animation animation;
    int selectedPos = RecyclerView.NO_POSITION;

    public RecyclerAdapter(ArrayList<Integer> arrayList, Context context, ThemesActivity themesActivity) {
        this.image = arrayList;
        this.c = context;

        this.animation = AnimationUtils.loadAnimation(context, R.anim.viewpush);
    }

    @Override
    public ImageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ImageViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_layout, parent, false));
    }

    @Override
    public void onBindViewHolder(final ImageViewHolder holder, final int position) {

        // Set image
        holder.Image.setImageResource(image.get(position));

        holder.itemView.setTag(position);

        if (selectedPos == position) {
            holder.Image.startAnimation(animation);
        } else {
            holder.Image.clearAnimation();
        }

        // Handle click
        holder.itemView.setOnClickListener(view -> {

            selectedPos = position; // update selected position

            SetTheme(position, holder, view);

            notifyDataSetChanged(); // refresh list for animation update
        });

        // Show checkmark if selected theme is saved
        if (position == c.getSharedPreferences(Constants.PREFS, 0).getInt("Theme", -1)) {
            holder.Select.setVisibility(View.VISIBLE);
        } else {
            holder.Select.setVisibility(View.INVISIBLE);
        }
    }

    public void SetTheme(int pos, ImageViewHolder holder, View view) {

        int tag = (Integer) view.getTag();  // SAFE NOW (NO CRASH)

        SharedPreferences.Editor edit =
                c.getSharedPreferences(Constants.PREFS, 0).edit();

        edit.putInt("Theme", tag);
        edit.apply();

        holder.Select.setVisibility(View.VISIBLE);

        Toast.makeText(c, "Theme Set", Toast.LENGTH_SHORT).show();
    }

    @Override
    public int getItemCount() {
        return image.size();
    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {

        ImageView Image, Select;

        public ImageViewHolder(View view) {
            super(view);

            Image = view.findViewById(R.id.image);
            Select = view.findViewById(R.id.selectTheme);
        }
    }
}

