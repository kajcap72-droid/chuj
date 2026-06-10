package pl.net.abakus.eremiza.model;

import java.util.Date;
import pl.net.abakus.eremiza.model.enums.CatalogKind;

/* JADX INFO: loaded from: classes2.dex */
public class CatalogValue {
    private String code;
    private boolean deleted;
    private long id;
    private Integer kind;
    private transient CatalogKind kindEnum;
    private Date modified;
    private String name;

    public long getId() {
        return this.id;
    }

    public void setId(long j) {
        this.id = j;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String str) {
        this.code = str;
    }

    public CatalogKind getKind() {
        Integer num;
        if (this.kindEnum == null && (num = this.kind) != null) {
            this.kindEnum = CatalogKind.fromNumber(num.intValue());
        }
        return this.kindEnum;
    }

    public void setKind(CatalogKind catalogKind) {
        this.kindEnum = catalogKind;
        this.kind = catalogKind != null ? Integer.valueOf(catalogKind.getNumber()) : null;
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
}
