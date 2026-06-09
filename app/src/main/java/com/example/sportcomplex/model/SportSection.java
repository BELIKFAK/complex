package com.example.sportcomplex.model;

public class SportSection {
    public final int id;
    public final String title;
    public final String sportType;
    public final String level;
    public final int capacity;

    public SportSection(int id, String title, String sportType, String level, int capacity) {
        this.id = id;
        this.title = title;
        this.sportType = sportType;
        this.level = level;
        this.capacity = capacity;
    }

    public String rowText() {
        return title + "\n" + sportType + " | " + level + " | мест: " + capacity;
    }

    public OptionItem option() {
        return new OptionItem(id, title);
    }
}
