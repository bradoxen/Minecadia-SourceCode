package org.infusedpvp.features.types.staff.manager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.bukkit.entity.Player;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staff.StaffFeature;

public class Report {
    private Player sender;

    private Player reported;

    private String reason;

    private long timeSent;

    public void setSender(Player sender) {
        this.sender = sender;
    }

    public void setReported(Player reported) {
        this.reported = reported;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setTimeSent(long timeSent) {
        this.timeSent = timeSent;
    }

    public Player getSender() {
        return this.sender;
    }

    public Player getReported() {
        return this.reported;
    }

    public String getReason() {
        return this.reason;
    }

    public long getTimeSent() {
        return this.timeSent;
    }

    public Report(Player reporter, Player reported, String reason) {
        this.sender = reporter;
        this.reported = reported;
        this.reason = reason;
        this.timeSent = System.currentTimeMillis();
        FeaturesPlugin.getInstance().getFeatureManager().getByClass(StaffFeature.class).getStaffManager().getReports().add(this);
    }

    public void expire() {
        this.sender = null;
        this.reported = null;
        this.reason = null;
        this.timeSent = 0L;
        FeaturesPlugin.getInstance().getFeatureManager().getByClass(StaffFeature.class).getStaffManager().getReports().remove(this);
    }

    public String getTimeFormatted() {
        Date date = new Date(this.timeSent);
        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy, hh:mm aa");
        format.setTimeZone(TimeZone.getTimeZone("EST"));
        return format.format(date);
    }
}


 