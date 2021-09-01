package com.cat.appmonitor.hook.privacy;

import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XStatusBarNotification {
    private static final String className = "android.service.notification.StatusBarNotification";
    public static XStatusBarNotification xStatusBarNotification = null;

    public static XStatusBarNotification getInstance() {
        if (xStatusBarNotification == null) {
            xStatusBarNotification = new XStatusBarNotification();
        }
        return xStatusBarNotification;
    }
    // Todo
    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try {
//            String title = sbn.getNotification().extras.getString("android.title");
//            CharSequence contentCs = sbn.getNotification().extras.getCharSequence("android.text");
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
