package com.cat.appmonitor.hook.privacy;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.hardware.Camera;
import android.os.Build;

import com.cat.appmonitor.util.Logger;
import com.cat.appmonitor.util.Stack;

import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.support.annotation.RequiresApi;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Created by CKCat on 2019/4/3.
 */

public class XCamera {
    //private static final String className = Camera.class.getName();
    private static XCamera xCamera;

    public static XCamera getInstance() {
        if (xCamera == null) {
            xCamera = new XCamera();
        }
        return xCamera;
    }

    public void hook(final XC_LoadPackage.LoadPackageParam packageParam) {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP)
        {
            hookCameraApi(packageParam);
        }else {
            hookCamera2Api(packageParam);
        }

    }

    private void hookCameraApi(XC_LoadPackage.LoadPackageParam packageParam) {
        XposedHelpers.findAndHookConstructor(Camera.class, int.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                if (param.hasThrowable()) {
                    return;
                }

                final int sourceId = (int) param.args[0];
                final Camera.CameraInfo cameraInfo = new Camera.CameraInfo();
                Camera.getCameraInfo(sourceId, cameraInfo);

                String facingStr;
                switch (cameraInfo.facing) {
                    case Camera.CameraInfo.CAMERA_FACING_FRONT:
                        facingStr = "front";
                        break;
                    case Camera.CameraInfo.CAMERA_FACING_BACK:
                        facingStr = "back";
                        break;
                    default:
                        facingStr = "unknown";
                        break;
                }

                String callRef = Stack.getCallRef();
                Context context = AndroidAppHelper.currentApplication();

                String log = Logger.tolog("Camera()", facingStr, callRef, true);

                Logger.tofile(context, log);

            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private void hookCamera2Api(XC_LoadPackage.LoadPackageParam packageParam) {
        XposedHelpers.findAndHookMethod(CameraManager.class, "openCamera",
                String.class, CameraDevice.StateCallback.class, Handler.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        if (param.hasThrowable()) {
                            return;
                        }

                        final CameraManager thiz = (CameraManager) param.thisObject;
                        final CameraCharacteristics characteristics = thiz.getCameraCharacteristics((String) param.args[0]);
                        final Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
                        if (facing == null) {
                            return;
                        }

                        String facingStr;
                        switch (facing) {
                            case CameraCharacteristics.LENS_FACING_FRONT:
                                facingStr = "front";
                                break;
                            case CameraCharacteristics.LENS_FACING_BACK:
                                facingStr = "back";
                                break;
                            case CameraCharacteristics.LENS_FACING_EXTERNAL:
                                facingStr = "external";
                                break;
                            default:
                                facingStr = "unknown";
                                break;
                        }
                        String callRef = Stack.getCallRef();
                        Context context = AndroidAppHelper.currentApplication();
                        String log = Logger.tolog("Camera()",
                                facingStr, callRef, true);

                        Logger.tofile(context, log);

                    }
                });
    }


}
