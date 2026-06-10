package pl.net.abakus.eremiza.framework;

import androidx.core.view.ViewCompat;
import java.security.GeneralSecurityException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import kotlin.UByte;

/* JADX INFO: loaded from: classes2.dex */
public class SCrypt {
    private static int R(int i, int i2) {
        return (i >>> (32 - i2)) | (i << i2);
    }

    public static byte[] hash(byte[] bArr, byte[] bArr2, int i, int i2, int i3, int i4) throws GeneralSecurityException {
        if (i < 2 || ((i - 1) & i) != 0) {
            throw new IllegalArgumentException("N must be a power of 2 greater than 1");
        }
        if (i > ViewCompat.MEASURED_SIZE_MASK / i2) {
            throw new IllegalArgumentException("Parameter N is too large");
        }
        if (i2 > ViewCompat.MEASURED_SIZE_MASK / i3) {
            throw new IllegalArgumentException("Parameter r is too large");
        }
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(bArr, "HmacSHA256"));
        byte[] bArr3 = new byte[i4];
        int i5 = i2 * 128;
        byte[] bArr4 = new byte[i5 * i3];
        byte[] bArr5 = new byte[i2 * 256];
        byte[] bArr6 = new byte[i5 * i];
        pbkdf2(mac, bArr2, 1, bArr4, i3 * 128 * i2);
        for (int i6 = 0; i6 < i3; i6++) {
            smix(bArr4, i6 * 128 * i2, i2, i, bArr6, bArr5);
        }
        pbkdf2(mac, bArr4, 1, bArr3, i4);
        return bArr3;
    }

    private static void smix(byte[] bArr, int i, int i2, int i3, byte[] bArr2, byte[] bArr3) {
        int i4 = i2 * 128;
        System.arraycopy(bArr, i, bArr3, 0, i4);
        for (int i5 = 0; i5 < i3; i5++) {
            System.arraycopy(bArr3, 0, bArr2, i5 * i4, i4);
            blockmix_salsa8(bArr3, 0, i4, i2);
        }
        for (int i6 = 0; i6 < i3; i6++) {
            blockxor(bArr2, (integerify(bArr3, 0, i2) & (i3 - 1)) * i4, bArr3, 0, i4);
            blockmix_salsa8(bArr3, 0, i4, i2);
        }
        System.arraycopy(bArr3, 0, bArr, i, i4);
    }

    private static void blockmix_salsa8(byte[] bArr, int i, int i2, int i3) {
        byte[] bArr2 = new byte[64];
        int i4 = i3 * 2;
        System.arraycopy(bArr, ((i4 - 1) * 64) + i, bArr2, 0, 64);
        for (int i5 = 0; i5 < i4; i5++) {
            int i6 = i5 * 64;
            blockxor(bArr, i6, bArr2, 0, 64);
            salsa20_8(bArr2);
            System.arraycopy(bArr2, 0, bArr, i6 + i2, 64);
        }
        for (int i7 = 0; i7 < i3; i7++) {
            System.arraycopy(bArr, (i7 * 128) + i2, bArr, (i7 * 64) + i, 64);
        }
        for (int i8 = 0; i8 < i3; i8++) {
            System.arraycopy(bArr, (((i8 * 2) + 1) * 64) + i2, bArr, ((i8 + i3) * 64) + i, 64);
        }
    }

    private static void salsa20_8(byte[] bArr) {
        char c;
        int[] iArr = new int[16];
        int[] iArr2 = new int[16];
        int i = 0;
        int i2 = 0;
        while (true) {
            c = 3;
            if (i2 >= 16) {
                break;
            }
            int i3 = i2 * 4;
            int i4 = bArr[i3] & UByte.MAX_VALUE;
            iArr[i2] = i4;
            int i5 = ((bArr[i3 + 1] & UByte.MAX_VALUE) << 8) | i4;
            iArr[i2] = i5;
            int i6 = i5 | ((bArr[i3 + 2] & UByte.MAX_VALUE) << 16);
            iArr[i2] = i6;
            iArr[i2] = ((bArr[i3 + 3] & UByte.MAX_VALUE) << 24) | i6;
            i2++;
        }
        System.arraycopy(iArr, 0, iArr2, 0, 16);
        int i7 = 8;
        while (i7 > 0) {
            int iR = iArr2[4] ^ R(iArr2[i] + iArr2[12], 7);
            iArr2[4] = iR;
            int iR2 = R(iR + iArr2[i], 9) ^ iArr2[8];
            iArr2[8] = iR2;
            int iR3 = R(iR2 + iArr2[4], 13) ^ iArr2[12];
            iArr2[12] = iR3;
            iArr2[i] = R(iR3 + iArr2[8], 18) ^ iArr2[i];
            int iR4 = iArr2[9] ^ R(iArr2[5] + iArr2[1], 7);
            iArr2[9] = iR4;
            int iR5 = R(iR4 + iArr2[5], 9) ^ iArr2[13];
            iArr2[13] = iR5;
            int iR6 = R(iR5 + iArr2[9], 13) ^ iArr2[1];
            iArr2[1] = iR6;
            iArr2[5] = R(iR6 + iArr2[13], 18) ^ iArr2[5];
            int i8 = i;
            int iR7 = R(iArr2[10] + iArr2[6], 7) ^ iArr2[14];
            iArr2[14] = iR7;
            int iR8 = iArr2[2] ^ R(iR7 + iArr2[10], 9);
            iArr2[2] = iR8;
            int iR9 = iArr2[6] ^ R(iR8 + iArr2[14], 13);
            iArr2[6] = iR9;
            iArr2[10] = iArr2[10] ^ R(iR9 + iArr2[2], 18);
            char c2 = c;
            int iR10 = iArr2[c] ^ R(iArr2[15] + iArr2[11], 7);
            iArr2[c2] = iR10;
            int iR11 = R(iR10 + iArr2[15], 9) ^ iArr2[7];
            iArr2[7] = iR11;
            int iR12 = R(iR11 + iArr2[c2], 13) ^ iArr2[11];
            iArr2[11] = iR12;
            iArr2[15] = R(iR12 + iArr2[7], 18) ^ iArr2[15];
            int iR13 = iArr2[1] ^ R(iArr2[i8] + iArr2[c2], 7);
            iArr2[1] = iR13;
            int iR14 = R(iR13 + iArr2[i8], 9) ^ iArr2[2];
            iArr2[2] = iR14;
            int iR15 = R(iR14 + iArr2[1], 13) ^ iArr2[c2];
            iArr2[c2] = iR15;
            iArr2[i8] = R(iR15 + iArr2[2], 18) ^ iArr2[i8];
            int iR16 = iArr2[6] ^ R(iArr2[5] + iArr2[4], 7);
            iArr2[6] = iR16;
            int iR17 = R(iR16 + iArr2[5], 9) ^ iArr2[7];
            iArr2[7] = iR17;
            int iR18 = R(iR17 + iArr2[6], 13) ^ iArr2[4];
            iArr2[4] = iR18;
            iArr2[5] = R(iR18 + iArr2[7], 18) ^ iArr2[5];
            int iR19 = iArr2[11] ^ R(iArr2[10] + iArr2[9], 7);
            iArr2[11] = iR19;
            int iR20 = R(iR19 + iArr2[10], 9) ^ iArr2[8];
            iArr2[8] = iR20;
            int iR21 = R(iR20 + iArr2[11], 13) ^ iArr2[9];
            iArr2[9] = iR21;
            iArr2[10] = R(iR21 + iArr2[8], 18) ^ iArr2[10];
            int iR22 = iArr2[12] ^ R(iArr2[15] + iArr2[14], 7);
            iArr2[12] = iR22;
            int iR23 = R(iR22 + iArr2[15], 9) ^ iArr2[13];
            iArr2[13] = iR23;
            int iR24 = R(iR23 + iArr2[12], 13) ^ iArr2[14];
            iArr2[14] = iR24;
            iArr2[15] = R(iR24 + iArr2[13], 18) ^ iArr2[15];
            i7 -= 2;
            i = i8;
            c = c2;
        }
        int i9 = i;
        while (i < 16) {
            iArr[i] = iArr2[i] + iArr[i];
            i++;
        }
        for (int i10 = i9; i10 < 16; i10++) {
            int i11 = i10 * 4;
            int i12 = iArr[i10];
            bArr[i11] = (byte) (i12 & 255);
            bArr[i11 + 1] = (byte) ((i12 >> 8) & 255);
            bArr[i11 + 2] = (byte) ((i12 >> 16) & 255);
            bArr[i11 + 3] = (byte) ((i12 >> 24) & 255);
        }
    }

    private static void blockxor(byte[] bArr, int i, byte[] bArr2, int i2, int i3) {
        for (int i4 = 0; i4 < i3; i4++) {
            int i5 = i2 + i4;
            bArr2[i5] = (byte) (bArr2[i5] ^ bArr[i + i4]);
        }
    }

    private static int integerify(byte[] bArr, int i, int i2) {
        int i3 = i + (((i2 * 2) - 1) * 64);
        return ((bArr[i3 + 3] & UByte.MAX_VALUE) << 24) | (bArr[i3] & UByte.MAX_VALUE) | ((bArr[i3 + 1] & UByte.MAX_VALUE) << 8) | ((bArr[i3 + 2] & UByte.MAX_VALUE) << 16);
    }

    private static void pbkdf2(Mac mac, byte[] bArr, int i, byte[] bArr2, int i2) throws GeneralSecurityException {
        int macLength = mac.getMacLength();
        double d = i2;
        double d2 = macLength;
        if (d > (Math.pow(2.0d, 32.0d) - 1.0d) * d2) {
            throw new GeneralSecurityException("Requested key length too long");
        }
        byte[] bArr3 = new byte[macLength];
        byte[] bArr4 = new byte[macLength];
        byte[] bArr5 = new byte[bArr.length + 4];
        int iCeil = (int) Math.ceil(d / d2);
        int i3 = i2 - ((iCeil - 1) * macLength);
        System.arraycopy(bArr, 0, bArr5, 0, bArr.length);
        int i4 = 1;
        while (i4 <= iCeil) {
            bArr5[bArr.length] = (byte) ((i4 >> 24) & 255);
            bArr5[bArr.length + 1] = (byte) ((i4 >> 16) & 255);
            bArr5[bArr.length + 2] = (byte) ((i4 >> 8) & 255);
            bArr5[bArr.length + 3] = (byte) (i4 & 255);
            mac.update(bArr5);
            mac.doFinal(bArr3, 0);
            System.arraycopy(bArr3, 0, bArr4, 0, macLength);
            for (int i5 = 1; i5 < i; i5++) {
                mac.update(bArr3);
                mac.doFinal(bArr3, 0);
                for (int i6 = 0; i6 < macLength; i6++) {
                    bArr4[i6] = (byte) (bArr4[i6] ^ bArr3[i6]);
                }
            }
            System.arraycopy(bArr4, 0, bArr2, (i4 - 1) * macLength, i4 == iCeil ? i3 : macLength);
            i4++;
        }
    }
}
