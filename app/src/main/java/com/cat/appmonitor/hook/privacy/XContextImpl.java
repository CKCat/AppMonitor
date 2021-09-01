package com.cat.appmonitor.hook.privacy;


import android.app.AndroidAppHelper;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;
import java.util.Iterator;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XContextImpl {

    private static final String className = "android.app.ContextImpl";
    private static XContextImpl classLoadHook;

    public static XContextImpl getInstance() {
        if (classLoadHook == null) {
            classLoadHook = new XContextImpl();
        }
        return classLoadHook;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try {
            hookRegisterReceiver(packageParam);
            hookStartService(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    // public ComponentName startForegroundService(Intent service)
    //public ComponentName startService(Intent service)
    public void hookStartService(XC_LoadPackage.LoadPackageParam packageParam){
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "startService",
            Intent.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {

                    Intent intent = (Intent)param.args[0];
                    ComponentName componentName = intent.getComponent();
                    String clazz = "";
                    if (componentName != null)
                        clazz = componentName.getClassName();

                    StringBuilder params = new StringBuilder();
                    params.append("Service: ").append(clazz);

                    String callRef = Stack.getCallRef();

                    Context context = AndroidAppHelper.currentApplication();
                    String log = Logger.tolog("startService()", params.toString(), callRef, false);
                    Logger.tofile(context, log);
                }
            });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "startForegroundService",
                Intent.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        Intent intent = (Intent)param.args[0];
                        ComponentName componentName = intent.getComponent();
                        String clazz = "";
                        if (componentName != null)
                            clazz = componentName.getClassName();
                        StringBuilder params = new StringBuilder();
                        params.append("Service: ").append(clazz);

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("startForegroundService()", params.toString(), callRef, false);
                        Logger.tofile(context, log);
                    }
                });
    }

    public void hookRegisterReceiver(XC_LoadPackage.LoadPackageParam packageParam){
        // registerReceiver(BroadcastReceiver receiver, IntentFilter filter)
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "registerReceiver",
                BroadcastReceiver.class, IntentFilter.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        String receiverName = param.args[0].getClass().toString();
                        IntentFilter intentFilter = (IntentFilter)param.args[1];

                        StringBuilder actions = new StringBuilder();
                        Iterator<String> iterator = intentFilter.actionsIterator();
                        while (iterator.hasNext()){
                            actions.append(iterator.next()).append(", ");
                        }

                        StringBuilder params = new StringBuilder();
                        params.append("register name: ").append(receiverName).append("; actions: ").append(actions);

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("registerReceiver()", params.toString(), callRef, false);
                        Logger.tofile(context, log);
                    }
                });
    }

}

