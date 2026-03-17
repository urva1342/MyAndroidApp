package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.voicelock;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.appizona.yehiahd.fastsave.FastSave;
import com.fusionadapps.voiceapplock.voicescreenlock.Prefrence.VoicePref;
import com.fusionadapps.voiceapplock.voicescreenlock.R;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.Constants;
import com.fusionadapps.voiceapplock.voicescreenlock.Utils.MySharedPreference;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock.PinAppLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.PatternLockDemo.PatternLockActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.currenttime.CurrentTimeActivity;
import com.fusionadapps.voiceapplock.voicescreenlock.ui.main.pinlock.PinLockActivity;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class VoiceLockActivity extends AppCompatActivity implements View.OnClickListener {
    LinearLayout CurrentTimePassword;
    LinearLayout PatternLock;
    LinearLayout PinLock;
    ImageView back;
    String checkVoiceLock;
    SharedPreferences.Editor editor1;
    ImageView iv_mic;
    MySharedPreference mySharedPreference_VL;
    private String password;
    SharedPreferences sharedPreferences;
    private TextView tv_Speech_to_text;
    String txtData;
    String txtData1;
    RelativeLayout wallpaperLayout;
    Animation animation;

    Spinner spinnerLanguage;
    public static String[] languages = {"Afrikaans", "Albanian", "Arabic", "Belarusian", "Bengali", "Bulgarian",
            "Catalan", "Croatian", "Chinese ,Simplified", "Czech", "Danish", "Dutch", "English", "Esperanto",
            "Estonian", "Finnish", "French", "Galician", "Georgian", "German", "Greek", "Gujarati",
            "Haitian Creole", "Hebrew", "Hindi", "Hungarian", "Icelandic", "Indonesian", "Irish", "Italian",
            "Japanese", "Javanese", "Korean", "Latvian", "Lithuanian",
            "Macedonian", "Marathi", "Norwegian",
            "Persian", "Polish", "Portuguese", "Romanian", "Russian",
            "Slovak", "Spanish", "Swedish", "Swahili", "Tamil", "Telugu",
            "Thai", "Turkish", "Ukrainian", "Urdu", "Vietnamese"};

    public static String[] languagescode = {"af", "sq", "ar", "be", "bn","bg",
            "ca", "hr", "zh", "cs", "da", "nl", "en", "eo",
            "et", "fi", "fr", "gl", "ka", "de", "el", "gu",
            "ht", "he", "hi", "hu", "is", "id", "ga", "it",
            "ja", "jv", "ko", "lv", "lt",
            "mk", "mr", "no",
            "fa", "pl", "pt", "ro", "ru",
            "sk", "es", "sv", "sw", "ta", "te",
            "th", "tr", "uk", "ur", "vi"};

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_voice_lock);

        this.animation = AnimationUtils.loadAnimation(this, R.anim.viewpush);

        EdgeToEdge.enable(this);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }

        FastSave.init(getApplicationContext());

        this.mySharedPreference_VL = MySharedPreference.getMySharedPreference(this, Constants.PREFS);
        initDefine();
        this.checkVoiceLock = getIntent().getStringExtra(Constants.LOCK);
        Log.d("checkIntentValue", "" + this.checkVoiceLock);
        SharedPreferences sharedPreferences = getSharedPreferences(Constants.MyPREFERENCES, 0);
        this.sharedPreferences = sharedPreferences;
        this.editor1 = sharedPreferences.edit();

        applyDisplayCutouts();
    }

    private void applyDisplayCutouts(){
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.wallpaperLayout),(v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());

            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void initDefine() {
        this.wallpaperLayout = (RelativeLayout) findViewById(R.id.wallpaperLayout);
        ImageView imageView = (ImageView) findViewById(R.id.iv_mic);
        this.iv_mic = imageView;
        imageView.setOnClickListener(this);
        this.tv_Speech_to_text = (TextView) findViewById(R.id.tv_speech_to_text);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.PinLock);
        this.PinLock = linearLayout;
        linearLayout.setOnClickListener(this);
        LinearLayout linearLayout2 = (LinearLayout) findViewById(R.id.PatternLock);
        this.PatternLock = linearLayout2;
        linearLayout2.setOnClickListener(this);
        LinearLayout linearLayout3 = (LinearLayout) findViewById(R.id.CurrentTimeLock);
        this.CurrentTimePassword = linearLayout3;
        linearLayout3.setOnClickListener(this);
        ImageView imageView2 = (ImageView) findViewById(R.id.back);
        this.back = imageView2;
        imageView2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.startAnimation(animation);
                VoiceLockActivity.this.Back(view);
            }
        });

        if (Constants.LOCK.equals(checkVoiceLock)){
            this.PatternLock.setVisibility(View.VISIBLE);
            this.PinLock.setVisibility(View.VISIBLE);
            this.CurrentTimePassword.setVisibility(View.VISIBLE);
        }else {
            this.PatternLock.setVisibility(View.GONE);
            this.PinLock.setVisibility(View.GONE);
            this.CurrentTimePassword.setVisibility(View.GONE);
        }

        spinnerLanguage = findViewById(R.id.spinner_language);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.simple_spinner_item,
                languages
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);

        // Load saved language
        String savedLang = VoicePref.get(this);

        int pos = 0;
        for (int i = 0; i < languagescode.length; i++) {
            if (languagescode[i].equals(savedLang)) {
                pos = i;
                break;
            }
        }
        spinnerLanguage.setSelection(pos);

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String selectedCode = languagescode[position];
                VoicePref.save(VoiceLockActivity.this,selectedCode);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

    }

    public void Back(View view) {
        onBackPressed();
    }

    @Override
    public void onClick(View view) {

        String voiceLockPassword = this.mySharedPreference_VL.getVoiceLockPassword();
        String string = this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
//        switch (view.getId()) {
//            case R.id.CurrentTimeLock :
        final int viewId = view.getId();
        if (viewId == R.id.CurrentTimeLock){
                view.startAnimation(animation);
                if (this.checkVoiceLock.equals(Constants.CT_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
                    if (string.equals("")) {
                        Toast.makeText(this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        setCurrentTimePassword();
                        return;
                    }
                } else if (voiceLockPassword.equals("")) {
                    Toast.makeText(this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    setCurrentTimePassword();
                    return;
                }
        }
//            case R.id.PatternLock :
        else if (viewId == R.id.PatternLock) {
            view.startAnimation(animation);
            if (this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
                if (string.equals("")) {
                    Toast.makeText(this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    setPatternLock();
                    return;
                }
            } else if (voiceLockPassword.equals("")) {
                Toast.makeText(this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                return;
            } else {
                setPatternLock();
                return;
            }
        }
//            case R.id.PinLock :
        else if (viewId == R.id.PinLock) {
            view.startAnimation(animation);
            if (this.checkVoiceLock.equals(Constants.PIN_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
                if (string.equals("")) {
                    Toast.makeText(this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    setPinLock();
                    return;
                }
            }
            if (voiceLockPassword.equals("")) {
                Toast.makeText(this, "First Set The Voice Password", Toast.LENGTH_SHORT).show();
            } else {
                setPinLock();
            }
            Log.d("data:", "else");
            return;
        } else if (viewId == R.id.iv_mic) {
//        case R.id.iv_mic :
            view.startAnimation(animation);
            setIv_mic();
            return;
        }
//            default:
                return;
//        }
    }

    public void setPinLock() {
        if (this.checkVoiceLock.equals(Constants.PIN_APP_LOCK) || this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK) || this.checkVoiceLock.equals(Constants.CT_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
            SharedPreferences.Editor edit = getSharedPreferences(Constants.PIN_PREFERENCE, 0).edit();
            edit.clear();
            edit.apply();
            startActivity(new Intent(this, PinAppLockActivity.class));
            return;
        }
        SharedPreferences.Editor edit2 = getSharedPreferences("pinLock", 0).edit();
        edit2.clear();
        edit2.apply();
        startActivity(new Intent(this, PinLockActivity.class));
    }

    public void setPatternLock() {
        Intent intent = new Intent(getApplicationContext(), PatternLockActivity.class);
        if (this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK) || this.checkVoiceLock.equals(Constants.PIN_APP_LOCK) || this.checkVoiceLock.equals(Constants.CT_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
            SharedPreferences.Editor edit = getSharedPreferences(Constants.PATTERN_PREFERENCE, 0).edit();
            edit.clear();
            edit.apply();
            intent.putExtra(Constants.LOCK, Constants.PATTERN_APP_LOCK);
        } else {
            SharedPreferences.Editor edit2 = getSharedPreferences("PATTERN", 0).edit();
            edit2.clear();
            edit2.apply();
            intent.putExtra(Constants.LOCK, Constants.PATTERN_VOICE_LOCK);
        }
        startActivity(intent);
    }

    public void setCurrentTimePassword() {
        Intent intent = new Intent(getApplicationContext(), CurrentTimeActivity.class);
        if (this.checkVoiceLock.equals(Constants.CT_APP_LOCK) || this.checkVoiceLock.equals(Constants.PATTERN_APP_LOCK) || this.checkVoiceLock.equals(Constants.PIN_APP_LOCK) || this.checkVoiceLock.equals(Constants.APP_LOCK)) {
            SharedPreferences.Editor edit = getSharedPreferences(Constants.Current_Time, 0).edit();
            edit.clear();
            edit.apply();
            intent.putExtra(Constants.LOCK, Constants.CT_APP_LOCK);
        } else {
            SharedPreferences.Editor edit2 = getSharedPreferences("CurrentTime", 0).edit();
            edit2.clear();
            edit2.apply();
            intent.putExtra(Constants.LOCK, Constants.CT_VOICE_LOCK);
        }
        startActivity(intent);
    }

    public void setIv_mic() {

        String lang = VoicePref.get(this);

        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("android.speech.extra.LANGUAGE", lang);
        intent.putExtra("android.speech.extra.PROMPT", "Speak to text");

        try {
            startActivityForResult(intent, 1);
        } catch (Exception e) {
            Toast.makeText(this, "Speech not supported", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 1 && i2 == -1 && intent != null) {
            Log.d("from:", "" + this.checkVoiceLock);
            if (Constants.APP_LOCK.equals(checkVoiceLock) || Constants.PATTERN_APP_LOCK.equals(checkVoiceLock) || Constants.PIN_APP_LOCK.equals(checkVoiceLock) || Constants.CT_APP_LOCK.equals(checkVoiceLock)) {
                ArrayList<String> stringArrayListExtra = intent.getStringArrayListExtra("android.speech.extra.RESULTS");
                this.tv_Speech_to_text.setText((CharSequence) ((ArrayList) Objects.requireNonNull(stringArrayListExtra)).get(0));
                Log.i("Text:", "" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra)).get(0)));
                this.editor1.putString(Constants.VOICE_PASSWORD, (String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra)).get(0));
                Log.d("Putvoice", "VOICE_PASSWORD" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra)).get(0)));
                this.editor1.apply();
                if (((String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra)).get(0)).equals("0")) {
//                    startActivity(new Intent(getApplicationContext(), VoiceLockActivity.class));
                    finish();
                    return;
                }
                this.txtData1 = this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
                Log.i("Password:", "app Lock  " + this.txtData1);
                SetMicApp_DialogBox();
            } else if (Constants.VOICE_LOCK.equals(checkVoiceLock) || Constants.PATTERN_VOICE_LOCK.equals(checkVoiceLock) || Constants.PIN_VOICE_LOCK.equals(checkVoiceLock) || Constants.CT_VOICE_LOCK.equals(checkVoiceLock)) {
                ArrayList<String> stringArrayListExtra2 = intent.getStringArrayListExtra("android.speech.extra.RESULTS");
                this.tv_Speech_to_text.setText((CharSequence) ((ArrayList) Objects.requireNonNull(stringArrayListExtra2)).get(0));
                Log.i("Text:", "" + ((String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra2)).get(0)));
                this.mySharedPreference_VL.setVoiceLockPassword((String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra2)).get(0));
                if (((String) ((ArrayList) Objects.requireNonNull(stringArrayListExtra2)).get(0)).equals("0")) {
                    startActivity(new Intent(getApplicationContext(), VoiceLockActivity.class));
                    finish();
                    return;
                }
                this.txtData = this.mySharedPreference_VL.getVoiceLockPassword();
                Log.i("Password:", "" + this.txtData);
                SetIvMic_DialogBox();
            }
        }
    }

    private void SetMicApp_DialogBox() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentBackground);
        View inflate = getLayoutInflater().inflate(R.layout.custom_dialogbox_micmsg, (ViewGroup) null);
        ((TextView) inflate.findViewById(R.id.txtPass)).setText("\"" + this.txtData1 + "\"");
        final AlertDialog create = builder.create();
        create.setCancelable(false);
        create.setView(inflate);
        create.setCanceledOnTouchOutside(false);
        ((LinearLayout) inflate.findViewById(R.id.btn_cancel)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                VoiceLockActivity.this.ButtonCancel(create, view);
            }
        });
        ((LinearLayout) inflate.findViewById(R.id.btn_okay)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                VoiceLockActivity.this.ButtonDone(create, view);
            }
        });

        create.show();
    }

    public void ButtonCancel(AlertDialog alertDialog, View view) {
        Toast.makeText(getApplicationContext(), "You clicked on Cancel", Toast.LENGTH_SHORT).show();
        this.tv_Speech_to_text.setText("Tap Mic and Speak");
        this.editor1.clear();
        this.editor1.apply();
        alertDialog.dismiss();
    }

    public void ButtonDone(AlertDialog alertDialog, View view) {
        String string = this.sharedPreferences.getString(Constants.VOICE_PASSWORD, "");
        this.txtData = string;
        if (string.equals("")) {
            Toast.makeText(getApplicationContext(), "You have miss", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getApplicationContext(), "Successfully Set Voice Password!!!", Toast.LENGTH_SHORT).show();
        }
        alertDialog.dismiss();
        finish();
    }

    public void SetIvMic_DialogBox() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentBackground);
        View inflate = getLayoutInflater().inflate(R.layout.custom_dialogbox_micmsg, (ViewGroup) null);
        ((TextView) inflate.findViewById(R.id.txtPass)).setText("\"" + this.txtData + "\"");
        final AlertDialog create = builder.create();
        create.setCancelable(false);
        create.setView(inflate);
        create.setCanceledOnTouchOutside(false);
        ((LinearLayout) inflate.findViewById(R.id.btn_cancel)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                VoiceLockActivity.this.MicCancel(create, view);
            }
        });
        ((LinearLayout) inflate.findViewById(R.id.btn_okay)).setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                view.startAnimation(animation);
                VoiceLockActivity.this.MicOkay(create, view);
            }
        });
        create.show();
    }

    public void MicCancel(AlertDialog alertDialog, View view) {
        Toast.makeText(getApplicationContext(), "You clicked on Cancel", Toast.LENGTH_SHORT).show();
        SharedPreferences.Editor edit = getSharedPreferences(Constants.PREFS, 0).edit();
        this.tv_Speech_to_text.setText("Tap Mic and Speak");
        edit.clear();
        edit.apply();
        alertDialog.dismiss();
    }

    public void MicOkay(AlertDialog alertDialog, View view) {
        String voiceLockPassword = this.mySharedPreference_VL.getVoiceLockPassword();
        this.txtData = voiceLockPassword;
        if (voiceLockPassword.equals("")) {
            Toast.makeText(getApplicationContext(), "You have miss", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getApplicationContext(), "Successfully Set Voice Password!!!", Toast.LENGTH_SHORT).show();
        }
        alertDialog.dismiss();
        VoiceLockActivity.this.finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}
