package com.cat.appmonitor.hook;

import android.app.Application;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.util.Log;

import com.cat.appmonitor.Config;
import com.cat.appmonitor.hook.View.XIntent;
import com.cat.appmonitor.hook.View.XNotificationManager;
import com.cat.appmonitor.hook.View.XViewGroup;
import com.cat.appmonitor.hook.file.XDexClassLoader;
import com.cat.appmonitor.hook.file.XFile;
import com.cat.appmonitor.hook.file.XRes;
import com.cat.appmonitor.hook.net.XGetProperty;
import com.cat.appmonitor.hook.net.XHttpHook;
import com.cat.appmonitor.hook.net.XSocket;
import com.cat.appmonitor.hook.net.XWebView;
import com.cat.appmonitor.hook.other.XApplicationPackageManager;
import com.cat.appmonitor.hook.other.XBroadcastReceiver;
import com.cat.appmonitor.hook.other.XClass;
import com.cat.appmonitor.hook.other.XCryptor;
import com.cat.appmonitor.hook.other.XProcessBuilder;
import com.cat.appmonitor.hook.other.XRuntime;
import com.cat.appmonitor.hook.other.XString;
import com.cat.appmonitor.hook.privacy.XAudioRecord;
import com.cat.appmonitor.hook.privacy.XCamera;
import com.cat.appmonitor.hook.privacy.XClipboardManager;
import com.cat.appmonitor.hook.privacy.XContentResolver;
import com.cat.appmonitor.hook.privacy.XContext;
import com.cat.appmonitor.hook.privacy.XContextImpl;
import com.cat.appmonitor.hook.privacy.XLocation;
import com.cat.appmonitor.hook.privacy.XMediaRecorder;
import com.cat.appmonitor.hook.privacy.XSmsManger;
import com.cat.appmonitor.hook.privacy.XSmsMessage;
import com.cat.appmonitor.hook.privacy.XTelephoneyManager;
import com.cat.appmonitor.hook.privacy.XWifi;
import com.cat.appmonitor.util.FileIOUtils;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import static com.cat.appmonitor.Config.SD_SETTING_FILE;
import static com.cat.appmonitor.Config.SETTING_FILE;

public class MainHook implements IXposedHookLoadPackage {

    public Set<String> appList;

    private Set<String> getHookPkg(){
        XSharedPreferences pkgsPref = new XSharedPreferences("com.cat.appmonitor", "pkgs");
        return pkgsPref.getStringSet("pkgs", null);
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {

        // 排除系统应用
        if (loadPackageParam.appInfo == null ||
                (loadPackageParam.appInfo.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) == 1) {
            return;
        }

        //忽略自身
        if (loadPackageParam.packageName.equals(Config.PACKAGE_NAME)){
            return;
        }

        //加载配置文件
//        File xposedSettingsFile = null;
//        Set<String> appList = null;
//        do {
//            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                // 检查/data/local/tmp/
//                xposedSettingsFile = new File(SETTING_FILE);
//                if (xposedSettingsFile.exists() && xposedSettingsFile.canRead()){
//                    XposedBridge.log("handleLoadPackage: 配置文件为: " + SETTING_FILE);
//                    Log.d(Config.TAG, "handleLoadPackage: 配置文件为: " + SETTING_FILE );
//                    break;
//                }
//            }else {
//                appList = new XSharedPreferences(Config.PACKAGE_NAME, "pkgs").getStringSet("pkgs", null);
//                break;
//            }
//
//            // 检查sd卡存储
//            xposedSettingsFile = new File(SD_SETTING_FILE);
//            if (xposedSettingsFile.exists() && xposedSettingsFile.canRead()){
//                XposedBridge.log("handleLoadPackage 配置文件为: " + SD_SETTING_FILE);
//                Log.d(Config.TAG, "handleLoadPackage 配置文件为: " + SD_SETTING_FILE );
//                break;
//            }
//            xposedSettingsFile = null;
//        } while (false);
//
//        XposedBridge.log(loadPackageParam.packageName);
//
//        if (appList == null){
//            if (xposedSettingsFile == null) {
//                Log.e(Config.TAG, "handleLoadPackage: 暂无Hook应用");
//                return;
//            }
//            //读取配置文件
//            String xposedSettingsFileContent = null;
//            try {
//                xposedSettingsFileContent = FileIOUtils.readFile2String(xposedSettingsFile);
//                XposedBridge.log("Hook " + xposedSettingsFileContent);
//            } catch (Throwable throwable) {
//                Log.e(Config.TAG, "handleLoadPackage: " + throwable.getMessage(), throwable);
//                return;
//            }
//            if (xposedSettingsFileContent == null || xposedSettingsFileContent.isEmpty()) {
//                Log.w(Config.TAG, "handleLoadPackage: xposedSettingsFileContent == null");
//                return;
//            }
//            //判断是否需要hook
//            appList = new HashSet<String>();
//            String[] pkgs = xposedSettingsFileContent.split("\n");
//            for (String app: pkgs){
//                appList.add(app);
//            }
//        }
//        XposedBridge.log("pkgs " + appList.toString() + " " + loadPackageParam.packageName);
//        if (!appList.contains(loadPackageParam.packageName)) {
//            return;
//        }

        Log.d(Config.TAG, "handleLoadPackage Hook " + loadPackageParam.packageName);

        XposedBridge.log(loadPackageParam.packageName);

        //NET
        XHttpHook.getInstance().hook(loadPackageParam);
        XGetProperty.getInstance().hook(loadPackageParam);
        // XSocket.getInstance().hook(loadPackageParam);

        //File
        XFile.getInstance().hook(loadPackageParam);
        XRes.getInstance().hook(loadPackageParam);
        XDexClassLoader.getInstance().hook(loadPackageParam);

        //Privacy
        XAudioRecord.getInstance().hook(loadPackageParam);
        XCamera.getInstance().hook(loadPackageParam);
        XClipboardManager.getInstance().hook(loadPackageParam);
        XContentResolver.getInstance().hook(loadPackageParam);
        XContext.getInstance().hook(loadPackageParam);
        XContextImpl.getInstance().hook(loadPackageParam);
        XLocation.getInstance().hook(loadPackageParam);
        XMediaRecorder.getInstance().hook(loadPackageParam);
        XSmsManger.getInstance().hook(loadPackageParam);
        XSmsMessage.getInstance().hook(loadPackageParam);
        XTelephoneyManager.getInstance().hook(loadPackageParam);
        XWifi.getInstance().hook(loadPackageParam);

        //other
        XApplicationPackageManager.getInstance().hook(loadPackageParam);
        XBroadcastReceiver.getInstance().hook(loadPackageParam);
        XCryptor.getInstance().hook(loadPackageParam);
        XProcessBuilder.getInstance().hook(loadPackageParam);
        XRuntime.getInstance().hook(loadPackageParam);
        XString.getInstance().hook(loadPackageParam);
    }
}
