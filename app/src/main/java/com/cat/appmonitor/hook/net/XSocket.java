package com.cat.appmonitor.hook.net;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.InputStreamCacher;
import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import java.io.InputStream;

import java.net.InetAddress;
import java.net.Socket;


import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import static com.cat.appmonitor.util.Utils.getRetString;

public class XSocket {
    private static final String className = "java.net.Socket";
    public static XSocket xSocket = null;

    public static XSocket getInstance() {
        if (xSocket == null) {
            xSocket = new XSocket();
        }
        return xSocket;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {
        try {
            hookGetInputStream(packageParam);
            hookGetOutputStream(packageParam);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void hookGetOutputStream (XC_LoadPackage.LoadPackageParam packageParam){
        // public OutputStream getOutputStream ()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getOutputStream", new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        Socket socket = (Socket) param.thisObject;
                        InetAddress inetAddress = socket.getInetAddress();
                        String host = inetAddress.getHostAddress();
                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("Socket.getOutputStream()",
                                "host: " + host, callRef, true);
                        Logger.tofile(context, log);

                    }
                });
    }

    public void hookGetInputStream (XC_LoadPackage.LoadPackageParam packageParam){
        // public InputStream getInputStream ()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "getInputStream", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Socket socket = (Socket) param.thisObject;
                        InetAddress inetAddress = socket.getInetAddress();
                        String host = inetAddress.getHostAddress();

                        //获取输入流，接收服务器发来的数据
                        InputStream is = (InputStream) param.getResult();
                        InputStreamCacher inputStreamCacher = new InputStreamCacher(is);
                        String data = getRetString(inputStreamCacher.getInputStream());

                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("Socket.getInputStream()",
                                "host: " + host, data, callRef, true);
                        Logger.tofile(context, log);
                        // 重新设置 InputStream
                        param.setResult(inputStreamCacher.getInputStream());
                    }

                });
    }
}
