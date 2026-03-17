package com.fusionadapps.voiceapplock.voicescreenlock.Adapter;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.fusionadapps.voiceapplock.voicescreenlock.Data.AppInfo;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.DBHelper;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.DB_Model;
import java.util.ArrayList;
import java.util.List;

public class ApplicationListAdapter extends RecyclerView.Adapter<ApplicationListAdapter.ViewHolder> {
    private Context context;
    DBHelper db;
    Bitmap icon;
    List<AppInfo> installedApps;
    MySharedPreference mySharedPreference = new MySharedPreference();
    PackageManager packageManager;
    String requiredAppsType;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView applicationName;
        public TextView pckappName;
        public LinearLayout cardView;
        public AppCompatImageView icon;
        public SwitchCompat switchView;

        public ViewHolder(View view) {
            super(view);
            this.applicationName = (TextView) view.findViewById(R.id.applicationName);
            this.pckappName = (TextView) view.findViewById(R.id.pckappName);
            this.cardView = (LinearLayout) view.findViewById(R.id.card_view);
            this.icon = (AppCompatImageView) view.findViewById(R.id.icon);
            this.switchView = (SwitchCompat) view.findViewById(R.id.switchView);
        }
    }

    public ApplicationListAdapter(List<AppInfo> list, Context context, String str) {
        this.installedApps = list;
        this.context = context;
        this.requiredAppsType = str;
        this.db = new DBHelper(context);
        this.packageManager = context.getPackageManager();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_list, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, final int i) {
        final AppInfo appInfo = this.installedApps.get(i);
        viewHolder.applicationName.setText(appInfo.getName());
        viewHolder.pckappName.setText(appInfo.getPackageName());
        try {
            viewHolder.icon.setImageDrawable(appInfo.getIcon());
        } catch (Exception e) {
            e.printStackTrace();
        }
        viewHolder.switchView.setOnCheckedChangeListener(null);
        viewHolder.cardView.setOnClickListener(null);
        viewHolder.switchView.setChecked(checkLockedItem(appInfo.getPackageName()));
        viewHolder.switchView.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                ApplicationListAdapter.this.SwitchCheck(appInfo, i, compoundButton, z);
            }
        });
        for (int i2 = 0; i2 < this.db.getData().size(); i2++) {
            if (Integer.parseInt(this.db.getData().get(i2).getPos()) == i) {
                Log.d("pos", "" + i);
                viewHolder.switchView.setChecked(true);
            }
        }
        viewHolder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                viewHolder.switchView.performClick();
            }
        });
    }

    public void SwitchCheck(AppInfo appInfo, int i, CompoundButton compoundButton, boolean z) {
        if (z) {
            this.mySharedPreference.addLocked(this.context, appInfo.getPackageName());
            if (this.db.getData() == null || this.db.checkIfRecordExist(appInfo.getPackageName())) {
                return;
            }
            DB_Model dB_Model = new DB_Model();
            dB_Model.setPos(String.valueOf(i));
            dB_Model.setP_name(appInfo.getPackageName());
            dB_Model.setCheck("0");
            this.db.insertData(dB_Model);
            return;
        }
        this.db.delete_Data(appInfo.getPackageName());
        this.mySharedPreference.removeLocked(this.context, appInfo.getPackageName());
    }

    private static Bitmap getBitmapFromDrawable(Drawable drawable) {
        Bitmap createBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return createBitmap;
    }

    @Override
    public int getItemCount() {
        return this.installedApps.size();
    }

    public boolean checkLockedItem(String str) {
        ArrayList<String> locked = this.mySharedPreference.getLocked(this.context);
        Log.d("locked:", "" + locked);
        if (locked != null) {
            for (String str2 : locked) {
                if (str2.equals(str)) {
                    return true;
                }
            }
        }
        return false;
    }
}
