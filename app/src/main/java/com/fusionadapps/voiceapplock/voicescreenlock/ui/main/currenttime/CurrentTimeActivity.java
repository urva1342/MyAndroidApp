package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.currenttime;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class CurrentTimeActivity extends AppCompatActivity {
    LinearLayout btn_cancel;
    LinearLayout btn_okay;
    String checkVoiceLock;
    String currentTimes = new SimpleDateFormat("hhmm", Locale.getDefault()).format(new Date());
    String currentTime = new SimpleDateFormat("HHmm", Locale.getDefault()).format(new Date());
    Animation animation;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        setContentView(R.layout.activity_current_time);

        if (getWindow() != null) {
            getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            getWindow().setGravity(Gravity.CENTER);
        }

        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());


        TimePassword();
        this.checkVoiceLock = getIntent().getStringExtra(Constants.LOCK);
        Log.d("checkIntent:", "" + this.checkVoiceLock);
        if (this.checkVoiceLock.equals(Constants.CT_VOICE_LOCK)) {
            TimePassword();
        } else if (this.checkVoiceLock.equals(Constants.CT_APP_LOCK)) {
            TimeAppLockPassword();
        }
        applyDisplayCutouts();
    }

    private void applyDisplayCutouts(){
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());

            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void TimeAppLockPassword() {
        SharedPreferences.Editor edit = getSharedPreferences(Constants.Current_Time, 0).edit();
        TextView textView = (TextView) findViewById(R.id.txtPass);
        this.btn_cancel = (LinearLayout) findViewById(R.id.btn_cancel1);
        this.btn_okay = (LinearLayout) findViewById(R.id.btn_okay);
        if (DateFormat.is24HourFormat(this)) {
            textView.setText((CharSequence) Objects.requireNonNull(this.currentTime));
            edit.putString(Constants.Format_24, "" + ((String) Objects.requireNonNull(this.currentTime)));
            Log.d("Time:", "Put Current time:" + ((String) Objects.requireNonNull(this.currentTime)));
        } else {
            textView.setText((CharSequence) Objects.requireNonNull(this.currentTimes));
            edit.putString(Constants.Format_12, "" + ((String) Objects.requireNonNull(this.currentTimes)));
            Log.d("Time:", "Put Current time:" + ((String) Objects.requireNonNull(this.currentTimes)));
        }
        edit.apply();
        this.btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                CurrentTimeActivity.this.BtnCancel(view);
            }
        });
        this.btn_okay.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                CurrentTimeActivity.this.BtnOk(view);
            }
        });
    }

    public void BtnCancel(View view) {
        Toast.makeText(getApplicationContext(), "You clicked on Cancel", Toast.LENGTH_SHORT).show();
        SharedPreferences.Editor edit = getSharedPreferences(Constants.Current_Time, 0).edit();
        edit.clear();
        edit.apply();
        finish();
    }

    public void BtnOk(View view) {
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.Current_Time, 0);
        String string = sharedPreferences.getString(Constants.Format_12, "");
        String string2 = sharedPreferences.getString(Constants.Format_24, "");
        Log.d("TimeFormat:", "12FormatTime:" + string + "24FormatTime:" + string2);
        if (!string.equals("") && !string2.equals("")) {
            Toast.makeText(getApplicationContext(), "Successfully Set Password!!!", Toast.LENGTH_SHORT).show();
        }
        if (SetCurrentTimeActivity.setCurrentTimeActivity != null){
            SetCurrentTimeActivity.setCurrentTimeActivity.finish();
        }

        finish();
    }

    public void TimePassword() {
        SharedPreferences.Editor edit = getSharedPreferences("CurrentTime", 0).edit();
        TextView textView = (TextView) findViewById(R.id.txtPass);
        this.btn_cancel = (LinearLayout) findViewById(R.id.btn_cancel1);
        this.btn_okay = (LinearLayout) findViewById(R.id.btn_okay);
        if (DateFormat.is24HourFormat(this)) {
            textView.setText((CharSequence) Objects.requireNonNull(this.currentTime));
            edit.putString("24Format", "" + ((String) Objects.requireNonNull(this.currentTime)));
            Log.d("Time:", "Put Current time:" + ((String) Objects.requireNonNull(this.currentTime)));
        } else {
            textView.setText((CharSequence) Objects.requireNonNull(this.currentTimes));
            edit.putString("12Format", "" + ((String) Objects.requireNonNull(this.currentTimes)));
            Log.d("Time:", "Put Current time:" + ((String) Objects.requireNonNull(this.currentTimes)));
        }
        edit.apply();
        this.btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                CurrentTimeActivity.this.BtnCancelTime(view);
            }
        });
        this.btn_okay.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                CurrentTimeActivity.this.BtnDone(view);

            }
        });
    }

    public void BtnCancelTime(View view) {
        Toast.makeText(getApplicationContext(), "You clicked on Cancel", Toast.LENGTH_SHORT).show();
        SharedPreferences.Editor edit = getSharedPreferences("CurrentTime", 0).edit();
        edit.clear();
        edit.apply();
        finish();
    }

    public void BtnDone(View view) {
        SharedPreferences sharedPreferences = getSharedPreferences("CurrentTime", 0);
        String string = sharedPreferences.getString("12Format", "");
        String string2 = sharedPreferences.getString("24Format", "");
        Log.d("TimeFormat:", "12FormatTime:" + string + "24FormatTime:" + string2);
        if (!string.equals("") && !string2.equals("")) {
            Toast.makeText(getApplicationContext(), "Successfully Set Password!!!", Toast.LENGTH_SHORT).show();
        }
        if (SetCurrentTimeActivity.setCurrentTimeActivity != null) {
            SetCurrentTimeActivity.setCurrentTimeActivity.finish();
        }

        finish();
    }

    @Override
    public void onBackPressed() {
        SharedPreferences.Editor edit = getSharedPreferences("CurrentTime", 0).edit();
        edit.clear();
        edit.commit();
        super.onBackPressed();
    }

    @Override
    public void onResume() {
        super.onResume();

    }
}
