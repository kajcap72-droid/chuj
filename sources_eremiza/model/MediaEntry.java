package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Calendar;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class MediaEntry implements Parcelable {
    public static final Parcelable.Creator<MediaEntry> CREATOR = new Parcelable.Creator<MediaEntry>() { // from class: pl.net.abakus.eremiza.model.MediaEntry.1
        @Override // android.os.Parcelable.Creator
        public MediaEntry createFromParcel(Parcel parcel) {
            return new MediaEntry(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public MediaEntry[] newArray(int i) {
            return new MediaEntry[i];
        }
    };
    private Long alarmId;
    private Date aquireTime;
    private transient long bsisId;
    private transient boolean cancelled;
    private String contentType;
    private String fileDbLink;
    private transient String filePath;
    private transient Long id;
    private Double latitude;
    private Double longitude;
    private transient boolean sentToApi;
    private transient boolean sentToFileDB;
    private boolean showInKmKp;
    private transient String tokenBase64;
    private transient Date tokenTime;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public MediaEntry() {
    }

    private MediaEntry(Parcel parcel) {
        setId(Long.valueOf(parcel.readLong()));
        setBsisId(parcel.readLong());
        setFilePath(parcel.readString());
        setAquireTime(new Date(parcel.readLong()));
        setContentType(parcel.readString());
        setSentToFileDB(parcel.readInt() == 1);
        setSentToApi(parcel.readInt() == 1);
        setCancelled(parcel.readInt() == 1);
        setShowInKmKp(parcel.readInt() == 1);
        long j = parcel.readLong();
        if (j != Long.MIN_VALUE) {
            setAlarmId(Long.valueOf(j));
        } else {
            setAlarmId(null);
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
        long j2 = parcel.readLong();
        if (j2 != Long.MIN_VALUE) {
            setTokenTime(new Date(j2));
            setTokenBase64(parcel.readString());
        } else {
            setTokenTime(null);
        }
        setFileDbLink(parcel.readString());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getId().longValue());
        parcel.writeLong(getBsisId());
        parcel.writeString(getFilePath());
        parcel.writeLong(getAquireTime() != null ? getAquireTime().getTime() : Calendar.getInstance().getTimeInMillis());
        parcel.writeString(getContentType());
        parcel.writeInt(isSentToFileDB() ? 1 : 0);
        parcel.writeInt(isSentToApi() ? 1 : 0);
        parcel.writeInt(isCancelled() ? 1 : 0);
        parcel.writeInt(isShowInKmKp() ? 1 : 0);
        parcel.writeLong(getAlarmId() != null ? getAlarmId().longValue() : Long.MIN_VALUE);
        parcel.writeDouble(getLatitude() != null ? getLatitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeDouble(getLongitude() != null ? getLongitude().doubleValue() : Double.MIN_VALUE);
        if (getTokenTime() != null && getTokenBase64() != null) {
            parcel.writeLong(getTokenTime().getTime());
            parcel.writeString(getTokenBase64());
        } else {
            parcel.writeLong(Long.MIN_VALUE);
        }
        parcel.writeString(getFileDbLink());
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long l) {
        this.id = l;
    }

    public long getBsisId() {
        return this.bsisId;
    }

    public void setBsisId(long j) {
        this.bsisId = j;
    }

    public String getFilePath() {
        return this.filePath;
    }

    public void setFilePath(String str) {
        this.filePath = str;
    }

    public Long getAlarmId() {
        return this.alarmId;
    }

    public void setAlarmId(Long l) {
        this.alarmId = l;
    }

    public Date getAquireTime() {
        return this.aquireTime;
    }

    public void setAquireTime(Date date) {
        this.aquireTime = date;
    }

    public String getContentType() {
        return this.contentType;
    }

    public void setContentType(String str) {
        this.contentType = str;
    }

    public boolean isSentToFileDB() {
        return this.sentToFileDB;
    }

    public void setSentToFileDB(boolean z) {
        this.sentToFileDB = z;
    }

    public boolean isSentToApi() {
        return this.sentToApi;
    }

    public void setSentToApi(boolean z) {
        this.sentToApi = z;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean z) {
        this.cancelled = z;
    }

    public String getFileDbLink() {
        return this.fileDbLink;
    }

    public void setFileDbLink(String str) {
        this.fileDbLink = str;
    }

    public Date getTokenTime() {
        return this.tokenTime;
    }

    public void setTokenTime(Date date) {
        this.tokenTime = date;
    }

    public String getTokenBase64() {
        return this.tokenBase64;
    }

    public void setTokenBase64(String str) {
        this.tokenBase64 = str;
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

    public boolean isShowInKmKp() {
        return this.showInKmKp;
    }

    public void setShowInKmKp(boolean z) {
        this.showInKmKp = z;
    }
}
