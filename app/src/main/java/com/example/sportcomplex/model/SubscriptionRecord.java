package com.example.sportcomplex.model;

public class SubscriptionRecord {
    public final int id;
    public final String clientName;
    public final String sectionTitle;
    public final String planTitle;
    public final String validFrom;
    public final String validTo;
    public final int remainingVisits;
    public final String status;

    public SubscriptionRecord(int id, String clientName, String sectionTitle, String planTitle,
                              String validFrom, String validTo, int remainingVisits, String status) {
        this.id = id;
        this.clientName = clientName;
        this.sectionTitle = sectionTitle;
        this.planTitle = planTitle;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.remainingVisits = remainingVisits;
        this.status = status;
    }

    public String rowText() {
        return clientName + " - " + sectionTitle + "\n"
                + planTitle + " | " + validFrom + " - " + validTo
                + " | осталось: " + remainingVisits;
    }

    public OptionItem option() {
        return new OptionItem(id, clientName + " - " + sectionTitle + " (" + remainingVisits + ")");
    }
}
