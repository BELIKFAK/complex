package com.example.sportcomplex.model;

public class AttendanceRecord {
    public final String clientName;
    public final String sectionTitle;
    public final String startAt;
    public final String markedAt;

    public AttendanceRecord(String clientName, String sectionTitle, String startAt, String markedAt) {
        this.clientName = clientName;
        this.sectionTitle = sectionTitle;
        this.startAt = startAt;
        this.markedAt = markedAt;
    }

    public String rowText() {
        return clientName + " - " + sectionTitle + "\nзанятие: " + startAt + " | отметка: " + markedAt;
    }
}
