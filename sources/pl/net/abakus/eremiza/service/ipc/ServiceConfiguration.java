package pl.net.abakus.eremiza.service.ipc;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes2.dex */
public class ServiceConfiguration implements Parcelable {
    public static final Parcelable.Creator<ServiceConfiguration> CREATOR = new Parcelable.Creator<ServiceConfiguration>() { // from class: pl.net.abakus.eremiza.service.ipc.ServiceConfiguration.1
        @Override // android.os.Parcelable.Creator
        public ServiceConfiguration createFromParcel(Parcel parcel) {
            return new ServiceConfiguration(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public ServiceConfiguration[] newArray(int i) {
            return new ServiceConfiguration[i];
        }
    };
    private String apiPasswordHash;
    private String apiPath;
    private String apiUserLogin;
    private boolean carAutoNavigate;
    private boolean carMode;
    private String fileDbAddress;
    private boolean localize;
    private int localizeInterval;
    private boolean showAlarmDialog;
    private boolean showDescription;
    private boolean showErrors;
    private Long userBsisId;
    private Long userBsisOuId;
    private Long userCcOrgId;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public ServiceConfiguration() {
    }

    private ServiceConfiguration(Parcel parcel) {
        setApiUserLogin(parcel.readString());
        setApiPasswordHash(parcel.readString());
        setApiPath(parcel.readString());
        setCarMode(parcel.readInt() == 1);
        setLocalize(parcel.readInt() == 1);
        setLocalizeInterval(parcel.readInt());
        setShowErrors(parcel.readInt() == 1);
        setShowAlarmDialog(parcel.readInt() == 1);
        setShowDescription(parcel.readInt() == 1);
        setCarAutoNavigate(parcel.readInt() == 1);
        setFileDbAddress(parcel.readString());
        long j = parcel.readLong();
        if (j != Long.MIN_VALUE) {
            setUserCcOrgId(Long.valueOf(j));
        } else {
            setUserCcOrgId(null);
        }
        long j2 = parcel.readLong();
        if (j2 != Long.MIN_VALUE) {
            setUserBsisId(Long.valueOf(j2));
        } else {
            setUserBsisId(null);
        }
        long j3 = parcel.readLong();
        if (j3 != Long.MIN_VALUE) {
            setUserBsisOuId(Long.valueOf(j3));
        } else {
            setUserBsisOuId(null);
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(getApiUserLogin());
        parcel.writeString(getApiPasswordHash());
        parcel.writeString(getApiPath());
        parcel.writeInt(getCarMode() ? 1 : 0);
        parcel.writeInt(getLocalize() ? 1 : 0);
        parcel.writeInt(getLocalizeInterval());
        parcel.writeInt(getShowErrors() ? 1 : 0);
        parcel.writeInt(getShowAlarmDialog() ? 1 : 0);
        parcel.writeInt(getShowDescription() ? 1 : 0);
        parcel.writeInt(getCarAutoNavigate() ? 1 : 0);
        parcel.writeString(getFileDbAddress());
        parcel.writeLong(getUserCcOrgId() != null ? getUserCcOrgId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getUserBsisId() != null ? getUserBsisId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getUserBsisOuId() != null ? getUserBsisOuId().longValue() : Long.MIN_VALUE);
    }

    public Long getUserBsisId() {
        return this.userBsisId;
    }

    public void setUserBsisId(Long l) {
        this.userBsisId = l;
    }

    public Long getUserBsisOuId() {
        return this.userBsisOuId;
    }

    public void setUserBsisOuId(Long l) {
        this.userBsisOuId = l;
    }

    public Long getUserCcOrgId() {
        return this.userCcOrgId;
    }

    public void setUserCcOrgId(Long l) {
        this.userCcOrgId = l;
    }

    public String getApiPath() {
        return this.apiPath;
    }

    public void setApiPath(String str) {
        this.apiPath = str;
    }

    public String getApiUserLogin() {
        return this.apiUserLogin;
    }

    public void setApiUserLogin(String str) {
        this.apiUserLogin = str;
    }

    public String getApiPasswordHash() {
        return this.apiPasswordHash;
    }

    public void setApiPasswordHash(String str) {
        this.apiPasswordHash = str;
    }

    public boolean getCarMode() {
        return this.carMode;
    }

    public void setCarMode(boolean z) {
        this.carMode = z;
    }

    public boolean getLocalize() {
        return this.localize;
    }

    public void setLocalize(boolean z) {
        this.localize = z;
    }

    public int getLocalizeInterval() {
        int i = this.localizeInterval;
        if (i < 1) {
            return 1;
        }
        return i;
    }

    public void setLocalizeInterval(int i) {
        this.localizeInterval = i;
    }

    public boolean getShowErrors() {
        return this.showErrors;
    }

    public void setShowErrors(boolean z) {
        this.showErrors = z;
    }

    public boolean getShowAlarmDialog() {
        return this.showAlarmDialog;
    }

    public void setShowAlarmDialog(boolean z) {
        this.showAlarmDialog = z;
    }

    public boolean getShowDescription() {
        return this.showDescription;
    }

    public void setShowDescription(boolean z) {
        this.showDescription = z;
    }

    public boolean getCarAutoNavigate() {
        return this.carAutoNavigate;
    }

    public void setCarAutoNavigate(boolean z) {
        this.carAutoNavigate = z;
    }

    public String getFileDbAddress() {
        return this.fileDbAddress;
    }

    public void setFileDbAddress(String str) {
        this.fileDbAddress = str;
    }
}
