package com.cat.appmonitor.util;

import android.content.Context;

import com.cat.appmonitor.Config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static android.content.Context.MODE_PRIVATE;
import static android.os.ParcelFileDescriptor.MODE_WORLD_WRITEABLE;

public class Utils {
    
    public static String getSystemTime(){
        SimpleDateFormat sDateFormat = new SimpleDateFormat("yyyy/MM/dd----hh:mm:ss", Locale.getDefault());
        Date date = new Date(System.currentTimeMillis());
        String dateTime = sDateFormat.format(date);
        return dateTime;
    }
    public static String getFileMD5(File file) {
        if (!file.isFile()) {
            return null;
        }
        MessageDigest digest = null;
        FileInputStream in = null;
        byte buffer[] = new byte[1024];
        int len;
        try {
            digest = MessageDigest.getInstance("MD5");
            in = new FileInputStream(file);
            while ((len = in.read(buffer, 0, 1024)) != -1) {
                digest.update(buffer, 0, len);
            }
            in.close();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return bytesToHexString(digest.digest());
    }

    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (int i = 0; i < src.length; i++) {
            int v = src[i] & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }
    //写log文件
    public static void writeLog(Context context, String log){
        try {
            File app_AppMonitor = context.getDir("AppMonitor", MODE_PRIVATE);
            String FilePath = app_AppMonitor.getAbsolutePath() + File.separator +  Config.LOG_FILE;
            FileIOUtils.writeFileFromString(FilePath, log + "\r\n", true);
        }catch (Exception e){
            e.printStackTrace();
        }


    }

    //写文件
    public static void writeFile(Context context, String filePath){
        try {
            File file = new File(filePath);
            String md5 = getFileMD5(file);
            File app_AppMonitor = context.getDir("AppMonitor", MODE_PRIVATE);
            String outDir = app_AppMonitor.getAbsolutePath();
            String[] files = filePath.split("/");
            String name = "-";
            if (files.length > 0){
                name += files[files.length-1];
            }
            String outPath = outDir  + File.separator+ "files" + File.separator + md5 + name;

            // 避免重复写入相同文件
            if (new File(outPath).exists()) {
                return;
            }
            InputStream in = new FileInputStream(filePath);
            FileIOUtils.writeFileFromIS(outPath, in);
//            out = new FileOutputStream(outPath);
//            byte[] buf = new byte[1024];
//            int len;
//            while ((len = in.read(buf)) > 0) {
//                out.write(buf, 0, len);
//            }
//            in.close();
//            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static String getCall(String callRef){
        String[] clsss = callRef.split(" <- ");
        return clsss[1];
    }

    public static String getClsName(String Call){
        String method = getMethodName(Call);
        return Call.substring(0, Call.length() - method.length()-1);
    }

    public static String getMethodName(String Call){
        String[] method = Call.split("\\.");
        return method[method.length - 1];
    }

    public static String getRetString(InputStream is) {
        String buf;
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "utf-8"));
            StringBuilder sb = new StringBuilder();
            String line = "";
            while ((line = reader.readLine()) != null) {
                sb.append(line + "\n");
            }
            is.close();
            buf = sb.toString();
            return buf;

        } catch (Exception e) {
            return null;
        }
    }

}
