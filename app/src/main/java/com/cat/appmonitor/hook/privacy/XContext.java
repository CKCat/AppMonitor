package com.cat.appmonitor.hook.privacy;


import android.app.AndroidAppHelper;
import android.content.Context;

import android.content.Intent;


import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;


import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XContext{

    private static final String className = "android.content.ContextWrapper";
    private static XContext xContext;

    public static XContext getInstance() {
        if (xContext == null) {
            xContext = new XContext();
        }
        return xContext;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "sendBroadcast",
                Intent.class, String.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        Intent intent = (Intent) param.args[0];
                        String receiverPermission = (String) param.args[1];
                        String callRef = Stack.getCallRef();

                        StringBuilder params = new StringBuilder();
                        params.append("acton: ").append(intent.getAction())
                                .append("; receiver permission: ").append(receiverPermission);

                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("sendBroadcast()", params.toString(), callRef, false);
                        Logger.tofile(context, log);
                    }
                });
    }

}

