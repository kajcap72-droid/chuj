package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Date;

/* JADX INFO: loaded from: classes2.dex */
public class BaseUser implements Parcelable {
    public static final Parcelable.Creator<BaseUser> CREATOR = new Parcelable.Creator<BaseUser>() { // from class: pl.net.abakus.eremiza.model.BaseUser.1
        @Override // android.os.Parcelable.Creator
        public BaseUser createFromParcel(Parcel parcel) {
            return new BaseUser(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public BaseUser[] newArray(int i) {
            return new BaseUser[i];
        }
    };
    private boolean authorized;
    private transient String bsisOuName;
    private boolean deleted;
    private String firstName;
    private long id;
    private String lastName;
    private String login;
    private Date modified;
    private String orgName;
    private String phoneNumber;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public BaseUser() {
    }

    public BaseUser(Parcel parcel) {
        setId(parcel.readLong());
        setLogin(parcel.readString());
        setOrgName(parcel.readString());
        setFirstName(parcel.readString());
        setLastName(parcel.readString());
        setPhoneNumber(parcel.readString());
        setBsisOuName(parcel.readString());
        setAuthorized(parcel.readInt() == 1);
        setModified(new Date(parcel.readLong()));
        setDeleted(parcel.readInt() == 1);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getId());
        parcel.writeString(getLogin());
        parcel.writeString(getOrgName());
        parcel.writeString(getFirstName());
        parcel.writeString(getLastName());
        parcel.writeString(getPhoneNumber());
        parcel.writeString(getBsisOuName());
        parcel.writeInt(getAuthorized() ? 1 : 0);
        parcel.writeLong(getModified().getTime());
        parcel.writeInt(isDeleted() ? 1 : 0);
    }

    public long getId() {
        return this.id;
    }

    public void setId(long j) {
        this.id = j;
    }

    public String getLogin() {
        return this.login;
    }

    public void setLogin(String str) {
        this.login = str;
    }

    public String getOrgName() {
        return this.orgName;
    }

    public void setOrgName(String str) {
        this.orgName = str;
    }

    public String getFirstName() {
        return this.firstName;
    }

    public void setFirstName(String str) {
        this.firstName = str;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setLastName(String str) {
        this.lastName = str;
    }

    public void setPhoneNumber(String str) {
        this.phoneNumber = str;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public String getBsisOuName() {
        return this.bsisOuName;
    }

    public void setBsisOuName(String str) {
        this.bsisOuName = str;
    }

    public boolean getAuthorized() {
        return this.authorized;
    }

    public void setAuthorized(boolean z) {
        this.authorized = z;
    }

    public Date getModified() {
        return this.modified;
    }

    public void setModified(Date date) {
        this.modified = date;
    }

    public boolean isDeleted() {
        return this.deleted;
    }

    public void setDeleted(boolean z) {
        this.deleted = z;
    }

    public String getName() {
        return this.firstName + " " + this.lastName;
    }

    public boolean isValid() {
        return getModified() != null;
    }

    public String toString() {
        return this.login;
    }
}
