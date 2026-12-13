package com.example.adminapp.models;

public class ChildDevice {
    private String deviceId;
    private String deviceName;
    private String childEmail;
    private long lastSeen;
    private boolean linked;
    private boolean online;

    public ChildDevice() {}

    public ChildDevice(String deviceId, String deviceName, long lastSeen, boolean linked) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.lastSeen = lastSeen;
        this.linked = linked;
    }

    public ChildDevice(String deviceId, String deviceName, String childEmail, long lastSeen, boolean linked, boolean online) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.childEmail = childEmail;
        this.lastSeen = lastSeen;
        this.linked = linked;
        this.online = online;
    }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getDeviceName() { return deviceName != null ? deviceName : "Child Device"; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getChildEmail() { return childEmail != null ? childEmail : ""; }
    public void setChildEmail(String childEmail) { this.childEmail = childEmail; }

    public long getLastSeen() { return lastSeen; }
    public void setLastSeen(long lastSeen) { this.lastSeen = lastSeen; }

    public boolean isLinked() { return linked; }
    public void setLinked(boolean linked) { this.linked = linked; }

    public boolean getOnlineFlag() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    public boolean isOnline() {
        if (online) return true;
        return lastSeen > 0 && (System.currentTimeMillis() - lastSeen) < 15 * 60 * 1000L;
    }
}
