package com.cat.appmonitor.hook.other;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.util.Log;

import com.cat.appmonitor.Config;
import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XString{
	private static final String className = "java.lang.String";
	private static XString classLoadHook;

	public static XString getInstance() {
		if (classLoadHook == null) {
			classLoadHook = new XString();
		}
		return classLoadHook;
	}

	public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try{
            hookReplace(packageParam);
            hookSplit(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }

	}

	public boolean isBreak(String org){
        if (org.equals("zh-Hans-CN,en-US") || org.equals("settings") || org.isEmpty()
                || org.contains("com.j256.simplemagic"))
            return true;
        return false;
    }
    public void hookReplace(XC_LoadPackage.LoadPackageParam packageParam){

        //public String replace(CharSequence target, CharSequence replacement)
        // public String replace(char oldChar, char newChar)
        XposedBridge.hookAllMethods(String.class, "replace", new XC_MethodHook() {

                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {

                        String str = (String)param.thisObject;
                        String result = (String)param.getResult();

                        if (isBreak(str))
                            return;
                        String callRef = Stack.getCallRef();
                        if (callRef.contains("com.j256.simplemagic") || callRef.isEmpty()
                                || callRef.contains("m1.afterHookedMethod") )
                            return;

                        String log = Logger.tolog("replace()",
                                "original: " + str,  result, callRef, false);
                        Context context = AndroidAppHelper.currentApplication();
                        Logger.tofile(context, log);
                    }
                });
    }


    public void hookSplit(XC_LoadPackage.LoadPackageParam packageParam){
        // split
        XposedBridge.hookAllMethods(String.class, "split", new XC_MethodHook(){
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {

                String org = (String)param.thisObject;
                if (isBreak(org))
                    return;

                String callRef = Stack.getCallRef();
                if (callRef.contains("com.j256.simplemagic") || callRef.isEmpty()
                        || callRef.contains("m1.afterHookedMethod"))
                    return;

                String params = "";
                if (param.args.length == 2){
                    // String[] split(String params, int limit)
                    String regex = (String)param.args[0];
                    int limit = (int)param.args[1];
                    params = "regex: "+ regex + "; limit: " + limit;
                }else {
                    // String[] split(String regex)
                    String regex = (String)param.args[0];
                    params = "regex: "+ regex;
                }

                String log = Logger.tolog("split()",
                        params, org, callRef, false);
                Context context = AndroidAppHelper.currentApplication();
                Logger.tofile(context, log);

            }
        });
    }
}
