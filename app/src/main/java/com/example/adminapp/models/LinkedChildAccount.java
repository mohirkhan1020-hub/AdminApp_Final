package com.example.adminapp.models;

public class LinkedChildAccount {
    public final String deviceId;
    public final String gmail;
    public final String deviceName;
    public final boolean online;

    public LinkedChildAccount(String deviceId, String gmail, String deviceName, boolean online) {
        this.deviceId = deviceId;
        this.gmail = gmail;
        this.deviceName = deviceName;
        this.online = online;
    }
}
