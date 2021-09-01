package com.cat.appmonitor.hook.other;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;
import com.cat.appmonitor.util.Utils;

import java.io.File;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XRuntime{

    private static final String className = "java.lang.Runtime";
    private static XRuntime classLoadHook;

    public static XRuntime getInstance() {
        if (classLoadHook == null) {
            classLoadHook = new XRuntime();
        }
        return classLoadHook;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {

        hookExec(packageParam);

        // android 9 以上的版本没有 doLoad 方法了，nativeLoad可以覆盖更多版本
        hookNativeLoad(packageParam);

    }

    public void hookNativeLoad(XC_LoadPackage.LoadPackageParam packageParam){

        // private static native String nativeLoad(String filename, ClassLoader loader);
        XposedHelpers.findAndHookMethod(Runtime.class.getName(), packageParam.classLoader,
                "nativeLoad", String.class, ClassLoader.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        super.beforeHookedMethod(param);
                        Context context = AndroidAppHelper.currentApplication();
                        String soName = (String) param.args[0];

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("Runtime.nativeLoad()", soName, callRef, true);
                        Logger.tofile(context, log);

                        if (new File(soName).exists()){
                            Utils.writeFile(context, soName);
                        }
                    }
                });
    }

    public void hookExec(XC_LoadPackage.LoadPackageParam packageParam){

        // Process exec(String[] cmdarray, String[] envp, File dir)
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "exec",
                String[].class, String[].class, File.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        String[] prog = (String[]) param.args[0];
                        String cmd = "";
                        for (String str : prog) {
                            cmd += str;
                            cmd += " ";
                        }

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("Runtime.exec()", "cmd: " + cmd, callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }


}
