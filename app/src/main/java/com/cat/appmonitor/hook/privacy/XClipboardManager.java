package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.ClipData;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XClipboardManager{

    private static final String className = "android.content.ClipboardManager";
    private static XClipboardManager xClipboardManager = null;

    public static XClipboardManager getInstance() {
        if (xClipboardManager == null) {
            xClipboardManager = new XClipboardManager();
        }
        return xClipboardManager;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {

        //setPrimaryClip(ClipData clip)
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
            "setPrimaryClip", ClipData.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {

                    ClipData clipData = (ClipData)param.args[0];
                    String text = clipData.getItemAt(0).getText().toString();

                    //写入log文件
                    String callRef = Stack.getCallRef();
                    Context context = AndroidAppHelper.currentApplication();
                    String log = Logger.tolog("setPrimaryClip()",
                            "Text : " + text, callRef, true);

                    Logger.tofile(context, log);
                }
            });

        //getPrimaryClip()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getPrimaryClip", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {

                        ClipData clipData = (ClipData)param.getResult();
                        String text = clipData.getItemAt(0).getText().toString();
                        Context context = AndroidAppHelper.currentApplication();

                        //写入log文件
                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("getPrimaryClip()",
                                "Text : " + text, callRef, true);

                        Logger.tofile(context, log);
                    }
                });

    }
}
