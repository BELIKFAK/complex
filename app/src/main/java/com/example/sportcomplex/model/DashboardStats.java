package com.example.sportcomplex.model;

public class DashboardStats {
    public final int activeSubscriptions;
    public final int todaySessions;
    public final int attendanceCount;
    public final double revenue;

    public DashboardStats(int activeSubscriptions, int todaySessions, int attendanceCount, double revenue) {
        this.activeSubscriptions = activeSubscriptions;
        this.todaySessions = todaySessions;
        this.attendanceCount = attendanceCount;
        this.revenue = revenue;
    }

}
