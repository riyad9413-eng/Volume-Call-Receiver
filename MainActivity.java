package com.example.buttoncallanswer;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    android.content.SharedPreferences prefs;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("settings",MODE_PRIVATE);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,36,28,24);
        TextView title=new TextView(this); title.setText("Button Call Answer"); title.setTextSize(24);
        root.addView(title);
        TextView info=new TextView(this);
        info.setText("কল এলে কোন বাটন দিয়ে রিসিভ করবেন তা চালু করুন। Android 8+ প্রয়োজন।");
        info.setPadding(0,18,0,18); root.addView(info);
        Switch up=new Switch(this); up.setText("Volume Up দিয়ে কল রিসিভ"); up.setChecked(prefs.getBoolean("up",false));
        up.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("up",c).apply()); root.addView(up);
        Switch down=new Switch(this); down.setText("Volume Down দিয়ে কল রিসিভ"); down.setChecked(prefs.getBoolean("down",false));
        down.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("down",c).apply()); root.addView(down);
        Button accessibility=new Button(this); accessibility.setText("১. Accessibility Service চালু করুন");
        accessibility.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); root.addView(accessibility);
        Button permission=new Button(this); permission.setText("২. কল রিসিভের অনুমতি দিন");
        permission.setOnClickListener(v->{ if(Build.VERSION.SDK_INT>=23) {
                java.util.ArrayList<String> needed=new java.util.ArrayList<>();
                if(checkSelfPermission(Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.READ_PHONE_STATE);
                if(Build.VERSION.SDK_INT>=26 && checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS)!=PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.ANSWER_PHONE_CALLS);
                if(!needed.isEmpty()) requestPermissions(needed.toArray(new String[0]),10);
            } }); root.addView(permission);
        TextView note=new TextView(this);
        note.setText("নোট: Android 7-এ সাধারণ অ্যাপের মাধ্যমে কল রিসিভের অনুমতি সীমাবদ্ধ, তাই এই অ্যাপ সেখানে কাজ করবে না। Power Button-ও Android-এর সাধারণ অ্যাপ দিয়ে নিয়ন্ত্রণ করা যায় না।");
        note.setPadding(0,20,0,0); root.addView(note);
        setContentView(root);
    }
}
