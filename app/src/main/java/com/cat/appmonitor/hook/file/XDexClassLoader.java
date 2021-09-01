package com.cat.appmonitor.hook.file;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.os.Build;
import android.support.annotation.RequiresApi;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;
import com.cat.appmonitor.util.Utils;

import java.io.File;
import java.nio.ByteBuffer;

import dalvik.system.BaseDexClassLoader;
import dalvik.system.DexClassLoader;
import dalvik.system.InMemoryDexClassLoader;
import dalvik.system.PathClassLoader;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class XDexClassLoader {
    /*
        dalvik.system.BaseDexClassLoader;
        dalvik.system.DexClassLoader;
        dalvik.system.InMemoryDexClassLoader;
        dalvik.system.PathClassLoader;
     */

    private static XDexClassLoader xDexClassLoader;

    public static XDexClassLoader getInstance() {
        if (xDexClassLoader == null) {
            xDexClassLoader = new XDexClassLoader();
        }
        return xDexClassLoader;
    }

    public void hook(XC_LoadPackage.LoadPackageParam packageParam) {


        try{
            // 一般动态加载dex都会调用此函数
            hookDexClassLoader(packageParam);

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //https://developer.android.com/reference/dalvik/system/DexClassLoader
    public void hookDexClassLoader(XC_LoadPackage.LoadPackageParam packageParam){

        // DexClassLoader(String dexPath, String optimizedDirectory, String librarySearchPath, ClassLoader parent)
        XposedHelpers.findAndHookConstructor(DexClassLoader.class,
            String.class, String.class, String.class,
            ClassLoader.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Context context = AndroidAppHelper.currentApplication();
                    String dexPath = (String) param.args[0];
                    String optimizedDir = (String) param.args[1];
                    String libPath = (String) param.args[2];
                    ClassLoader parent = (ClassLoader) param.args[3];

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("DexClassLoader()", "dexPath: " + dexPath +
                            ", optimizedDir: " +  optimizedDir + ", libPath: " +
                            libPath + ", parent: " + parent, callRef, true);

                    Logger.tofile(context, log);

                    if (new File(dexPath).exists()){
                        Utils.writeFile(context, dexPath);
                    }
                }
            });
    }




    // public BaseDexClassLoader(String	dexPath,File optimizedDirectory, String	libraryPath, ClassLoader parent)
    // libcore/dalvik/src/main/java/dalvik/system/BaseDexClassLoader.java
    // http://developer.android.com/reference/dalvik/system/BaseDexClassLoader.html
    public void hookBaseDexClassLoader(XC_LoadPackage.LoadPackageParam packageParam){

        // BaseDexClassLoader(String dexPath, File optimizedDirectory, String librarySearchPath, ClassLoader parent)
        XposedHelpers.findAndHookConstructor(BaseDexClassLoader.class,
            String.class, File.class, String.class,
            ClassLoader.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {

                    String dexPath = (String) param.args[0];
                    File optimizedDirectory = (File) param.args[1];
                    String libPath = (String) param.args[2];
                    ClassLoader parent = (ClassLoader) param.args[3];

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("BaseDexClassLoader()", "dexPath: " + dexPath +
                            ", optimizedDir: " +  optimizedDirectory + ", libPath: " +
                            libPath + ", parent: " + parent, callRef, true);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);

                    if (new File(dexPath).exists()){
                        Utils.writeFile(context, dexPath);
                    }
                }
            });
    }



    // https://developer.android.com/reference/dalvik/system/InMemoryDexClassLoader
    // Added in API level 26
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void hookInMemoryDexClassLoader(XC_LoadPackage.LoadPackageParam packageParam){

        // InMemoryDexClassLoader(ByteBuffer[] dexBuffers, String librarySearchPath, ClassLoader parent)
        // InMemoryDexClassLoader(ByteBuffer[] dexBuffers, ClassLoader parent)
        // InMemoryDexClassLoader(ByteBuffer dexBuffer, ClassLoader parent)
        XposedBridge.hookAllConstructors(InMemoryDexClassLoader.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {

                ByteBuffer[] dexBuffers = null;
                ByteBuffer dexBuffer = null;
                ClassLoader parent = null;

                if (param.args[0] instanceof ByteBuffer[]){
                    dexBuffers = (ByteBuffer[]) param.args[0];
                }else {
                    dexBuffer = (ByteBuffer) param.args[0];;
                }
                parent = (ClassLoader) param.args[param.args.length-1];


                String callRef = Stack.getCallRef();
                String log = Logger.tolog("InMemoryDexClassLoader",
                        "parent: " + parent, callRef, true);

                Context context = AndroidAppHelper.currentApplication();
                Logger.tofile(context, log);

//                        if (new File(dexPath).exists()){
//                            Utils.writeFile(context, dexPath);
//                        }
            }
        });
    }


    public void hookPathClassLoader(XC_LoadPackage.LoadPackageParam packageParam){

        // PathClassLoader(String dexPath, ClassLoader parent)
        // PathClassLoader(String dexPath, String librarySearchPath, ClassLoader parent)
        XposedBridge.hookAllConstructors(PathClassLoader.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {

                String dexPath = (String) param.args[0];
                ClassLoader parent = (ClassLoader) param.args[param.args.length-1];

                String callRef = Stack.getCallRef();
                String log = Logger.tolog("PathClassLoader", "dexPath: " + dexPath +
                        ", parent: " + parent, callRef, true);

                Context context = AndroidAppHelper.currentApplication();
                Logger.tofile(context, log);

//                if (new File(dexPath).exists()){
//                    Utils.writeFile(context, dexPath);
//                }
            }
        });
    }


}


//        /**
//         *     public DexPathList(ClassLoader definingContext, String dexPath, String libraryPath, File optimizedDirectory)
//         */
//        XposedHelpers.findAndHookConstructor("dalvik.system.DexPathList", packageParam.classLoader,
//                ClassLoader.class, String.class, String.class,
//                File.class, new XC_MethodHook() {
//                    @Override
//                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                        String time = Utils.getSystemTime();
//                        ClassLoader parent = (ClassLoader) param.args[0];
//                        String dexPath = (String) param.args[1];
//                        String libPath = (String) param.args[2];
//                        File optimizedDir = (File) param.args[3];
//
//                        //过滤系统路径
//                        if(isstartsWithPath(dexPath))
//                            return;
//
//                        String callRef = Stack.getCallRef();
//                        String log = Logger.Tolog("dalvik.system.DexPathList<init>", "dexPath: " + dexPath +
//                                ", optimizedDir: " +  optimizedDir + ", libPath: " +
//                                libPath + ", parent: " + parent, callRef);
//
//                        Logger.log(log, packageParam.packageName);
//                        if (new File(dexPath).exists()){
//                            Utils.writeFile(packageParam.packageName, dexPath);
//                        }
//                    }
//                });

/**
 //         * private static int openDexFile(String sourceName, String outputName, int flags)
 //         */
//        XposedHelpers.findAndHookMethod("dalvik.system.DexFile", packageParam.classLoader, "openDexFile",
//                String.class, String.class, int.class, new XC_MethodHook() {
//            @Override
//            protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                String sourceName = (String) param.args[0];
//                String outputName = (String) param.args[1];
//
//                //过滤系统路径
//                if(isstartsWithPath(sourceName))
//                    return;
//
//                String callRef = Stack.getCallRef();
//                String log = Logger.Tolog("dalvik.system.DexFile.openDexFile()", "dexPath: " + sourceName +
//                        ", optimizedDir: " +  outputName, callRef);
//
//                Logger.log(log, packageParam.packageName);
//                if (new File(sourceName).exists()){
//                    Utils.writeFile(packageParam.packageName, sourceName);
//                }
//            }
//
//        });

//        /**
//         * Hook LoadClass 进而hook其它dex中的方法
//         */
//        XposedHelpers.findAndHookMethod(ClassLoader.class, "loadClass",
//                String.class, new XC_MethodHook() {
//
//            @Override
//            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
//                super.afterHookedMethod(param);
//                if (param.hasThrowable()){
//                    return;
//                }
//
//                Class<?> cls = (Class<?>) param.getResult();
//                String name = cls.getName();
//                if (targetCls.equals(name)){
//                    XposedHelpers.findAndHookMethod(cls, targerMethod, String.class, new XC_MethodHook() {
//                        @Override
//                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
//                            super.beforeHookedMethod(param);
//                        }
//
//                        @Override
//                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
//                            super.afterHookedMethod(param);
//
//                        }
//                    });
//                }
//            }
//        });