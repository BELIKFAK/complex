package com.example.sportcomplex.model;

public class ScheduleRecord {
    public final int id;
    public final String sectionTitle;
    public final String trainerName;
    public final String hallTitle;
    public final String startAt;
    public final int durationMinutes;
    public final int maxPlaces;
    public final int visitsCount;

    public ScheduleRecord(int id, String sectionTitle, String trainerName, String hallTitle,
                          String startAt, int durationMinutes, int maxPlaces, int visitsCount) {
        this.id = id;
        this.sectionTitle = sectionTitle;
        this.trainerName = trainerName;
        this.hallTitle = hallTitle;
        this.startAt = startAt;
        this.durationMinutes = durationMinutes;
        this.maxPlaces = maxPlaces;
        this.visitsCount = visitsCount;
    }

    public String rowText() {
        return startAt + " | " + sectionTitle + "\n"
                + trainerName + " | " + hallTitle + " | " + visitsCount + "/" + maxPlaces
                + " | " + durationMinutes + " мин.";
    }

    public OptionItem option() {
        return new OptionItem(id, startAt + " - " + sectionTitle);
    }
}
