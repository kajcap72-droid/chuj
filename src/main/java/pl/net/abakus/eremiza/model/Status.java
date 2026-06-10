package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Calendar;
import java.util.Date;
import pl.net.abakus.eremiza.model.enums.StatusEvent;
import pl.net.abakus.eremiza.model.enums.StatusState;

/* JADX INFO: loaded from: classes2.dex */
public class Status implements Parcelable {
    public static final Parcelable.Creator<Status> CREATOR = new Parcelable.Creator<Status>() { // from class: pl.net.abakus.eremiza.model.Status.1
        @Override // android.os.Parcelable.Creator
        public Status createFromParcel(Parcel parcel) {
            return new Status(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public Status[] newArray(int i) {
            return new Status[i];
        }
    };
    private Integer accuracy;
    private Date aquireTime;
    private String description;
    private Double latitude;
    private Double longitude;
    private transient StatusState state;
    private Integer statusEvent;
    private transient StatusEvent statusEventEnum;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Status() {
    }

    private Status(Parcel parcel) {
        setState(StatusState.values()[parcel.readInt()]);
        setAquireTime(new Date(parcel.readLong()));
        int i = parcel.readInt();
        if (i >= 0) {
            setStatusEvent(StatusEvent.values()[i]);
        }
        double d = parcel.readDouble();
        if (d != Double.MIN_VALUE) {
            setLatitude(Double.valueOf(d));
        } else {
            setLatitude(null);
        }
        double d2 = parcel.readDouble();
        if (d2 != Double.MIN_VALUE) {
            setLongitude(Double.valueOf(d2));
        } else {
            setLongitude(null);
        }
        int i2 = parcel.readInt();
        if (i2 != Integer.MIN_VALUE) {
            setAccuracy(Integer.valueOf(i2));
        } else {
            setAccuracy(null);
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(getState().ordinal());
        parcel.writeLong(getAquireTime() != null ? getAquireTime().getTime() : Calendar.getInstance().getTimeInMillis());
        parcel.writeInt(getStatusEvent() != null ? getStatusEvent().ordinal() : -1);
        parcel.writeDouble(getLatitude() != null ? getLatitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeDouble(getLongitude() != null ? getLongitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeInt(getAccuracy() != null ? getAccuracy().intValue() : Integer.MIN_VALUE);
    }

    public Date getAquireTime() {
        return this.aquireTime;
    }

    public void setAquireTime(Date date) {
        this.aquireTime = date;
    }

    public StatusEvent getStatusEvent() {
        Integer num;
        if (this.statusEventEnum == null && (num = this.statusEvent) != null) {
            StatusEvent statusEventFromNumber = StatusEvent.fromNumber(num.intValue());
            this.statusEventEnum = statusEventFromNumber;
            this.description = statusEventFromNumber != null ? statusEventFromNumber.toString() : null;
        }
        return this.statusEventEnum;
    }

    public void setStatusEvent(StatusEvent statusEvent) {
        this.statusEventEnum = statusEvent;
        this.statusEvent = statusEvent != null ? Integer.valueOf(statusEvent.getNumber()) : null;
        this.description = statusEvent != null ? statusEvent.toString() : null;
    }

    public StatusState getState() {
        return this.state;
    }

    public void setState(StatusState statusState) {
        this.state = statusState;
    }

    public Double getLatitude() {
        return this.latitude;
    }

    public void setLatitude(Double d) {
        this.latitude = d;
    }

    public Double getLongitude() {
        return this.longitude;
    }

    public void setLongitude(Double d) {
        this.longitude = d;
    }

    public Integer getAccuracy() {
        return this.accuracy;
    }

    public void setAccuracy(Integer num) {
        this.accuracy = num;
    }

    public String toString() {
        Integer num = this.statusEvent;
        return num != null ? num.toString() : super.toString();
    }
}
