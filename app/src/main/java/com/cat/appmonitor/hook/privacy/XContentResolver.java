package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;



public class XContentResolver {

    private static final String className = "android.content.ContentResolver";
    private static final String[] privacyUris = {
            "content://com.android.contacts",
            "content://sms",
            "content://mms-sms",
            "content://contacts/",
            "content://com.android.contacts",
            "content://call_log",
            "content://telephony",
            "content://browser/bookmarks"};

    private static XContentResolver xContentResolver;

    public static XContentResolver getInstance() {
        if (xContentResolver == null) {
            xContentResolver = new XContentResolver();
        }
        return xContentResolver;
    }

    private boolean isUriAvailable(String uri) {
        String url = uri.toLowerCase();
        for (String uris : privacyUris) {
            if (url.contains(uris)) {
                return true;
            }
        }
        return false;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "query",
                Uri.class, String[].class, String.class, String[].class,
                String.class, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        String uri = param.args[0].toString();
                        String selection = "";
                        if (param.args[2] != null) {
                            selection = (String) param.args[2];
                        }

                        StringBuilder params = new StringBuilder();
                        if (isUriAvailable(uri)) {
                            params.append("[#queryUri#]: ").append(uri);

                        } else {
                            params.append("queryUri: ").append(uri);
                        }
                        if (!selection.equals("")){
                            params.append("; selection:").append(selection);
                        }

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("ContentResolver.query()",
                                params.toString(), callRef, true);
                        Logger.tofile(context, log);
                    }
                });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "insert",
                Uri.class, ContentValues.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String uri = (String) param.args[0];
                        String value = (String) param.args[1];

                        StringBuilder params = new StringBuilder();
                        if (isUriAvailable(uri)) {
                            params.append("[#insertUri#]: ").append(uri);
                        } else {
                            params.append("insertUri:").append(uri);

                        }
                        params.append("; value: ").append(value);

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("ContentResolver.insert()",
                                params.toString(), callRef, true);
                        Logger.tofile(context, log);
                    }
                });

        XposedHelpers.findAndHookMethod(className, packageParam.classLoader, "delete",
                Uri.class, String.class, String[].class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String uri = (String) param.args[0];
                        String where = (String) param.args[1];
                        String selection = (String) param.args[2];

                        StringBuilder params = new StringBuilder();
                        if (isUriAvailable(uri)) {
                            params.append("[#deleteUri#]: ").append(uri);

                        } else {
                            params.append("deleteUri: ").append(uri);
                        }
                        params.append("; where: ").append(where).append("; selection: ").append(selection);

                        Context context = AndroidAppHelper.currentApplication();
                        String callRef = Stack.getCallRef();
                        String log = Logger.tolog("ContentResolver.delete()",
                                params.toString(), callRef, true);
                        Logger.tofile(context, log);
                    }
                });
    }

}

