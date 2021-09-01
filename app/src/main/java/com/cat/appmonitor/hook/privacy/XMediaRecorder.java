package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XMediaRecorder{

    private static final String className = "android.media.MediaRecorder";
    private static XMediaRecorder xMediaRecorder;

    public static XMediaRecorder getInstance() {
        if (xMediaRecorder == null) {
            xMediaRecorder = new XMediaRecorder();
        }
        return xMediaRecorder;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {
        try{
            XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "start", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("MediaRecorder.start()",
                            "", callRef, true);
                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });

            Class<?> aClass = XposedHelpers.findClass(className, packageParam.classLoader);
            XposedBridge.hookAllMethods(aClass, "setOutputFile", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {

                    // 禁用录音
                    param.args[0] = null;

                    String callRef = Stack.getCallRef();
                    Context context = AndroidAppHelper.currentApplication();
                    String log = Logger.tolog("MediaRecorder.setOutputFile()",
                            "禁止录音", callRef, true);
                    Logger.tofile(context, log);
                }
            });
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
