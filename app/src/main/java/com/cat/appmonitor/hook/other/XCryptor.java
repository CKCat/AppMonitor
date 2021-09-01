package com.cat.appmonitor.hook.other;


import android.app.AndroidAppHelper;
import android.content.Context;


import com.cat.appmonitor.util.HexDumper;
import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import java.security.MessageDigest;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.RSAPublicKeySpec;

import javax.crypto.Cipher;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;


public class XCryptor {

    private static XCryptor xCryptor;

    public static XCryptor getInstance() {
        if (xCryptor == null) {
            xCryptor = new XCryptor();
        }
        return xCryptor;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {

            XposedBridge.hookAllConstructors(XposedHelpers.findClass("javax.crypto.spec.DESKeySpec", loadPackageParam.classLoader), new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    super.beforeHookedMethod(param);

                    byte[] keybyte = new byte[8];
                    int offset = 0;

                    // 拷贝数据
                    if (param.args.length != 1) //如果有两个参数的构造函数，第二个参数是偏移
                        offset = (int) param.args[1];
                    System.arraycopy((byte[]) param.args[0], offset, keybyte, 0, 8);


                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("DESKeySpec()",
                            "DESKey : " + HexDumper.dumpHexString(keybyte), callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });

            XposedBridge.hookAllConstructors(XposedHelpers.findClass("javax.crypto.spec.DESedeKeySpec", loadPackageParam.classLoader), new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    super.beforeHookedMethod(param);

                    byte[] keybyte = new byte[24];
                    int offset = 0;

                    // 拷贝数据
                    if (param.args.length != 1) //如果有两个参数的构造函数，第二个参数是偏移
                        offset = (int) param.args[1];
                    System.arraycopy((byte[]) param.args[0], offset, keybyte, 0, 24);

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("DESedeKeySpec()",
                            "3DESKey: " + HexDumper.dumpHexString(keybyte), callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });

            XposedBridge.hookAllConstructors(XposedHelpers.findClass("javax.crypto.spec.SecretKeySpec", loadPackageParam.classLoader), new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    super.beforeHookedMethod(param);

                    int offset = 0;
                    int size = 0;
                    String Algorithm;

                    if (param.args.length != 2) {
                        offset = (int) param.args[1];
                        size = (int) param.args[2];
                        Algorithm = (String) param.args[3];
                    } else {
                        Algorithm = (String) param.args[1];
                        size = ((byte[]) param.args[0]).length;
                    }

                    byte[] data = new byte[size];
                    System.arraycopy((byte[]) param.args[0], offset, data, 0, size);

                    String str = Algorithm + "Key: ";

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("SecretKeySpec()",
                            str + HexDumper.dumpHexString(data), callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });

            // RSA KEY
            XposedBridge.hookAllConstructors(XposedHelpers.findClass("java.security.spec.RSAPublicKeySpec", loadPackageParam.classLoader), new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    super.afterHookedMethod(param);
                    RSAPublicKeySpec obj = (RSAPublicKeySpec) param.thisObject;
                    String str = "RSA PublicKey Modules: " + obj.getModulus() + ", Exponent: " + obj.getPublicExponent();

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("RSAPublicKeySpec()", str, callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });
            XposedBridge.hookAllConstructors(XposedHelpers.findClass("java.security.spec.RSAPrivateKeySpec", loadPackageParam.classLoader), new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    super.afterHookedMethod(param);
                    RSAPrivateKeySpec obj = (RSAPrivateKeySpec) param.thisObject;
                    String str = "RSA PrivateKey Modules: " + obj.getModulus() + ", Exponent: " + obj.getPrivateExponent();

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("RSAPrivateKeySpec()", str, callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });

            // Public Key
            XposedBridge.hookAllConstructors(XposedHelpers.findClass("java.security.spec.X509EncodedKeySpec", loadPackageParam.classLoader),
                    new XC_MethodHook() {
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            byte[] data = (byte[]) param.args[0];

                            String callRef = Stack.getCallRef();
                            String log = Logger.tolog("X509EncodedKeySpec()",
                                    "RSA X509EncodedKeySpecs: " + HexDumper.dumpHexString(data), callRef, false);

                            Context context = AndroidAppHelper.currentApplication();
                            Logger.tofile(context, log);
                        }
                    });
            // Primary Key
            XposedBridge.hookAllConstructors(XposedHelpers.findClass("java.security.spec.PKCS8EncodedKeySpec", loadPackageParam.classLoader),
                    new XC_MethodHook() {
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            byte[] data = (byte[]) param.args[0];

                            String callRef = Stack.getCallRef();
                            String log = Logger.tolog("PKCS8EncodedKeySpec()",
                                    "RSA PKCS8EncodedKeySpec: " + HexDumper.dumpHexString(data), callRef, false);

                            Context context = AndroidAppHelper.currentApplication();
                            Logger.tofile(context, log);
                        }
                    });

            // IV 向量
            XposedBridge.hookAllConstructors(XposedHelpers.findClass("javax.crypto.spec.IvParameterSpec", loadPackageParam.classLoader), new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    super.beforeHookedMethod(param);
                    String keystr;
                    byte[] IVByte;
                    byte[] tmp;
                    int offset = 0;
                    int size;
                    tmp = (byte[]) param.args[0];
                    size = tmp.length;
                    if (param.args.length != 1) //如果有两个参数的构造函数，第二个参数是偏移
                    {
                        offset = (int) param.args[1];
                        size = (int) param.args[2];
                    }
                    IVByte = new byte[size];
                    System.arraycopy(tmp, offset, IVByte, 0, size);

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("IvParameterSpec()",
                            "IV: " + HexDumper.dumpHexString(IVByte), callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);
                }
            });
            // XposedBridge.hookAllMethods(XposedHelpers.findClass("javax.crypto.Cipher",loadPackageParam.classLoader),"doFinal",new HookCipher(loadPackageParam.packageName,0));
            XposedBridge.hookAllMethods(XposedHelpers.findClass("javax.crypto.Cipher", loadPackageParam.classLoader),
                    "doFinal", new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            super.afterHookedMethod(param);

                            Cipher cip = (Cipher) param.thisObject;
                            if (param.args.length >= 1) {
                                String str = cip.getAlgorithm() ;

                                String callRef = Stack.getCallRef();
                                String log = Logger.tolog("Cipher.doFinal()", str, callRef, false);
                                Context context = AndroidAppHelper.currentApplication();
                                Logger.tofile(context, log);
                            }
                        }
                    });

            XposedBridge.hookAllMethods(XposedHelpers.findClass("java.security.MessageDigest", loadPackageParam.classLoader), "update", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    super.beforeHookedMethod(param);
                    MessageDigest md = (MessageDigest) param.thisObject;
                    String str = md.getAlgorithm();

                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("MessageDigest.update()", str, callRef, false);
                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);

                }
            });

            XposedBridge.hookAllMethods(XposedHelpers.findClass("java.security.MessageDigest", loadPackageParam.classLoader),
                    "digest", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    super.afterHookedMethod(param);
                    MessageDigest md = (MessageDigest) param.thisObject;
                    String str = "";
                    if (param.args.length >= 1) {
                        str = md.getAlgorithm();
                    }
                    String callRef = Stack.getCallRef();
                    String log = Logger.tolog("MessageDigest.digest()", str, callRef, false);

                    Context context = AndroidAppHelper.currentApplication();
                    Logger.tofile(context, log);

                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

