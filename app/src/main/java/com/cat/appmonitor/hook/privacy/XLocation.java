package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.Context;
import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XLocation {
    private static final String className = "android.location.Location";
    public static XLocation xLocation = null;

    public static XLocation getInstance() {
        if (xLocation == null) {
            xLocation = new XLocation();
        }
        return xLocation;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try {
            hookGetLatitude(packageParam);
            hookGetLongitude(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void hookGetLatitude (XC_LoadPackage.LoadPackageParam packageParam){
        // public double getLatitude ()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getLatitude", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        param.setResult(0);

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("getLatitude()",
                                "", callRef, true);
                        Logger.tofile(context, log);

                    }
                });
    }

    public void hookGetLongitude (XC_LoadPackage.LoadPackageParam packageParam){
        // public double getLongitude ()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getLongitude", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(0);

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("getLongitude()",
                                "", callRef, true);
                        Logger.tofile(context, log);

                    }

                });
    }
}
