package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class SyncMessage implements Parcelable {
    public static final Parcelable.Creator<SyncMessage> CREATOR = new Parcelable.Creator<SyncMessage>() { // from class: pl.net.abakus.eremiza.model.SyncMessage.1
        @Override // android.os.Parcelable.Creator
        public SyncMessage createFromParcel(Parcel parcel) {
            return new SyncMessage(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public SyncMessage[] newArray(int i) {
            return new SyncMessage[i];
        }
    };
    private transient Alarm alarm;
    private transient ChatMessage chatMessage;
    private JsonObject content;
    private long contentId;
    private transient Note note;
    private Integer syncKind;
    private transient SyncKind syncKindEnum;
    private transient BaseUser user;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public SyncMessage(SyncKind syncKind) {
        setSyncKind(syncKind);
    }

    public SyncMessage(Alarm alarm) {
        this(SyncKind.ALARM);
        this.alarm = alarm;
    }

    private SyncMessage(Parcel parcel) {
        setContentId(parcel.readLong());
        int i = parcel.readInt();
        if (i >= 0 && i < SyncKind.values().length) {
            SyncKind syncKind = SyncKind.values()[i];
            setSyncKind(syncKind);
            switch (AnonymousClass2.$SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[syncKind.ordinal()]) {
                case 1:
                case 2:
                case 3:
                    this.alarm = (Alarm) parcel.readParcelable(Alarm.class.getClassLoader());
                    break;
                case 4:
                    this.note = (Note) parcel.readParcelable(Note.class.getClassLoader());
                    break;
                case 5:
                    this.chatMessage = (ChatMessage) parcel.readParcelable(ChatMessage.class.getClassLoader());
                    break;
                case 6:
                    this.user = (BaseUser) parcel.readParcelable(BaseUser.class.getClassLoader());
                    break;
            }
            return;
        }
        String string = parcel.readString();
        if (!Utils.isStringNullOrEmpty(string)) {
            setContent(new JsonParser().parse(string).getAsJsonObject());
        } else {
            setContent(null);
        }
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.model.SyncMessage$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind;

        static {
            int[] iArr = new int[SyncKind.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind = iArr;
            try {
                iArr[SyncKind.ALARM.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.ALARM_STATUS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.ALARM_DELIVERY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.NOTE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.CHAT_MESSAGE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[SyncKind.NEW_USER.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getContentId());
        if (getSyncKind() != null) {
            parcel.writeInt(getSyncKind().ordinal());
            switch (AnonymousClass2.$SwitchMap$pl$net$abakus$eremiza$model$enums$SyncKind[getSyncKind().ordinal()]) {
                case 1:
                case 2:
                case 3:
                    parcel.writeParcelable(this.alarm, i);
                    break;
                case 4:
                    parcel.writeParcelable(this.note, i);
                    break;
                case 5:
                    parcel.writeParcelable(this.chatMessage, i);
                    break;
                case 6:
                    parcel.writeParcelable(this.user, i);
                    break;
            }
            return;
        }
        parcel.writeInt(-1);
        parcel.writeString(getContent() != null ? getContent().toString() : null);
    }

    public long getContentId() {
        return this.contentId;
    }

    public void setContentId(long j) {
        this.contentId = j;
    }

    public JsonObject getContent() {
        return this.content;
    }

    public void setContent(JsonObject jsonObject) {
        this.content = jsonObject;
    }

    public SyncKind getSyncKind() {
        Integer num;
        if (this.syncKindEnum == null && (num = this.syncKind) != null) {
            this.syncKindEnum = SyncKind.fromNumber(num.intValue());
        }
        return this.syncKindEnum;
    }

    public void setSyncKind(SyncKind syncKind) {
        this.syncKindEnum = syncKind;
        this.syncKind = syncKind != null ? Integer.valueOf(syncKind.getNumber()) : null;
    }

    public Note getNote() {
        if (this.note == null && this.content != null && getSyncKind() == SyncKind.NOTE) {
            try {
                this.note = (Note) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson((JsonElement) this.content, Note.class);
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        return this.note;
    }

    public Alarm getAlarm() {
        if (this.alarm == null && this.content != null && (getSyncKind() == SyncKind.ALARM || getSyncKind() == SyncKind.ALARM_STATUS || getSyncKind() == SyncKind.ALARM_DELIVERY)) {
            try {
                this.alarm = (Alarm) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson((JsonElement) this.content, Alarm.class);
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        return this.alarm;
    }

    public ChatMessage getChatMessage() {
        if (this.chatMessage == null && this.content != null && getSyncKind() == SyncKind.CHAT_MESSAGE) {
            try {
                this.chatMessage = (ChatMessage) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson((JsonElement) this.content, ChatMessage.class);
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        return this.chatMessage;
    }

    public BaseUser getUser() {
        if (this.user == null && this.content != null && getSyncKind() == SyncKind.NEW_USER) {
            try {
                this.user = (BaseUser) new GsonBuilder().setDateFormat(Constants.JSON_DATE_FORMAT).create().fromJson((JsonElement) this.content, BaseUser.class);
            } catch (Exception e) {
                Utils.log(e);
            }
        }
        return this.user;
    }
}
