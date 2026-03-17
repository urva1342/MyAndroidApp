package com.fusionadapps.voiceapplock.voicescreenlock;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.AppLockService;
import com.fusionadapps.voiceapplock.voicescreenlock.Service.LockScreenService;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.AppLockActivity;

public class App_lockForgetPassword2 extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    Spinner RecoveryPasscode;
    LinearLayout Save;
    ImageView back;
    EditText editPassword;
    SharedPreferences.Editor editor;
    private String q;
    String[] question = {"Where were you born?", "What is the name of your BFF?", "What is name of your first school?", "What was your childhood nickname?"};
    SharedPreferences sharedPreferences;
    String txtData;
    Animation animation;

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
    }


    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_app_lock_forget_password);

        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        initDefine();
        ImageView imageView = (ImageView) findViewById(R.id.back);
        this.back = imageView;
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);
                App_lockForgetPassword2.this.onBackPressed();
            }
        });
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.txtData = getSharedPreferences("mypref", 0).getString(Constants.PATTERN_PASSWORD, "");
        Log.d("GetPassword:", "" + this.txtData);
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, (int) R.layout.simple_spinner_item, this.question);
        arrayAdapter.setDropDownViewResource(17367049);
        this.RecoveryPasscode.setAdapter((SpinnerAdapter) arrayAdapter);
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

    private void initDefine() {
        this.editPassword = (EditText) findViewById(R.id.editPassword);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.save);
        this.Save = linearLayout;
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                App_lockForgetPassword2.this.Savepass(view);
            }
        });
        Spinner spinner = (Spinner) findViewById(R.id.RecoveryPassword);
        this.RecoveryPasscode = spinner;
        spinner.setOnItemSelectedListener(this);
    }

    public void Savepass(View view) {
        String obj = this.editPassword.getText().toString();
        SharedPreferences sharedPreferences = getSharedPreferences("mypref", 0);
        this.txtData = sharedPreferences.getString("passwordapp", "");
        Log.d("GetPassword:", "" + this.txtData);
        int i = sharedPreferences.getInt("qindexapp", 0);
        Log.d("GetPassword:", "" + this.txtData);
        Log.d("GetPassword:", "" + sharedPreferences.getString(Constants.PATTERN_PASSWORD, ""));
        if (this.question[i].equalsIgnoreCase(this.q)) {
            if (!obj.equals("")) {
                if (this.txtData.equals(obj)) {
                    Toast.makeText(getApplicationContext(), "Password Match", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(getApplicationContext(), AppLockActivity.class));
                    finish();

                    if (app_lock_voice2.ac_AppLockVoice2 !=null){
                        app_lock_voice2.ac_AppLockVoice2.finish();
                    }
                    startActivity(new Intent(this, AppLockActivity.class));
                    finish();

                    return;
                }
                Toast.makeText(getApplicationContext(), "No Match Found", Toast.LENGTH_SHORT).show();
                return;
            }
            this.editPassword.setError("Please Enter Answer");
            return;
        }
        this.editPassword.setError("Question No Match,Please select valid question");
        Toast.makeText(getApplicationContext(), "Question No Match,Please select valid question", Toast.LENGTH_SHORT).show();
    }

    private void clearSharedPreferences() {
        SharedPreferences.Editor edit = getSharedPreferences(Constants.MyPREFERENCES, 0).edit();
        edit.clear();
        edit.apply();
        SharedPreferences.Editor edit2 = getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
        edit2.clear();
        edit2.apply();
        SharedPreferences.Editor edit3 = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).edit();
        edit3.clear();
        edit3.apply();
        SharedPreferences.Editor edit4 = getSharedPreferences(Constants.Current_Time, 0).edit();
        edit4.clear();
        edit4.apply();
        MySharedPreference.getMySharedPreference(this, Constants.PREFS).removePreference();
        SharedPreferences.Editor edit5 = getSharedPreferences("PATTERN", 0).edit();
        edit5.remove(Constants.PATTERN_PASSWORD);
        edit5.apply();
        SharedPreferences.Editor edit6 = getSharedPreferences("pinLock", 0).edit();
        edit6.remove("pin");
        edit6.apply();
        SharedPreferences.Editor edit7 = getSharedPreferences("CurrentTime", 0).edit();
        edit7.clear();
        edit7.apply();
        stopService(new Intent(this, LockScreenService.class));
        stopService(new Intent(this, AppLockService.class));
        SharedPreferences.Editor edit8 = getSharedPreferences("MyPref", 0).edit();
        edit8.remove("checkPin");
        edit8.clear();
        edit8.apply();
        SharedPreferences.Editor edit9 = getSharedPreferences(Constants.PREFS, 0).edit();
        edit9.remove("AppLockService");
        edit9.apply();
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long j) {
        this.q = this.question[i];
        Toast.makeText(getApplicationContext(), this.question[i], Toast.LENGTH_LONG).show();
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
