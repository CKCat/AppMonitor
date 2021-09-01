package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XAudioRecord{

    private static final String className = "android.media.AudioRecord";
    private static XAudioRecord xAudioRecord;

    public static XAudioRecord getInstance() {
        if (xAudioRecord == null) {
            xAudioRecord = new XAudioRecord();
        }
        return xAudioRecord;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {

        hookRecord(packageParam);
    }

    private void hookRecord(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            XposedHelpers.findAndHookMethod(className, loadPackageParam.classLoader,
                    "startRecording", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {

                    String callRef = Stack.getCallRef();
                    Context context = AndroidAppHelper.currentApplication();

                    String log = Logger.tolog("AudioRecord.startRecording()",
                            "", callRef, true);
                    Logger.tofile(context, log);
                }
            });

        }catch (Exception e){

        }
    }

}


