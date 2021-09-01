package com.cat.appmonitor.hook.other;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XClass{
    private static final String className = "java.lang.Class";
    private static XClass classLoadHook;

    public static XClass getInstance() {
        if (classLoadHook == null) {
            classLoadHook = new XClass();
        }
        return classLoadHook;
    }

    public void hook( XC_LoadPackage.LoadPackageParam packageParam) {

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "forName",
                String.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String name = (String) param.args[0];
                        String callRef = Stack.getCallRef();

                        //写入log文件
                        String log = Logger.tolog("forName()",
                                "name : " + name, callRef, false);
                        Context context = AndroidAppHelper.currentApplication();

                        Logger.tofile(context, log);

                    }
                });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "getMethod",
                String.class, Class[].class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String callRef = Stack.getCallRef();
                        if (callRef.contains("m1.afterHookedMethod"))
                            return;

                        String name = (String) param.args[0];
                        Object obj = param.args[1];
                        String classname = "";
                        if (obj instanceof Class) {
                            classname = ((Class) obj).getName();
                        } else if (obj instanceof Class[] && ((Class[])obj).length > 0) {
                            classname = ((Class[])obj)[0].getName();
                        }
                        //写入log文件
                        String log = Logger.tolog("getMethod()",
                                "MethodName: " + name + "; ClassName: " + classname, callRef, false);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);

                    }
                });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "getDeclaredMethod",
                String.class, Class[].class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        String callRef = Stack.getCallRef();
                        if (callRef.contains("m1.afterHookedMethod"))
                            return;

                        String name = (String) param.args[0];
                        Object obj = param.args[1];
                        String classname = "";
                        if (obj instanceof Class) {
                            classname = ((Class) obj).getName();
                        } else if (obj instanceof Class[] && ((Class[])obj).length > 0) {
                            classname = ((Class[])obj)[0].getName();
                        }
                        //写入log文件
                        String log = Logger.tolog("getDeclaredMethod()",
                                "MethodName: " + name + "; ClassName: " + classname, callRef, false);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }

}
