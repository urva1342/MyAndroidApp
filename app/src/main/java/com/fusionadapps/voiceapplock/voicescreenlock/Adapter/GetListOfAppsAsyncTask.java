package com.fusionadapps.voiceapplock.voicescreenlock.Adapter;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import com.fusionadapps.voiceapplock.voicescreenlock.Data.AppInfo;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppListActivity;
import java.util.ArrayList;
import java.util.List;

public class GetListOfAppsAsyncTask extends AsyncTask<String, Void, List<AppInfo>> {
    AppListActivity container;

    public GetListOfAppsAsyncTask(AppListActivity appListActivity) {
        this.container = appListActivity;
    }

    @Override
    public List<AppInfo> doInBackground(String... strArr) {
        List<AppInfo> arrayList = new ArrayList<>();
        try {
            String str = strArr[0];
            arrayList = getListOfInstalledApp(this.container.getApplicationContext());
            MySharedPreference mySharedPreference = new MySharedPreference();
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            if (str.matches(Constants.LOCKED) || str.matches(Constants.UNLOCKED)) {
                for (int i = 0; i < arrayList.size(); i++) {
                    boolean z = true;
                    if (mySharedPreference.getLocked(this.container.getApplicationContext()) != null) {
                        for (int i2 = 0; i2 < mySharedPreference.getLocked(this.container.getApplicationContext()).size(); i2++) {
                            if (arrayList.get(i).getPackageName().matches(mySharedPreference.getLocked(this.container.getApplicationContext()).get(i2))) {
                                arrayList2.add(arrayList.get(i));
                                z = false;
                            }
                        }
                    }
                    if (z) {
                        arrayList3.add(arrayList.get(i));
                    }
                }
                if (str.matches(Constants.LOCKED)) {
                    arrayList.clear();
                    arrayList.addAll(arrayList2);
                } else if (str.matches(Constants.UNLOCKED)) {
                    arrayList.clear();
                    arrayList.addAll(arrayList3);
                }
            }
        } catch (Throwable unused) {
        }
        return arrayList;
    }

    public List<AppInfo> getListOfInstalledApp(Context context) {
        PackageManager packageManager = context.getPackageManager();
        ArrayList arrayList = new ArrayList();
        List<PackageInfo> installedPackages = packageManager.getInstalledPackages(4096);
        if (installedPackages == null || installedPackages.isEmpty()) {
            return null;
        }
        for (int i = 0; i < installedPackages.size(); i++) {
            PackageInfo packageInfo = installedPackages.get(i);
            try {
                if (packageManager.getLaunchIntentForPackage(packageInfo.packageName) != null) {
                    AppInfo appInfo = new AppInfo();
                    appInfo.setName(packageInfo.applicationInfo.loadLabel(packageManager).toString());
                    appInfo.setPackageName(packageInfo.packageName);
                    appInfo.setIcon(packageInfo.applicationInfo.loadIcon(packageManager));
                    arrayList.add(appInfo);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return arrayList;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        this.container.showProgressBar();
    }

    @Override
    public void onPostExecute(List<AppInfo> list) {
        super.onPostExecute(list);
        AppListActivity appListActivity = this.container;
        if (appListActivity == null || appListActivity.getApplicationContext() == null) {
            return;
        }
        this.container.hideProgressBar();
        this.container.updateData(list);
    }
}
