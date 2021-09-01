package com.cat.appmonitor.hook.file;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XRes {
    /*
    * android.content.res.AssetManager
    * android.content.res.Resources
    * */

    private static XRes xRes;

    public static XRes getInstance() {
        if (xRes == null) {
            xRes = new XRes();
        }
        return xRes;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try{
            // AssetManager
            hookOpen(packageParam);
            hookOpenFd(packageParam);
            hookOpenNonAssetFd(packageParam);

            // Resources
            hookOpenRawResource(packageParam);
            hookOpenRawResourceFd(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void hookOpen(XC_LoadPackage.LoadPackageParam packageParam){
        // InputStream open(String fileName)
        // public InputStream open (String fileName, int accessMode)
        XposedHelpers.findAndHookMethod(AssetManager.class, "open",
                String.class, int.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        Context context = AndroidAppHelper.currentApplication();
                        String fileName = (String) param.args[0];
                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("AssetManager.open()",
                                "fileName: " + fileName, callRef, false);

                        Logger.tofile(context, log);
                    }
                });
    }


    public void hookOpenFd(XC_LoadPackage.LoadPackageParam packageParam){

        // public AssetFileDescriptor openFd (String fileName)
        XposedHelpers.findAndHookMethod(AssetManager.class, "openFd",
                String.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        Context context = AndroidAppHelper.currentApplication();
                        String fileName = (String) param.args[0];
                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("AssetManager.openFd()",
                                "fileName: " + fileName, callRef, false);

                        Logger.tofile(context, log);
                    }
                });
    }


    public void hookOpenNonAssetFd(XC_LoadPackage.LoadPackageParam packageParam){

        // public AssetFileDescriptor openNonAssetFd (String fileName)
        // public AssetFileDescriptor openNonAssetFd (int cookie, String fileName)
        XposedHelpers.findAndHookMethod(AssetManager.class, "openNonAssetFd", int.class, String.class
                , new XC_MethodHook() {

            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                String fileName = (String) param.args[1];

                String callRef = Stack.getCallRef();
                String log = Logger.tolog("AssetManager.openNonAssetFd()",
                        "fileName: " + fileName,  callRef, false);
                Context context = AndroidAppHelper.currentApplication();
                Logger.tofile(context, log);
            }
        });

    }

    public void hookOpenRawResource(XC_LoadPackage.LoadPackageParam packageParam){

        // public InputStream openRawResource(@RawRes int id)
        // public InputStream openRawResource(@RawRes int id, TypedValue value)
        XposedBridge.hookAllMethods(Resources.class,  "openRawResource", new XC_MethodHook() {

                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {

                        int id = (int) param.args[0];

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("Resources.openRawResource()",
                                "RawResId: " + id,  callRef, false);

                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }


    public void hookOpenRawResourceFd(XC_LoadPackage.LoadPackageParam packageParam){

        // public AssetFileDescriptor openRawResourceFd(@RawRes int id)
        XposedBridge.hookAllMethods(Resources.class, "openRawResourceFd",
                new XC_MethodHook() {

                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {

                        int id = (int) param.args[0];

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("Resources.openRawResourceFd()",
                                "RawResId: " + id,  callRef, false);

                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }
}
