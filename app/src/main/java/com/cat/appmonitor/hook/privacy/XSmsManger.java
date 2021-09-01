package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.app.PendingIntent;
import android.content.Context;
import android.telephony.SmsManager;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import java.util.ArrayList;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;


public class XSmsManger{
    private static final String className = SmsManager.class.getName();
    private static XSmsManger xSmsManger;

    public static XSmsManger getInstance() {
        if (xSmsManger == null) {
            xSmsManger = new XSmsManger();
        }
        return xSmsManger;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "sendTextMessage", String.class, String.class, String.class,
                PendingIntent.class, PendingIntent.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {

                        String number = param.args[0].toString();
                        String body = param.args[2].toString();

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("sendTextMessage()",
                                "address : " + number + "; body : " + body, callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }

                });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "sendMultipartTextMessage", String.class, String.class,
                ArrayList.class, ArrayList.class, ArrayList.class,
                new XC_MethodHook() {

                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        String number = param.args[0].toString();
                        ArrayList<String> body = (ArrayList) param.args[2];
                        String callRef = Stack.getCallRef();
                        StringBuilder msg = new StringBuilder();
                        for (String str : body) {
                            msg.append(str);
                        }

                        String log = Logger.tolog("sendMultipartTextMessage()",
                                "address: " + number + "; body: " + msg, callRef, true);
                        Context context = AndroidAppHelper.currentApplication();

                        Logger.tofile(context, log);
                    }

                });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "sendDataMessage", String.class, String.class, short.class,
                byte[].class, PendingIntent.class, PendingIntent.class,
                new XC_MethodHook() {

                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {

                        String number = param.args[0].toString();
                        byte[] body = (byte[]) param.args[3];
                        String msg = new String(body);
                        String callRef = Stack.getCallRef();

                        String log = Logger.tolog("sendDataMessage()",
                                "address : " + number + "; body : " + msg, callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);

                    }

                });

    }
}
