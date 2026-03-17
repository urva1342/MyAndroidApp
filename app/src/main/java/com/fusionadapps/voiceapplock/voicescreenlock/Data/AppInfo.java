package com.fusionadapps.voiceapplock.voicescreenlock.Data;

import android.graphics.drawable.Drawable;

public class AppInfo {
    private Drawable icon;
    private String name;
    private String packageName;

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public void setPackageName(String str) {
        this.packageName = str;
    }

    public Drawable getIcon() {
        return this.icon;
    }

    public void setIcon(Drawable drawable) {
        this.icon = drawable;
    }
}
