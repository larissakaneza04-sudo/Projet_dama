package com.example.mydama;

import java.io.Serializable;

public class Device implements Serializable {
    private String id;
    private String name;
    private DeviceData data;

    public Device() {}

    public Device(String id, String name, DeviceData data) {
        this.id = id;
        this.name = name;
        this.data = data;
    }

    // Getters et Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DeviceData getData() {
        return data;
    }

    public void setData(DeviceData data) {
        this.data = data;
    }

    public static class DeviceData implements Serializable {
        private String color;
        private String capacity;

        public DeviceData() {}

        public DeviceData(String color, String capacity) {
            this.color = color;
            this.capacity = capacity;
        }

        // Getters et Setters
        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }

        public String getCapacity() {
            return capacity;
        }

        public void setCapacity(String capacity) {
            this.capacity = capacity;
        }
    }
}
