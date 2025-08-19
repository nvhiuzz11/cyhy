package com.hyll.Utils;

import android.hardware.Camera;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.util.Log;
import java.util.List;
import kotlinx.coroutines.DebugKt;

/* loaded from: classes2.dex */
public class UtilsLight {
    private static CameraManager manager;

    public static void turnLightOn(Camera camera) {
        Camera.Parameters parameters;
        List<String> supportedFlashModes;
        if (camera == null || (parameters = camera.getParameters()) == null || (supportedFlashModes = parameters.getSupportedFlashModes()) == null || "torch".equals(parameters.getFlashMode()) || !supportedFlashModes.contains("torch")) {
            return;
        }
        parameters.setFlashMode("torch");
        camera.setParameters(parameters);
    }

    public static void turnLightOff(Camera camera) {
        Camera.Parameters parameters;
        if (camera == null || (parameters = camera.getParameters()) == null) {
            return;
        }
        List<String> supportedFlashModes = parameters.getSupportedFlashModes();
        String flashMode = parameters.getFlashMode();
        if (supportedFlashModes == null || DebugKt.DEBUG_PROPERTY_VALUE_OFF.equals(flashMode) || !supportedFlashModes.contains(DebugKt.DEBUG_PROPERTY_VALUE_OFF)) {
            return;
        }
        parameters.setFlashMode(DebugKt.DEBUG_PROPERTY_VALUE_OFF);
        camera.setParameters(parameters);
    }

    private static void exec_23(byte[] bArr, int i) throws CameraAccessException {
        CameraManager cameraManager = (CameraManager) MyApplication.getInstance().getSystemService("camera");
        manager = cameraManager;
        try {
            for (String str : cameraManager.getCameraIdList()) {
                Log.d("List", str);
            }
            boolean[] zArr = new boolean[8];
            long[] jArr = new long[10];
            for (byte b : bArr) {
                manager.setTorchMode("0", true);
                Log.e("lig", "1");
                long j = i;
                jArr[0] = System.currentTimeMillis() + (4 * j);
                for (int i2 = 0; i2 < 8; i2++) {
                    boolean z = ((b >> (7 - i2)) & 1) > 0;
                    zArr[i2] = z;
                    if (z) {
                        jArr[i2 + 1] = jArr[i2] + (2 * j);
                    } else {
                        jArr[i2 + 1] = jArr[i2] + j;
                    }
                }
                jArr[9] = jArr[8] + (j * 2);
                int i3 = 0;
                boolean z2 = true;
                while (i3 <= 9) {
                    if (System.currentTimeMillis() >= jArr[i3]) {
                        if (z2) {
                            manager.setTorchMode("0", false);
                            Log.e("lig", "0");
                            z2 = false;
                        } else {
                            manager.setTorchMode("0", true);
                            Log.e("lig", "1");
                            z2 = true;
                        }
                        i3++;
                    }
                }
            }
            manager.setTorchMode("0", false);
        } catch (CameraAccessException e) {
            Log.e("error", e.getMessage());
        }
    }

    private static void exec(byte[] bArr, int i) throws CameraAccessException {
        Camera cameraOpen = Camera.open();
        CameraManager cameraManager = (CameraManager) MyApplication.getInstance().getSystemService("camera");
        manager = cameraManager;
        try {
            for (String str : cameraManager.getCameraIdList()) {
                Log.d("List", str);
            }
        } catch (CameraAccessException e) {
            Log.e("error", e.getMessage());
        }
        boolean[] zArr = new boolean[8];
        long[] jArr = new long[10];
        for (byte b : bArr) {
            long j = i;
            jArr[0] = System.currentTimeMillis() + (8 * j);
            int i2 = 0;
            while (true) {
                if (i2 >= 8) {
                    break;
                }
                boolean z = ((b >> (7 - i2)) & 1) > 0;
                zArr[i2] = z;
                if (z) {
                    jArr[i2 + 1] = jArr[i2] + (2 * j);
                } else {
                    jArr[i2 + 1] = jArr[i2] + j;
                }
                i2++;
            }
            jArr[9] = jArr[8] + (j * 2);
            turnLightOn(cameraOpen);
            int i3 = 0;
            boolean z2 = true;
            while (i3 <= 9) {
                if (System.currentTimeMillis() >= jArr[i3]) {
                    if (z2) {
                        turnLightOff(cameraOpen);
                        Log.e("lig", "0");
                        z2 = false;
                    } else {
                        turnLightOn(cameraOpen);
                        Log.e("lig", "1");
                        z2 = true;
                    }
                    i3++;
                }
            }
            turnLightOff(cameraOpen);
        }
        cameraOpen.release();
    }

    public static int send(String str, int i) throws CameraAccessException {
        if (i < 1) {
            i = 100;
        }
        if (str.isEmpty()) {
            return -1;
        }
        byte[] bytes = str.getBytes();
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                exec_23(bytes, i);
                return 0;
            } catch (CameraAccessException e) {
                e.printStackTrace();
                return 0;
            }
        }
        exec(bytes, i);
        return 0;
    }
}
