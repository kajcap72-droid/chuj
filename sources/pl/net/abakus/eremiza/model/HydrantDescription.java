package pl.net.abakus.eremiza.model;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.core.view.ViewCompat;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.enums.HydrantKinds;

/* JADX INFO: loaded from: classes2.dex */
public class HydrantDescription implements Parcelable {
    public static final Parcelable.Creator<HydrantDescription> CREATOR = new Parcelable.Creator<HydrantDescription>() { // from class: pl.net.abakus.eremiza.model.HydrantDescription.1
        @Override // android.os.Parcelable.Creator
        public HydrantDescription createFromParcel(Parcel parcel) {
            return new HydrantDescription(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public HydrantDescription[] newArray(int i) {
            return new HydrantDescription[i];
        }
    };
    private static Paint textPaint;
    private Integer diameter;
    private Integer direction;
    private Integer distance;
    private Drawable icon;
    private HydrantKinds kind;
    private Double latitude;
    private Double longitude;
    private String position;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public HydrantDescription() {
    }

    private HydrantDescription(Parcel parcel) {
        int i = parcel.readInt();
        if (i != Integer.MIN_VALUE) {
            setKind(HydrantKinds.values()[i]);
        } else {
            setKind(null);
        }
        int i2 = parcel.readInt();
        if (i2 != Integer.MIN_VALUE) {
            setDirection(Integer.valueOf(i2));
        } else {
            setDirection(null);
        }
        int i3 = parcel.readInt();
        if (i3 != Integer.MIN_VALUE) {
            setDistance(Integer.valueOf(i3));
        } else {
            setDistance(null);
        }
        int i4 = parcel.readInt();
        if (i4 != Integer.MIN_VALUE) {
            setDiameter(Integer.valueOf(i4));
        } else {
            setDiameter(null);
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
        setPosition(parcel.readString());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(getKind() != null ? getKind().ordinal() : Integer.MIN_VALUE);
        parcel.writeInt(getDirection() != null ? getDirection().intValue() : Integer.MIN_VALUE);
        parcel.writeInt(getDistance() != null ? getDistance().intValue() : Integer.MIN_VALUE);
        parcel.writeInt(getDiameter() != null ? getDiameter().intValue() : Integer.MIN_VALUE);
        parcel.writeDouble(getLatitude() != null ? getLatitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeDouble(getLongitude() != null ? getLongitude().doubleValue() : Double.MIN_VALUE);
        parcel.writeString(getPosition());
    }

    public Integer getDirection() {
        return this.direction;
    }

    public void setDirection(Integer num) {
        this.direction = num;
    }

    public Integer getDistance() {
        return this.distance;
    }

    public void setDistance(Integer num) {
        this.distance = num;
    }

    public HydrantKinds getKind() {
        return this.kind;
    }

    public void setKind(HydrantKinds hydrantKinds) {
        if (hydrantKinds == null) {
            hydrantKinds = HydrantKinds.OTHER;
        }
        this.kind = hydrantKinds;
    }

    public String getPosition() {
        return this.position;
    }

    public void setPosition(String str) {
        this.position = str;
    }

    public Integer getDiameter() {
        return this.diameter;
    }

    public void setDiameter(Integer num) {
        this.diameter = num;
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

    public Drawable getIcon(Context context) {
        if (this.icon == null) {
            createIcon(context);
        }
        return this.icon;
    }

    public void createIcon(Context context) {
        this.icon = null;
        int i = AnonymousClass2.$SwitchMap$pl$net$abakus$eremiza$model$enums$HydrantKinds[getKind().ordinal()];
        if (i == 1) {
            if (getDiameter() != null) {
                if (getDiameter().intValue() >= 100) {
                    this.icon = getIcon(context, R.drawable.pillar_red, getDirection(), getDistance());
                    return;
                } else if (getDiameter().intValue() >= 80) {
                    this.icon = getIcon(context, R.drawable.pillar_orange, getDirection(), getDistance());
                    return;
                } else {
                    this.icon = getIcon(context, R.drawable.pillar_yellow, getDirection(), getDistance());
                    return;
                }
            }
            this.icon = getIcon(context, R.drawable.pillar_yellow, getDirection(), getDistance());
            return;
        }
        if (i == 2) {
            if (getDiameter() != null) {
                if (getDiameter().intValue() >= 100) {
                    this.icon = getIcon(context, R.drawable.underground_red, getDirection(), getDistance());
                    return;
                } else if (getDiameter().intValue() >= 80) {
                    this.icon = getIcon(context, R.drawable.underground_orange, getDirection(), getDistance());
                    return;
                } else {
                    this.icon = getIcon(context, R.drawable.underground_yellow, getDirection(), getDistance());
                    return;
                }
            }
            this.icon = getIcon(context, R.drawable.underground_yellow, getDirection(), getDistance());
            return;
        }
        if (i != 3) {
            if (i != 4) {
                return;
            }
            this.icon = getIcon(context, R.drawable.hydrant, getDirection(), getDistance());
        } else {
            if (getDiameter() != null) {
                if (getDiameter().intValue() >= 52) {
                    this.icon = getIcon(context, R.drawable.wall_red, getDirection(), getDistance());
                    return;
                } else if (getDiameter().intValue() >= 25) {
                    this.icon = getIcon(context, R.drawable.wall_orange, getDirection(), getDistance());
                    return;
                } else {
                    this.icon = getIcon(context, R.drawable.wall_yellow, getDirection(), getDistance());
                    return;
                }
            }
            this.icon = getIcon(context, R.drawable.wall_yellow, getDirection(), getDistance());
        }
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.model.HydrantDescription$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$HydrantKinds;

        static {
            int[] iArr = new int[HydrantKinds.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$HydrantKinds = iArr;
            try {
                iArr[HydrantKinds.PILLAR.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$HydrantKinds[HydrantKinds.UNDERGROUND.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$HydrantKinds[HydrantKinds.WALL.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$HydrantKinds[HydrantKinds.OTHER.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    private static Paint getTextPaint(Context context) {
        if (textPaint == null) {
            Paint paint = new Paint();
            textPaint = paint;
            paint.setColor(ViewCompat.MEASURED_STATE_MASK);
            textPaint.setStyle(Paint.Style.FILL);
            textPaint.setTextSize(context.getResources().getDimension(R.dimen.hydrant_text_size));
            textPaint.setFakeBoldText(true);
            textPaint.setAntiAlias(true);
            textPaint.setShadowLayer(3.0f, 0.0f, 0.0f, -1);
        }
        return textPaint;
    }

    private Drawable getIcon(Context context, int i, Integer num, Integer num2) {
        Bitmap bitmapRotateBitmap = Utils.rotateBitmap(context.getResources(), num.intValue(), R.drawable.arrow);
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(context.getResources(), i);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap((bitmapDecodeResource.getWidth() * 2) - 15, bitmapDecodeResource.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        canvas.drawBitmap(bitmapDecodeResource, bitmapDecodeResource.getWidth() - 15, 0.0f, (Paint) null);
        canvas.drawBitmap(bitmapRotateBitmap, 0.0f, 0.0f, (Paint) null);
        canvas.drawText(num2.toString() + "m", bitmapDecodeResource.getWidth() * 0.2f, bitmapDecodeResource.getHeight() * 0.75f, getTextPaint(context));
        return new BitmapDrawable(context.getResources(), bitmapCreateBitmap);
    }
}
