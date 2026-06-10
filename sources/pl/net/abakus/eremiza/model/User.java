package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Iterator;
import java.util.List;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.Permission;

/* JADX INFO: loaded from: classes2.dex */
public class User extends BaseUser {
    public static final Parcelable.Creator<User> CREATOR = new Parcelable.Creator<User>() { // from class: pl.net.abakus.eremiza.model.User.1
        @Override // android.os.Parcelable.Creator
        public User createFromParcel(Parcel parcel) {
            return new User(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public User[] newArray(int i) {
            return new User[i];
        }
    };
    private long bsisId;
    private Integer bsisKind;
    private transient BsisKind bsisKindEnum;
    private String bsisName;
    private long bsisOuId;
    private Double bsisOuLatitude;
    private Double bsisOuLongitude;
    private String bsisOuName;
    private Long ccOrgId;
    private boolean is2FaEnabled;
    private transient boolean loggedIn;
    private boolean mobileAccess;
    private boolean orgAdmin;
    private boolean orgEnabled;
    private long orgId;
    private Integer passChangeDays;
    private boolean passMustChange;
    private transient String passwordHash;
    private List<Integer> permissionList;

    public User() {
    }

    public User(Parcel parcel) {
        super(parcel);
    }

    public long getOrgId() {
        return this.orgId;
    }

    public void setOrgId(long j) {
        this.orgId = j;
    }

    public Long getCcOrgId() {
        return this.ccOrgId;
    }

    public void setCcOrgId(Long l) {
        this.ccOrgId = l;
    }

    public long getBsisId() {
        return this.bsisId;
    }

    public void setBsisId(long j) {
        this.bsisId = j;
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

    public long getBsisOuId() {
        return this.bsisOuId;
    }

    public void setBsisOuId(long j) {
        this.bsisOuId = j;
    }

    public String getBsisName() {
        return this.bsisName;
    }

    public void setBsisName(String str) {
        this.bsisName = str;
    }

    @Override // pl.net.abakus.eremiza.model.BaseUser
    public String getBsisOuName() {
        return this.bsisOuName;
    }

    @Override // pl.net.abakus.eremiza.model.BaseUser
    public void setBsisOuName(String str) {
        this.bsisOuName = str;
    }

    public Double getBsisOuLatitude() {
        return this.bsisOuLatitude;
    }

    public void setBsisOuLatitude(Double d) {
        this.bsisOuLatitude = d;
    }

    public Double getBsisOuLongitude() {
        return this.bsisOuLongitude;
    }

    public void setBsisOuLongitude(Double d) {
        this.bsisOuLongitude = d;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }

    public void setPasswordHash(String str) {
        this.passwordHash = str;
    }

    public boolean getMobileAccess() {
        return this.mobileAccess;
    }

    public void setMobileAccess(boolean z) {
        this.mobileAccess = z;
    }

    public boolean getOrgAdmin() {
        return this.orgAdmin;
    }

    public void setOrgAdmin(boolean z) {
        this.orgAdmin = z;
    }

    public boolean getOrgEnabled() {
        return this.orgEnabled;
    }

    public void setOrgEnabled(boolean z) {
        this.orgEnabled = z;
    }

    public boolean get2FaEnabled() {
        return this.is2FaEnabled;
    }

    public void set2FaEnabled(boolean z) {
        this.is2FaEnabled = z;
    }

    public boolean getPassMustChange() {
        return this.passMustChange;
    }

    public void setPassMustChange(boolean z) {
        this.passMustChange = z;
    }

    public Integer getPassChangeDays() {
        return this.passChangeDays;
    }

    public void setPassChangeDays(Integer num) {
        this.passChangeDays = num;
    }

    public List<Integer> getPermissionList() {
        return this.permissionList;
    }

    public void setPermissionList(List<Integer> list) {
        this.permissionList = list;
    }

    public boolean getLoggedIn() {
        return this.loggedIn;
    }

    public void setLoggedIn(boolean z) {
        this.loggedIn = z;
    }

    public boolean hasPermission(Permission permission) {
        List<Integer> list = this.permissionList;
        if (list == null || list.size() <= 0) {
            return false;
        }
        Iterator<Integer> it = this.permissionList.iterator();
        while (it.hasNext()) {
            if (it.next().equals(Integer.valueOf(permission.getNumber()))) {
                return true;
            }
        }
        return false;
    }
}
