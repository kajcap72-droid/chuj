package pl.net.abakus.eremiza.model;

import java.util.Date;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.AlarmingMethod;

/* JADX INFO: loaded from: classes2.dex */
public class AlarmedPerson {
    private Integer alarmMethod;
    private transient AlarmingMethod alarmMethodEnum;
    private Date aquired;
    private long bsisId;
    private String bsisName;
    private Date callTime;
    private boolean commander;
    private boolean driver;
    private Date mobileDelivered;
    private Integer status;
    private transient AlarmNotificationStatus statusEnum;

    public long getBsisId() {
        return this.bsisId;
    }

    public void setBsisId(long j) {
        this.bsisId = j;
    }

    public String getBsisName() {
        return this.bsisName;
    }

    public void setBsisName(String str) {
        this.bsisName = str;
    }

    public Date getAquired() {
        return this.aquired;
    }

    public void setAquired(Date date) {
        this.aquired = date;
    }

    public Date getCallTime() {
        return this.callTime;
    }

    public void setCallTime(Date date) {
        this.callTime = date;
    }

    public Date getMobileDelivered() {
        return this.mobileDelivered;
    }

    public void setMobileDelivered(Date date) {
        this.mobileDelivered = date;
    }

    public boolean isCommander() {
        return this.commander;
    }

    public void setCommander(boolean z) {
        this.commander = z;
    }

    public boolean isDriver() {
        return this.driver;
    }

    public void setDriver(boolean z) {
        this.driver = z;
    }

    public AlarmNotificationStatus getStatus() {
        Integer num;
        if (this.statusEnum == null && (num = this.status) != null) {
            this.statusEnum = AlarmNotificationStatus.fromNumber(num.intValue());
        }
        return this.statusEnum;
    }

    public void setStatus(AlarmNotificationStatus alarmNotificationStatus) {
        this.statusEnum = alarmNotificationStatus;
        this.status = alarmNotificationStatus != null ? Integer.valueOf(alarmNotificationStatus.getNumber()) : null;
    }

    public AlarmingMethod getAlarmMethod() {
        Integer num;
        if (this.alarmMethodEnum == null && (num = this.alarmMethod) != null) {
            this.alarmMethodEnum = AlarmingMethod.fromNumber(num.intValue());
        }
        return this.alarmMethodEnum;
    }

    public void setAlarmMethod(AlarmingMethod alarmingMethod) {
        this.alarmMethodEnum = alarmingMethod;
        this.alarmMethod = alarmingMethod != null ? Integer.valueOf(alarmingMethod.getNumber()) : null;
    }
}
