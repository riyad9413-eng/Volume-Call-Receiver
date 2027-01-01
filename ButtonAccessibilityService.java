package com.example.buttoncallanswer;

import android.accessibilityservice.AccessibilityService;
import android.view.KeyEvent;
import android.os.Build;
import android.telecom.TelecomManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.Manifest;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;

public class ButtonAccessibilityService extends AccessibilityService {
    private long lastAction=0;
    private TelephonyManager telephony;
    private PhoneStateListener phoneListener;
    private volatile boolean ringing=false;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        telephony=(TelephonyManager)getSystemService(Context.TELEPHONY_SERVICE);
        phoneListener=new PhoneStateListener() {
            @Override public void onCallStateChanged(int state, String incomingNumber) {
                ringing=(state==TelephonyManager.CALL_STATE_RINGING);
            }
        };
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE)==PackageManager.PERMISSION_GRANTED) {
            try { telephony.listen(phoneListener, PhoneStateListener.LISTEN_CALL_STATE); }
            catch(Exception e) { Log.e("ButtonCallAnswer","Phone state listener unavailable",e); }
        }
    }

    @Override public boolean onKeyEvent(KeyEvent event) {
        if(event.getAction()!=KeyEvent.ACTION_DOWN || event.getRepeatCount()!=0) return false;

        // Only intercept volume keys while the phone is ringing.
        // Once answered, return false so Android adjusts call volume normally.
        if(!ringing) return false;

        String key=null;
        if(event.getKeyCode()==KeyEvent.KEYCODE_VOLUME_UP) key="up";
        if(event.getKeyCode()==KeyEvent.KEYCODE_VOLUME_DOWN) key="down";
        if(key==null) return false;

        boolean enabled=getSharedPreferences("settings",MODE_PRIVATE).getBoolean(key,false);
        if(!enabled) return false;
        if(Build.VERSION.SDK_INT<26) return false;
        if(checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS)!=PackageManager.PERMISSION_GRANTED) return false;

        long now=System.currentTimeMillis();
        if(now-lastAction<900) return true;
        lastAction=now;
        try {
            TelecomManager tm=(TelecomManager)getSystemService(Context.TELECOM_SERVICE);
            if(tm!=null) tm.acceptRingingCall();
        } catch(Exception e) { Log.e("ButtonCallAnswer","Could not answer call",e); }
        return true;
    }

    @Override public void onAccessibilityEvent(android.view.accessibility.AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() {
        if(telephony!=null && phoneListener!=null) {
            try { telephony.listen(phoneListener,PhoneStateListener.LISTEN_NONE); } catch(Exception ignored) {}
        }
        super.onDestroy();
    }
}
