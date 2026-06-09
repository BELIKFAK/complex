package com.example.sportcomplex.model;

public class Client {
    public final int id;
    public final String fullName;
    public final String phone;
    public final String registrationDate;
    public final String status;

    public Client(int id, String fullName, String phone, String registrationDate, String status) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public String rowText() {
        return fullName + "\n" + phone + " | " + registrationDate + " | " + readableStatus();
    }

    public OptionItem option() {
        return new OptionItem(id, fullName);
    }

    private String readableStatus() {
        if ("inactive".equals(status)) {
            return "неактивен";
        }
        return "активен";
    }
}
