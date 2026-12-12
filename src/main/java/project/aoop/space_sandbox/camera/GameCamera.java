package project.aoop.space_sandbox.camera;

import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.config.PhysicsConfig;

@Component
public class GameCamera {
    private double x = 0, y = 0;
    private double zoom = PhysicsConfig.CAMERA_BASE_ZOOM;
    private double targetZoom = PhysicsConfig.CAMERA_BASE_ZOOM;
    private double manualZoom = PhysicsConfig.CAMERA_BASE_ZOOM;
    private boolean zoomLocked;
    private double screenW = 1280;
    private double screenH = 720;

    public double toScreenX(double worldX) {
        return (worldX - x) * zoom + screenW / 2;
    }
    public double toScreenY(double worldY) {
        return (worldY - y) * zoom + screenH / 2;
    }

    public double toWorldX(double screenX) {
        return (screenX - screenW / 2) / zoom + x;
    }
    public double toWorldY(double screenY) {
        return (screenY - screenH / 2) / zoom + y;
    }

    public void follow(double targetX, double targetY, double deltaTime) {
        x = targetX;
        y = targetY;
    }

    public void adjustZoom(double factor) {
        if (!zoomLocked) {
            manualZoom = Math.clamp(manualZoom * factor,
                    PhysicsConfig.CAMERA_MIN_ZOOM, PhysicsConfig.CAMERA_MAX_ZOOM);
            targetZoom = manualZoom;
        }
    }

    public void setZoomLock(boolean locked, double lockZoom) {
        if (zoomLocked == locked) return;
        zoomLocked = locked;
        targetZoom = locked
                ? Math.clamp(lockZoom, PhysicsConfig.CAMERA_MIN_ZOOM, PhysicsConfig.CAMERA_MAX_ZOOM)
                : manualZoom;
    }

    public void update(double dt) {
        double blend = 1.0 - Math.exp(-PhysicsConfig.CAMERA_ZOOM_SMOOTH * Math.max(0, dt));
        zoom += (targetZoom - zoom) * blend;
        if (Math.abs(targetZoom - zoom) < 0.01) zoom = targetZoom;
    }

    public void setScreenSize(double w, double h) { screenW = w; screenH = h; }

    public double getX()       { return x; }
    public double getY()       { return y; }
    public double getZoom()    { return zoom; }
    public double getZoomRatio(){ return zoom / PhysicsConfig.CAMERA_BASE_ZOOM; }
    public boolean isZoomLocked(){ return zoomLocked; }
    public double getScreenW() { return screenW; }
    public double getScreenH() { return screenH; }
}