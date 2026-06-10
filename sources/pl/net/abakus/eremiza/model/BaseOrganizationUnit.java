package pl.net.abakus.eremiza.model;

/* JADX INFO: loaded from: classes2.dex */
public class BaseOrganizationUnit {
    private String address;
    private long id;
    private String name;
    private Long orgId;

    public long getId() {
        return this.id;
    }

    public void setId(long j) {
        this.id = j;
    }

    public Long getOrgId() {
        return this.orgId;
    }

    public void setOrgId(Long l) {
        this.orgId = l;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String str) {
        this.address = str;
    }
}
