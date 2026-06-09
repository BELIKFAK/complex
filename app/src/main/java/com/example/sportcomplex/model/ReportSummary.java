package com.example.sportcomplex.model;

public class ReportSummary {
    public final double sales;
    public final double refunds;
    public final double revenue;
    public final int clients;
    public final int sections;
    public final int sessions;
    public final int attendance;

    public ReportSummary(double sales, double refunds, double revenue,
                         int clients, int sections, int sessions, int attendance) {
        this.sales = sales;
        this.refunds = refunds;
        this.revenue = revenue;
        this.clients = clients;
        this.sections = sections;
        this.sessions = sessions;
        this.attendance = attendance;
    }

}
