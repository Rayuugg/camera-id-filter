package com.fix.camerafilter;

import android.hardware.Camera;
import android.hardware.camera2.CameraManager;

import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class HookInit implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.dada.mobile.android".equals(lpparam.packageName)) {
            return;
        }

        XposedHelpers.findAndHookMethod(
                CameraManager.class,
                "getCameraIdList",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        String[] originalIds = (String[]) param.getResult();
                        if (originalIds != null && originalIds.length > 2) {
                            List<String> filtered = new ArrayList<>();
                            for (String id : originalIds) {
                                if ("0".equals(id) || "1".equals(id)) {
                                    filtered.add(id);
                                }
                            }
                            if (!filtered.isEmpty()) {
                                param.setResult(filtered.toArray(new String[0]));
                            }
                        }
                    }
                }
        );

        XposedHelpers.findAndHookMethod(
                Camera.class,
                "getNumberOfCameras",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Integer count = (Integer) param.getResult();
                        if (count != null && count > 2) {
                            param.setResult(2);
                        }
                    }
                }
        );
    }
}
