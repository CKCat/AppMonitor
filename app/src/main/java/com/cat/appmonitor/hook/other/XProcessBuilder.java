package com.cat.appmonitor.hook.other;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;
import com.cat.appmonitor.util.Utils;

import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XProcessBuilder {

    private static final String className = "java.lang.ProcessBuilder";
    private static XProcessBuilder classLoadHook;

    public static XProcessBuilder getInstance() {
        if (classLoadHook == null) {
            classLoadHook = new XProcessBuilder();
        }
        return classLoadHook;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "start",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String time = Utils.getSystemTime();

                        ProcessBuilder pb = (ProcessBuilder) param.thisObject;
                        List<String> cmds = pb.command();
                        StringBuilder cmdSb = new StringBuilder();
                        for (int i = 0; i < cmds.size(); i++) {
                            cmdSb.append(cmds.get(i) + " ");
                        }

                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("ProcessBuilder.start()",
                                "cmd: " + cmdSb.toString(), callRef, true);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }

}
