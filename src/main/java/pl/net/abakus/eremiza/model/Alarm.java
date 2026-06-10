package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Date;
import org.mapsforge.core.model.LatLong;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.enums.AlarmKind;
import pl.net.abakus.eremiza.model.enums.AlarmNotificationStatus;
import pl.net.abakus.eremiza.model.enums.LocationAccuracy;

/* JADX INFO: loaded from: classes2.dex */
public class Alarm implements Parcelable {
    public static final Parcelable.Creator<Alarm> CREATOR = new Parcelable.Creator<Alarm>() { // from class: pl.net.abakus.eremiza.model.Alarm.1
        @Override // android.os.Parcelable.Creator
        public Alarm createFromParcel(Parcel parcel) {
            return new Alarm(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public Alarm[] newArray(int i) {
            return new Alarm[i];
        }
    };
    private String addrPoint;
    private String admTeryt;
    private String apartment;
    private Date aquired;
    private Long bsisId;
    private String bsisName;
    private int commanders;
    private int confirmed;
    private int declined;
    private boolean deleted;
    private String description;
    private String dispatchedBsisName;
    private int drivers;
    private int driversCatC;
    private Date expiration;
    private int firstAid;
    private Long id;
    private Integer kind;
    private transient AlarmKind kindEnum;
    private Double latitude;
    private Integer locAccuracy;
    private transient LocationAccuracy locAccuracyEnum;
    private String locality;
    private Double longitude;
    private Date modified;
    private int notified;
    private long ouId;
    private String ouName;
    private long recVerNo;
    private Integer status;
    private transient AlarmNotificationStatus statusEnum;
    private String street;
    private String subKind;
    private transient Long timeCost;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Alarm() {
    }

    public Alarm(Parcel parcel) {
        setId(Long.valueOf(parcel.readLong()));
        setOuId(parcel.readLong());
        long j = parcel.readLong();
        if (j != Long.MIN_VALUE) {
            setBsisId(Long.valueOf(j));
        } else {
            setBsisId(null);
        }
        setKind(AlarmKind.values()[parcel.readInt()]);
        setAquired(new Date(parcel.readLong()));
        setExpiration(new Date(parcel.readLong()));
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
        setDelivered(parcel.readInt());
        setConfirmed(parcel.readInt());
        setDeclined(parcel.readInt());
        setCommanders(parcel.readInt());
        setDrivers(parcel.readInt());
        setDriversCatC(parcel.readInt());
        setFirstAid(parcel.readInt());
        setStatus(AlarmNotificationStatus.values()[parcel.readInt()]);
        setLocAccuracy(LocationAccuracy.values()[parcel.readInt()]);
        long j2 = parcel.readLong();
        if (j2 != Long.MIN_VALUE) {
            setTimeCost(Long.valueOf(j2));
        } else {
            setTimeCost(null);
        }
        setModified(new Date(parcel.readLong()));
        setRecVerNo(parcel.readLong());
        setDeleted(parcel.readInt() == 1);
        setOuName(parcel.readString());
        setBsisName(parcel.readString());
        setDispatchedBsisName(parcel.readString());
        setLocality(parcel.readString());
        setStreet(parcel.readString());
        setAddrPoint(parcel.readString());
        setApartment(parcel.readString());
        setAdmTeryt(parcel.readString());
        setSubKind(parcel.readString());
        setDescription(parcel.readString());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getId().longValue());
        parcel.writeLong(getOuId());
        parcel.writeLong(getBsisId() != null ? getBsisId().longValue() : Long.MIN_VALUE);
        parcel.writeInt(getKind().ordinal());
        parcel.writeLong(getAquired().getTime());
        parcel.writeLong(getExpiration().getTime());
        parcel.writeDouble(getLatitude() != null ? getLatitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeDouble(getLongitude() != null ? getLongitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeInt(getDelivered());
        parcel.writeInt(getConfirmed());
        parcel.writeInt(getDeclined());
        parcel.writeInt(getCommanders());
        parcel.writeInt(getDrivers());
        parcel.writeInt(getDriversCatC());
        parcel.writeInt(getFirstAid());
        parcel.writeInt(getStatus().ordinal());
        parcel.writeInt(getLocAccuracy().ordinal());
        parcel.writeLong(getTimeCost() != null ? getTimeCost().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getModified().getTime());
        parcel.writeLong(getRecVerNo());
        parcel.writeInt(isDeleted() ? 1 : 0);
        parcel.writeString(getOuName());
        parcel.writeString(getBsisName());
        parcel.writeString(getDispatchedBsisName());
        parcel.writeString(getLocality());
        parcel.writeString(getStreet());
        parcel.writeString(getAddrPoint());
        parcel.writeString(getApartment());
        parcel.writeString(getAdmTeryt());
        parcel.writeString(getSubKind());
        parcel.writeString(getDescription());
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long l) {
        this.id = l;
    }

    public long getOuId() {
        return this.ouId;
    }

    public void setOuId(long j) {
        this.ouId = j;
    }

    public String getOuName() {
        return this.ouName;
    }

    public void setOuName(String str) {
        this.ouName = str;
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

    public String getDispatchedBsisName() {
        return this.dispatchedBsisName;
    }

    public void setDispatchedBsisName(String str) {
        this.dispatchedBsisName = str;
    }

    public AlarmKind getKind() {
        Integer num;
        if (this.kindEnum == null && (num = this.kind) != null) {
            this.kindEnum = AlarmKind.fromNumber(num.intValue());
        }
        return this.kindEnum;
    }

    public void setKind(AlarmKind alarmKind) {
        this.kindEnum = alarmKind;
        this.kind = alarmKind != null ? Integer.valueOf(alarmKind.getNumber()) : null;
    }

    public String getSubKind() {
        return this.subKind;
    }

    public void setSubKind(String str) {
        this.subKind = str;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String str) {
        this.description = str;
    }

    public Date getAquired() {
        return this.aquired;
    }

    public void setAquired(Date date) {
        this.aquired = date;
    }

    public Date getExpiration() {
        return this.expiration;
    }

    public void setExpiration(Date date) {
        this.expiration = date;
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

    public String getAdmTeryt() {
        return this.admTeryt;
    }

    public void setAdmTeryt(String str) {
        this.admTeryt = str;
    }

    public String getLocality() {
        return this.locality;
    }

    public void setLocality(String str) {
        this.locality = str;
    }

    public String getStreet() {
        return this.street;
    }

    public void setStreet(String str) {
        this.street = str;
    }

    public String getAddrPoint() {
        return this.addrPoint;
    }

    public void setAddrPoint(String str) {
        this.addrPoint = str;
    }

    public String getApartment() {
        return this.apartment;
    }

    public void setApartment(String str) {
        this.apartment = str;
    }

    public int getDelivered() {
        return this.notified;
    }

    public void setDelivered(int i) {
        this.notified = i;
    }

    public int getConfirmed() {
        return this.confirmed;
    }

    public void setConfirmed(int i) {
        this.confirmed = i;
    }

    public int getDeclined() {
        return this.declined;
    }

    public void setDeclined(int i) {
        this.declined = i;
    }

    public int getCommanders() {
        return this.commanders;
    }

    public void setCommanders(int i) {
        this.commanders = i;
    }

    public int getDrivers() {
        return this.drivers;
    }

    public void setDrivers(int i) {
        this.drivers = i;
    }

    public int getDriversCatC() {
        return this.driversCatC;
    }

    public void setDriversCatC(int i) {
        this.driversCatC = i;
    }

    public int getFirstAid() {
        return this.firstAid;
    }

    public void setFirstAid(int i) {
        this.firstAid = i;
    }

    public Long getTimeCost() {
        return this.timeCost;
    }

    public void setTimeCost(Long l) {
        this.timeCost = l;
    }

    public AlarmNotificationStatus getStatus() {
        if (this.statusEnum == null) {
            Integer num = this.status;
            if (num != null) {
                this.statusEnum = AlarmNotificationStatus.fromNumber(num.intValue());
            } else {
                setStatus(AlarmNotificationStatus.DELIVERED);
            }
        }
        return this.statusEnum;
    }

    public void setStatus(AlarmNotificationStatus alarmNotificationStatus) {
        this.statusEnum = alarmNotificationStatus;
        this.status = alarmNotificationStatus != null ? Integer.valueOf(alarmNotificationStatus.getNumber()) : null;
    }

    public LocationAccuracy getLocAccuracy() {
        if (this.locAccuracyEnum == null) {
            Integer num = this.locAccuracy;
            if (num != null) {
                this.locAccuracyEnum = LocationAccuracy.fromNumber(num.intValue());
            } else {
                setLocAccuracy(LocationAccuracy.UNKNOWN);
            }
        }
        return this.locAccuracyEnum;
    }

    public void setLocAccuracy(LocationAccuracy locationAccuracy) {
        this.locAccuracyEnum = locationAccuracy;
        this.locAccuracy = locationAccuracy != null ? Integer.valueOf(locationAccuracy.getNumber()) : null;
    }

    public Date getModified() {
        return this.modified;
    }

    public void setModified(Date date) {
        this.modified = date;
    }

    public long getRecVerNo() {
        return this.recVerNo;
    }

    public void setRecVerNo(long j) {
        this.recVerNo = j;
    }

    public boolean isDeleted() {
        return this.deleted;
    }

    public void setDeleted(boolean z) {
        this.deleted = z;
    }

    public boolean isValid() {
        return (getKind() == null || getAquired() == null || getExpiration() == null || getModified() == null) ? false : true;
    }

    public String getTimeCostString() {
        Long l = this.timeCost;
        if (l == null || l.longValue() <= 0) {
            return "";
        }
        if (this.timeCost.longValue() / 60 < 60) {
            return (this.timeCost.longValue() / 60) + " min.";
        }
        return (this.timeCost.longValue() / 3600) + " godz. " + ((this.timeCost.longValue() % 3600) / 60) + " min.";
    }

    public String getSubKindShortcut() {
        if (!Utils.isStringNullOrEmpty(this.subKind)) {
            String str = "";
            for (String str2 : this.subKind.split(" ")) {
                str = str + Character.toUpperCase(str2.charAt(0));
            }
            return str;
        }
        return this.subKind;
    }

    public String getAddress() {
        return internalGetAddress(", ");
    }

    public String getAddressNewLine() {
        return internalGetAddress("\n");
    }

    public GeoPos getGeoPos() {
        Double d;
        Double d2 = this.latitude;
        if (d2 == null || d2.doubleValue() == 0.0d || (d = this.longitude) == null || d.doubleValue() == 0.0d || getLocAccuracy() == LocationAccuracy.COUNTRY || getLocAccuracy() == LocationAccuracy.VOIVODESHIP || getLocAccuracy() == LocationAccuracy.DISTRICT || getLocAccuracy() == LocationAccuracy.MUNICIPALITY) {
            return null;
        }
        return new GeoPos(this.latitude.doubleValue(), this.longitude.doubleValue(), getAddress());
    }

    public LatLong getLatLong() {
        Double d;
        Double d2 = this.latitude;
        if (d2 == null || d2.doubleValue() == 0.0d || (d = this.longitude) == null || d.doubleValue() == 0.0d || getLocAccuracy() == LocationAccuracy.COUNTRY || getLocAccuracy() == LocationAccuracy.VOIVODESHIP || getLocAccuracy() == LocationAccuracy.DISTRICT || getLocAccuracy() == LocationAccuracy.MUNICIPALITY) {
            return null;
        }
        return new LatLong(this.latitude.doubleValue(), this.longitude.doubleValue());
    }

    protected String internalGetAddress(String str) {
        String str2 = "";
        StringBuilder sbAppend = new StringBuilder().append(!Utils.isStringNullOrEmpty(this.locality) ? this.locality : "").append(!Utils.isStringNullOrEmpty(this.street) ? str + this.street : "");
        if (!Utils.isStringNullOrEmpty(this.addrPoint)) {
            str2 = " " + this.addrPoint + (Utils.isStringNullOrEmpty(this.apartment) ? "" : "/" + this.apartment);
        }
        return sbAppend.append(str2).toString();
    }
}
