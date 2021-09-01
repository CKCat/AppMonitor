package com.cat.appmonitor.util;

import android.content.Context;
import android.util.Log;

import com.cat.appmonitor.Config;

import org.json.JSONObject;


public class Logger {


    public static final String TAG = "AppMonitor";

    public static void log(String str) {
        Log.d(TAG, str);
    }

    public static void tofile(Context context, String str) {
        Log.d(TAG, str);
        Utils.writeLog(context, str);
    }

    public static String tolog(String method, String params,
                               String callRef, boolean priority) {
        try {
            String time = Utils.getSystemTime();
            JSONObject json = new JSONObject();
            json.put("time", time);
            json.put("priority", priority);
            json.put("fuction", method);
            json.put("param", params);
            json.put("callback", callRef);
            return json.toString();

        }catch (Exception e){
            e.printStackTrace();
        }
        return "";
    }

    public static String tolog(String method, String params, String result,
                               String callRef, boolean priority) {
        try {
            String time = Utils.getSystemTime();
            JSONObject json = new JSONObject();
            json.put("time", time);
            json.put("priority", priority);
            json.put("fuction", method);
            json.put("param", params);
            json.put("result", result);
            json.put("callback", callRef);
            return json.toString();

        }catch (Exception e){
            e.printStackTrace();
        }
        return "";
    }

}
