package com.cat.appmonitor.hook.other;

import android.app.AndroidAppHelper;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;


public class XApplicationPackageManager{

    private static final String className = "android.app.ApplicationPackageManager";
    private static XApplicationPackageManager classLoadHook;

    public static XApplicationPackageManager getInstance() {
        if (classLoadHook == null) {
            classLoadHook = new XApplicationPackageManager();
        }
        return classLoadHook;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try{
            hookGetInstalledPackages(packageParam);
            hookSetComponentEnabledSetting(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void hookGetInstalledPackages(XC_LoadPackage.LoadPackageParam packageParam){
        //public abstract List<PackageInfo> getInstalledPackages (int flags)
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getInstalledPackages", int.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        List<ApplicationInfo> applicationInfos = new ArrayList<>();
                        param.setResult(applicationInfos);

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("getInstalledPackages()",
                                "", callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });

        // public abstract List<ApplicationInfo> getInstalledApplications (int flags)
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getInstalledApplications", int.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        List<ApplicationInfo> applicationInfos = new ArrayList<>();
                        param.setResult(applicationInfos);

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("getInstalledApplications()",
                                "", callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }

    public void hookSetComponentEnabledSetting(XC_LoadPackage.LoadPackageParam packageParam){
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "setComponentEnabledSetting", ComponentName.class, int.class,
                int.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        int state = (Integer) param.args[1];
                        //当state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED 则隐藏图标
                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("setComponentEnabledSetting()",
                                "state: " + state, callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.log(log);
                        Logger.tofile(context, log);
                    }
                });
    }
}
