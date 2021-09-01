package com.cat.appmonitor.hook.View;

import android.app.AndroidAppHelper;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public class XNotificationManager {

    private static final String className = NotificationManager.class.getName();
    private static XNotificationManager classLoadHook;

    public static XNotificationManager getInstance() {
        if (classLoadHook == null) {
            classLoadHook = new XNotificationManager();
        }
        return classLoadHook;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "notify",
                int.class, Notification.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        String notificationName = param.args[1].toString();
                        String callRef = Stack.getCallRef();

                        String log = Logger.tolog("NotificationManager.notify()", "Notification :" + notificationName, callRef, false);
                        Context context = AndroidAppHelper.currentApplication();

                        Logger.tofile(context, log);
                    }
                });
    }

}
