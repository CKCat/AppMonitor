package com.cat.appmonitor.hook.file;

import android.app.AndroidAppHelper;
import android.content.Context;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;
import com.cat.appmonitor.util.Utils;
import com.j256.simplemagic.ContentInfo;
import com.j256.simplemagic.ContentInfoUtil;

import java.io.File;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XFile {
    private static final String className = "java.io.File";
    private static XFile xFile;

    public static XFile getInstance() {
        if (xFile == null) {
            xFile = new XFile();
        }
        return xFile;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {

        hookDelete(packageParam);
    }
    public void hookDelete(XC_LoadPackage.LoadPackageParam packageParam){

        // public boolean delete()
        XposedHelpers.findAndHookMethod(className, packageParam.classLoader,
                "delete", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                File file = (File) param.thisObject;
                String callRef = Stack.getCallRef();

                // 过滤目录、不存在、以及.bak文件
                if (!file.exists() || file.isDirectory()){
                    return;
                }
                if (file.getName().endsWith(".bak"))
                    return;

                String log = Logger.tolog("File.delete()",
                        "filePath: " + file.getAbsolutePath(), callRef, false);

                Context context = AndroidAppHelper.currentApplication();
                Logger.tofile(context, log);

                // 将一些常规文件写入保存起来
                ContentInfoUtil util = new ContentInfoUtil();
                ContentInfo info = util.findMatch(file);
                if (info != null){
                    Utils.writeFile(context, file.getAbsolutePath());
                }

            }
        });
    }
}


//    //private void open(String name)
//    XposedHelpers.findAndHookMethod(FileInputStream.class.getName(), packageParam.classLoader,
//        "open", String.class, new XC_MethodHook() {
//            @Override
//            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
//                String name = (String) param.args[0];
//
//                Log.d(Global.TAG, "afterHookedMethod: open " + name);
//                File file = new File(name);
//                FileType fileType = FileTypeJudge.getType(file.getAbsolutePath());
//                if (fileType == FileType.dex || fileType==FileType.zip){
//                    Utils.writeFile(packageParam.packageName, name);
//                }
//                //super.afterHookedMethod(param);
//            }
//        });
