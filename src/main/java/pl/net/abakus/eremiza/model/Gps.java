package pl.net.abakus.eremiza.model;

import android.location.Location;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.BsisKind;

/* JADX INFO: loaded from: classes2.dex */
public class Gps implements Parcelable {
    public static final Parcelable.Creator<Gps> CREATOR = new Parcelable.Creator<Gps>() { // from class: pl.net.abakus.eremiza.model.Gps.1
        @Override // android.os.Parcelable.Creator
        public Gps createFromParcel(Parcel parcel) {
            return new Gps(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public Gps[] newArray(int i) {
            return new Gps[i];
        }
    };
    private Integer accuracy;
    private Integer alarmStatus;
    private transient AlarmNotificationStatus alarmStatusEnum;
    private String bsisCryptonym;
    private Long bsisId;
    private Integer bsisKind;
    private transient BsisKind bsisKindEnum;
    private String bsisName;
    private String bsisOuName;
    private boolean commander;
    private Integer course;
    private boolean driver;
    private Date gpsTime;
    private double latitude;
    private double longitude;
    private Double speed;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Gps() {
    }

    private Gps(Parcel parcel) {
        setGpsTime(new Date(parcel.readLong()));
        setLatitude(parcel.readDouble());
        setLongitude(parcel.readDouble());
        double d = parcel.readDouble();
        if (d != Double.MIN_VALUE) {
            setSpeed(Double.valueOf(d));
        } else {
            setSpeed(null);
        }
        int i = parcel.readInt();
        if (i != Integer.MIN_VALUE) {
            setCourse(Integer.valueOf(i));
        } else {
            setCourse(null);
        }
        int i2 = parcel.readInt();
        if (i2 != Integer.MIN_VALUE) {
            setAccuracy(Integer.valueOf(i2));
        } else {
            setAccuracy(null);
        }
        long j = parcel.readLong();
        if (j != Long.MIN_VALUE) {
            setBsisId(Long.valueOf(j));
        } else {
            setBsisId(null);
        }
        setBsisName(parcel.readString());
        setBsisOuName(parcel.readString());
        int i3 = parcel.readInt();
        if (i3 != Integer.MIN_VALUE) {
            setBsisKind(BsisKind.values()[i3]);
        } else {
            setBsisKind(null);
        }
        setBsisCryptonym(parcel.readString());
        int i4 = parcel.readInt();
        if (i4 != Integer.MIN_VALUE) {
            setAlarmStatus(AlarmNotificationStatus.values()[i4]);
        } else {
            setAlarmStatus(null);
        }
        setCommander(parcel.readInt() == 1);
        setDriver(parcel.readInt() == 1);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getGpsTime() != null ? getGpsTime().getTime() : Calendar.getInstance().getTimeInMillis());
        parcel.writeDouble(getLatitude());
        parcel.writeDouble(getLongitude());
        parcel.writeDouble(getSpeed() != null ? getSpeed().doubleValue() : Double.MIN_VALUE);
        parcel.writeInt(getCourse() != null ? getCourse().intValue() : Integer.MIN_VALUE);
        parcel.writeInt(getAccuracy() != null ? getAccuracy().intValue() : Integer.MIN_VALUE);
        parcel.writeLong(getBsisId() != null ? getBsisId().longValue() : Long.MIN_VALUE);
        parcel.writeString(getBsisName());
        parcel.writeString(getBsisOuName());
        parcel.writeInt(getBsisKind() != null ? getBsisKind().ordinal() : Integer.MIN_VALUE);
        parcel.writeString(getBsisCryptonym());
        parcel.writeInt(getAlarmStatus() != null ? getAlarmStatus().ordinal() : Integer.MIN_VALUE);
        parcel.writeInt(isCommander() ? 1 : 0);
        parcel.writeInt(isDriver() ? 1 : 0);
    }

    public Date getGpsTime() {
        return this.gpsTime;
    }

    public void setGpsTime(Date date) {
        this.gpsTime = date;
    }

    public double getLatitude() {
        return this.latitude;
    }

    public void setLatitude(double d) {
        this.latitude = d;
    }

    public double getLongitude() {
        return this.longitude;
    }

    public void setLongitude(double d) {
        this.longitude = d;
    }

    public Double getSpeed() {
        return this.speed;
    }

    public void setSpeed(Double d) {
        this.speed = d;
    }

    public Integer getCourse() {
        return this.course;
    }

    public void setCourse(Integer num) {
        this.course = num;
    }

    public Integer getAccuracy() {
        return this.accuracy;
    }

    public void setAccuracy(Integer num) {
        this.accuracy = num;
    }

    public Long getBsisId() {
        return this.bsisId;
    }

    public void setBsisId(Long l) {
        this.bsisId = l;
    }

    public String getBsisName() {
        return this.bsisName;
    }

    public void setBsisName(String str) {
        this.bsisName = str;
    }

    public String getBsisOuName() {
        return this.bsisOuName;
    }

    public void setBsisOuName(String str) {
        this.bsisOuName = str;
    }

    public BsisKind getBsisKind() {
        Integer num;
        if (this.bsisKindEnum == null && (num = this.bsisKind) != null) {
            this.bsisKindEnum = BsisKind.fromNumber(num.intValue());
        }
        return this.bsisKindEnum;
    }

    public void setBsisKind(BsisKind bsisKind) {
        this.bsisKindEnum = bsisKind;
        this.bsisKind = bsisKind != null ? Integer.valueOf(bsisKind.getNumber()) : null;
    }

    public String getBsisCryptonym() {
        return this.bsisCryptonym;
    }

    public void setBsisCryptonym(String str) {
        this.bsisCryptonym = str;
    }

    public AlarmNotificationStatus getAlarmStatus() {
        Integer num;
        if (this.alarmStatusEnum == null && (num = this.alarmStatus) != null) {
            this.alarmStatusEnum = AlarmNotificationStatus.fromNumber(num.intValue());
        }
        return this.alarmStatusEnum;
    }

    public void setAlarmStatus(AlarmNotificationStatus alarmNotificationStatus) {
        this.alarmStatusEnum = alarmNotificationStatus;
        this.alarmStatus = alarmNotificationStatus != null ? Integer.valueOf(alarmNotificationStatus.getNumber()) : null;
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

    public String getDescription(Date date, boolean z) {
        StringBuilder sbAppend;
        String str;
        String str2 = !Utils.isStringNullOrEmpty(this.bsisOuName) ? "" + this.bsisOuName : "";
        if (!Utils.isStringNullOrEmpty(this.bsisCryptonym)) {
            if (!Utils.isStringNullOrEmpty(str2)) {
                str2 = str2 + "\n";
            }
            str2 = str2 + (z ? "" : "Kryptonim: ") + this.bsisCryptonym;
        }
        if (this.gpsTime == null) {
            return str2;
        }
        if (!Utils.isStringNullOrEmpty(str2)) {
            str2 = str2 + "\n";
        }
        long time = date.getTime() - this.gpsTime.getTime();
        long minutes = TimeUnit.MILLISECONDS.toMinutes(time);
        long hours = TimeUnit.MILLISECONDS.toHours(time);
        StringBuilder sbAppend2 = new StringBuilder().append(str2).append("Pozycja: ");
        if (hours > 0) {
            sbAppend = new StringBuilder().append(hours);
            str = "h";
        } else {
            sbAppend = new StringBuilder().append(minutes);
            str = "min";
        }
        return sbAppend2.append(sbAppend.append(str).toString()).append(" temu").toString();
    }

    public String getDescription(Location location, Date date, boolean z) {
        String description = getDescription(date, z);
        if (location == null) {
            return description;
        }
        if (!Utils.isStringNullOrEmpty(description)) {
            description = description + "\n";
        }
        int iDistanceTo = (int) location.distanceTo(createLocation());
        return iDistanceTo > 1000 ? description + "Odległość: " + Utils.round(((double) iDistanceTo) / 1000.0d, 1) + "km" : description + "Odległość: " + iDistanceTo + "m";
    }

    public String getMarkerShortDescription() {
        if (getBsisKind() == BsisKind.VEHICLE) {
            if (getBsisCryptonym() == null || getBsisCryptonym().length() < 2) {
                return null;
            }
            return getBsisCryptonym().substring(getBsisCryptonym().length() - 2);
        }
        if (getBsisKind() != BsisKind.PERSON) {
            return null;
        }
        if (isDriver() && isCommander()) {
            return "KD";
        }
        if (isCommander()) {
            return "D";
        }
        if (isDriver()) {
            return "K";
        }
        return "R";
    }

    public Location createLocation() {
        Location location = new Location("gps");
        location.setLongitude(this.longitude);
        location.setLatitude(this.latitude);
        location.setTime(this.gpsTime.getTime());
        Double d = this.speed;
        location.setSpeed(d != null ? d.floatValue() : 0.0f);
        location.setBearing(this.course != null ? this.course.floatValue() : 0.0f);
        location.setAccuracy(this.accuracy != null ? this.accuracy.floatValue() : 0.0f);
        return location;
    }
}
