package pl.net.abakus.eremiza.model;

import java.util.Date;
import pl.net.abakus.eremiza.model.enums.AdmLevel;

/* JADX INFO: loaded from: classes2.dex */
public class Adm {
    private boolean deleted;
    private long id;
    private int level;
    private transient AdmLevel levelEnum;
    private Date modified;
    private String name;
    private Long parentId;
    private String teryt;

    public long getId() {
        return this.id;
    }

    public void setId(long j) {
        this.id = j;
    }

    public Long getParentId() {
        return this.parentId;
    }

    public void setParentId(Long l) {
        this.parentId = l;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public AdmLevel getLevel() {
        if (this.levelEnum == null) {
            this.levelEnum = AdmLevel.fromNumber(this.level);
        }
        return this.levelEnum;
    }

    public void setLevel(AdmLevel admLevel) {
        this.levelEnum = admLevel;
    }

    public String getTeryt() {
        return this.teryt;
    }

    public void setTeryt(String str) {
        this.teryt = str;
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

    public String toString() {
        return this.name;
    }
}
