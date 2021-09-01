package com.cat.appmonitor.hook.net;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.os.Build;

import com.cat.appmonitor.util.InputStreamCacher;
import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import static com.cat.appmonitor.util.Utils.getRetString;
import static de.robv.android.xposed.XposedHelpers.findAndHookMethod;

/**
 * Created by CKCat on 2019/1/10.
 */

public class XHttpHook {

    private static XHttpHook httpHookInstance;
    final int apiLevel = Build.VERSION.SDK_INT;

    public static XHttpHook getInstance() {
        if (httpHookInstance == null) {
            httpHookInstance = new XHttpHook();
        }
        return httpHookInstance;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try{
            // hookOpenConnection(packageParam);
            hookGetInputStream(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void hookOpenConnection(XC_LoadPackage.LoadPackageParam packageParam){
        //hook java.net.URL的openConnection方法
        findAndHookMethod("java.net.URL", packageParam.classLoader,
                "openConnection", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {

                URL url = (URL) param.thisObject;
                String callRef = Stack.getCallRef();
                Context context = AndroidAppHelper.currentApplication();
                String log = Logger.tolog("openConnection()",
                        url.toString(), callRef, true);
                Logger.tofile(context, log);

            }
        });
    }

    public void hookGetInputStream(XC_LoadPackage.LoadPackageParam packageParam){
        XC_MethodHook URLGetInputStreamHook = new XC_MethodHook() {

            protected void afterHookedMethod(MethodHookParam param){
                HttpURLConnection connection = (HttpURLConnection)param.thisObject;
                URL url = null;
                if (connection != null){
                    url = connection.getURL();
                }
                InputStream inputStream = (InputStream)param.getResult();
                InputStreamCacher inputStreamCacher = new InputStreamCacher(inputStream);

                String result = getRetString(inputStreamCacher.getInputStream());

                Context context = AndroidAppHelper.currentApplication();
                String callRef = Stack.getCallRef();
                String log = Logger.tolog("getInputStream()",
                        url.toString(), result, callRef, true);

                Logger.tofile(context, log);

                // 设置result
                param.setResult(inputStreamCacher.getInputStream());
            }
        };
        if (apiLevel >= 23) {
            XposedHelpers.findAndHookMethod("com.android.okhttp.internal.huc.HttpURLConnectionImpl",
                    packageParam.classLoader, "getInputStream", URLGetInputStreamHook);
        } else if (apiLevel >= 19) {
            XposedHelpers.findAndHookMethod("com.android.okhttp.internal.http.HttpURLConnectionImpl",
                    packageParam.classLoader, "getInputStream", URLGetInputStreamHook);
        } else {
            XposedHelpers.findAndHookMethod("libcore.net.http.HttpURLConnectionImpl",
                    packageParam.classLoader, "getInputStream", URLGetInputStreamHook);
        }

    }
}


//        //hook okhttp3.Request.Builder的url方法
//        try {
//            final Class<?> okHttpBuilder = XposedHelpers.findClass("okhttp3.Request.Builder", packageParam.classLoader);
//            findAndHookMethod(okHttpBuilder, "url", String.class, new XC_MethodHook() {
//                @Override
//                protected void afterHookedMethod(MethodHookParam param) {
//
//                    String url = (String)param.args[0];
//                    String callRef = Stack.getCallRef();
//                    String log = Logger.Tolog("okhttp3.Request.Builder.url()", url, callRef);
//
//                    Logger.log(log, packageParam.packageName);
//                    //HookUtils.HookSatckMethod(packageParam, callRef);
//                }
//            });
//
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//
//
//        try {
//            final Class<?> okHttpClient = XposedHelpers.findClass("com.squareup.okhttp.OkHttpClient", packageParam.classLoader);
//
//            findAndHookMethod(okHttpClient, "open", URI.class, new XC_MethodHook() {
//                @Override
//                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                    URI url = (URI)param.args[0];
//                    String callRef = Stack.getCallRef();
//                    String log = Logger.Tolog("com.squareup.okhttp.OkHttpClient.open()", url.toURL().toString(), callRef);
//
//                    Logger.log(log, packageParam.packageName);
//                }
//            });
//        } catch (XposedHelpers.ClassNotFoundError e) {
//            e.printStackTrace();
//        }
//
//        // NB: Same deal, but for OkHttp 2.x's async API
//        try {
//            final Class<?> okHttpClient = XposedHelpers.findClass("com.squareup.okhttp.Request.Builder", packageParam.classLoader);
//
//            findAndHookMethod(okHttpClient, "url", String.class, new XC_MethodHook() {
//                @Override
//                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                    String url = (String)param.args[0];
//                    String callRef = Stack.getCallRef();
//                    String log = Logger.Tolog("com.squareup.okhttp.Request.Builder.url()", url, callRef);
//
//                    Logger.log(log, packageParam.packageName);
//                }
//            });
//        }  catch (XposedHelpers.ClassNotFoundError e) {
//            e.printStackTrace();
//        }
//
//        // https://code.google.com/p/httpclientandroidlib, used in Instagram
//        try {
//            final Class<?> boyeHttpRequestBase = XposedHelpers.findClass("ch.boye.httpclientandroidlib.client.methods.HttpRequestBase", packageParam.classLoader);
//            findAndHookMethod(boyeHttpRequestBase, "setURI", URI.class, new XC_MethodHook() {
//                @Override
//                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                    URI url = (URI)param.args[0];
//                    String callRef = Stack.getCallRef();
//                    String log = Logger.Tolog("ch.boye.httpclientandroidlib.client.methods.HttpRequestBase.setURI()", url.toURL().toString(), callRef);
//
//                    Logger.log(log, packageParam.packageName);
//                }
//            });
//        }  catch (XposedHelpers.ClassNotFoundError e) {
//            e.printStackTrace();
//        }