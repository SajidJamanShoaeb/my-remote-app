package com.my.remotecontrol;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.graphics.Path;
import android.hardware.camera2.CameraManager;
import android.view.accessibility.AccessibilityEvent;
import com.google.firebase.database.*;

public class RemoteAccessibilityService extends AccessibilityService {
    private DatabaseReference dbRef;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        dbRef = FirebaseDatabase.getInstance().getReference("device_control");

        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String action = snapshot.child("action").getValue(String.class);
                if (action == null) return;

                if (action.equals("torch_on")) {
                    toggleTorch(true);
                } else if (action.equals("torch_off")) {
                    toggleTorch(false);
                } else if (action.equals("tap")) {
                    Integer x = snapshot.child("x").getValue(Integer.class);
                    Integer y = snapshot.child("y").getValue(Integer.class);
                    if (x != null && y != null) performTap(x, y);
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    private void toggleTorch(boolean status) {
        try {
            CameraManager camManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String cameraId = camManager.getCameraIdList()[0];
            camManager.setTorchMode(cameraId, status);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void performTap(int x, int y) {
        Path clickPath = new Path();
        clickPath.moveTo(x, y);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(clickPath, 0, 50));
        dispatchGesture(builder.build(), null, null);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override
    public void onInterrupt() {}
}
