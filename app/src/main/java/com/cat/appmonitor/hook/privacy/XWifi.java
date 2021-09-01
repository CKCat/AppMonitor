package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XWifi {
    private static final String className = "android.net.wifi.WifiManager";
    public static XWifi xWifi = null;

    public static XWifi getInstance() {
        if (xWifi == null) {
            xWifi = new XWifi();
        }
        return xWifi;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try {
            hookGetScanResults(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void hookGetScanResults (XC_LoadPackage.LoadPackageParam packageParam){
        // public List<ScanResult> getScanResults ()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getScanResults", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        param.setResult(null);

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("getScanResults()",
                                "", callRef, true);
                        Logger.tofile(context, log);

                    }
                });
    }

}

