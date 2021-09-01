package com.cat.appmonitor.hook.other;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XBroadcastReceiver{
	private static final String className = "android.content.BroadcastReceiver";
	private static XBroadcastReceiver xBroadcastReceiver;

	public static XBroadcastReceiver getInstance() {
		if (xBroadcastReceiver == null) {
			xBroadcastReceiver = new XBroadcastReceiver();
		}
		return xBroadcastReceiver;
	}

	public void hook(XC_LoadPackage.LoadPackageParam packageParam) {

		XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
				"abortBroadcast", new XC_MethodHook() {
					@Override
					protected void afterHookedMethod(MethodHookParam param) {

						String callRef = Stack.getCallRef();
						String log = Logger.tolog("abortBroadcast()", "", callRef, false);
						Context context = AndroidAppHelper.currentApplication();

						Logger.tofile(context, log);
					}
				});
	}
}
