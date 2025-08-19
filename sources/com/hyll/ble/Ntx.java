package com.hyll.ble;

import com.hyll.Utils.Hex;

/* loaded from: classes2.dex */
public class Ntx {
    char[] En_De_Code = {1, 0, 0, 0, 1, 0, 1, 1, 1, 1, 0, 1, 0, 0, 0, 1, 1, 1, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0, 0, 0, 1, 1};
    char[] Key = new char[8];

    class zHope {
        char[] data;
        long longc;

        zHope() {
        }
    }

    public int NtxEncodet(char[] cArr, char[] cArr2, int i) {
        char[] cArr3 = new char[4];
        char[] cArr4 = new char[4];
        if (i % 4 != 0) {
            return -1;
        }
        LoadManufCode1();
        for (int i2 = 0; i2 < i; i2 += 4) {
            System.arraycopy(cArr, i2, cArr3, 0, 4);
            Encrypt(cArr3, cArr4);
            System.arraycopy(cArr4, 0, cArr2, i2, 4);
        }
        return 0;
    }

    public int NtxDecodet(char[] cArr, char[] cArr2, int i) {
        char[] cArr3 = new char[4];
        char[] cArr4 = new char[4];
        if (i % 4 != 0) {
            return -1;
        }
        LoadManufCode1();
        for (int i2 = 0; i2 < i; i2 += 4) {
            System.arraycopy(cArr, i2, cArr3, 0, 4);
            Decrypt(cArr3, cArr4);
            System.arraycopy(cArr4, 0, cArr2, i2, 4);
        }
        return 0;
    }

    public String NtxEncode(String str, String str2) {
        char[] cArr = new char[4];
        char[] cArr2 = new char[4];
        char[] cArrHex2char = Hex.hex2char(str);
        char[] cArrHex2char2 = Hex.hex2char(str2);
        char[] cArr3 = new char[8];
        int length = str2.length() / 2;
        if (length % 4 != 0) {
            return "";
        }
        LoadManufCode(cArrHex2char);
        for (int i = 0; i < length; i += 4) {
            System.arraycopy(cArrHex2char2, i, cArr, 0, 4);
            Encrypt(cArr, cArr2);
            System.arraycopy(cArr2, 0, cArr3, i, 4);
        }
        return Hex.char2hex(cArr3);
    }

    public int NtxDecode(char[] cArr, char[] cArr2, char[] cArr3, int i) {
        char[] cArr4 = new char[4];
        char[] cArr5 = new char[4];
        if (i % 4 != 0) {
            return -1;
        }
        LoadManufCode(cArr);
        for (int i2 = 0; i2 < i; i2 += 4) {
            System.arraycopy(cArr4, 0, cArr2, i2, 4);
            Decrypt(cArr4, cArr5);
            System.arraycopy(cArr3, i2, cArr5, 0, 4);
        }
        return 0;
    }

    public void Encrypt(char[] cArr, char[] cArr2) {
        char[] cArr3 = (char[]) cArr.clone();
        for (char c = '\b'; c > 0; c = (char) (c - 1)) {
            for (char c2 = '9'; c2 > 0; c2 = (char) (c2 - 1)) {
                char c3 = cArr3[0];
                char c4 = (c3 & 2) > 0 ? (char) 1 : (char) 0;
                if ((cArr3[1] & 2) > 0) {
                    c4 = (char) (c4 | 2);
                }
                char c5 = cArr3[2];
                if ((c5 & 16) > 0) {
                    c4 = (char) (c4 | 4);
                }
                char c6 = cArr3[3];
                if ((c6 & 4) > 0) {
                    c4 = (char) (c4 | '\b');
                }
                if ((c6 & 128) > 0) {
                    c4 = (char) (c4 | 16);
                }
                char c7 = (char) (this.En_De_Code[c4 & 31] ^ (((c3 ^ this.Key[0]) ^ c5) & 255));
                loopr(cArr3);
                if ((c7 & 1) > 0) {
                    cArr3[3] = (char) (cArr3[3] | 128);
                }
                char[] cArr4 = this.Key;
                char c8 = cArr4[0];
                char c9 = (char) (c8 & 1 & 255);
                char c10 = (char) (c8 >> 1);
                cArr4[0] = c10;
                char c11 = cArr4[1];
                if ((c11 & 1) > 0) {
                    cArr4[0] = (char) (c10 | 128);
                }
                char c12 = (char) (c11 >> 1);
                cArr4[1] = c12;
                char c13 = cArr4[2];
                if ((c13 & 1) > 0) {
                    cArr4[1] = (char) (c12 | 128);
                }
                char c14 = (char) (c13 >> 1);
                cArr4[2] = c14;
                char c15 = cArr4[3];
                if ((c15 & 1) > 0) {
                    cArr4[2] = (char) (c14 | 128);
                }
                char c16 = (char) (c15 >> 1);
                cArr4[3] = c16;
                char c17 = cArr4[4];
                if ((c17 & 1) > 0) {
                    cArr4[3] = (char) (c16 | 128);
                }
                char c18 = (char) (c17 >> 1);
                cArr4[4] = c18;
                char c19 = cArr4[5];
                if ((c19 & 1) > 0) {
                    cArr4[4] = (char) (c18 | 128);
                }
                char c20 = (char) (c19 >> 1);
                cArr4[5] = c20;
                char c21 = cArr4[6];
                if ((c21 & 1) > 0) {
                    cArr4[5] = (char) (c20 | 128);
                }
                char c22 = (char) (c21 >> 1);
                cArr4[6] = c22;
                char c23 = cArr4[7];
                if ((c23 & 1) > 0) {
                    cArr4[6] = (char) (c22 | 128);
                }
                char c24 = (char) (c23 >> 1);
                cArr4[7] = c24;
                if ((c9 & 1) > 0) {
                    cArr4[7] = (char) (c24 | 128);
                }
            }
        }
        for (char c25 = '\b'; c25 > 0; c25 = (char) (c25 - 1)) {
            char[] cArr5 = this.Key;
            char c26 = cArr5[7];
            char c27 = (char) (c26 & 128 & 255);
            char c28 = (char) (c26 << 1);
            cArr5[7] = c28;
            char c29 = cArr5[6];
            if ((c29 & 128) > 0) {
                cArr5[7] = (char) (c28 | 1);
            }
            char c30 = (char) (c29 << 1);
            cArr5[6] = c30;
            char c31 = cArr5[5];
            if ((c31 & 128) > 0) {
                cArr5[6] = (char) (c30 | 1);
            }
            char c32 = (char) (c31 << 1);
            cArr5[5] = c32;
            char c33 = cArr5[4];
            if ((c33 & 128) > 0) {
                cArr5[5] = (char) (c32 | 1);
            }
            char c34 = (char) (c33 << 1);
            cArr5[4] = c34;
            char c35 = cArr5[3];
            if ((c35 & 128) > 0) {
                cArr5[4] = (char) (c34 | 1);
            }
            char c36 = (char) (c35 << 1);
            cArr5[3] = c36;
            char c37 = cArr5[2];
            if ((c37 & 128) > 0) {
                cArr5[3] = (char) (c36 | 1);
            }
            char c38 = (char) (c37 << 1);
            cArr5[2] = c38;
            char c39 = cArr5[1];
            if ((c39 & 128) > 0) {
                cArr5[2] = (char) (c38 | 1);
            }
            char c40 = (char) (c39 << 1);
            cArr5[1] = c40;
            char c41 = cArr5[0];
            if ((c41 & 128) > 0) {
                cArr5[1] = (char) (c40 | 1);
            }
            char c42 = (char) (c41 << 1);
            cArr5[0] = c42;
            if ((c27 & 128) > 0) {
                cArr5[0] = (char) (c42 | 1);
            }
        }
        System.arraycopy(cArr3, 0, cArr2, 0, 4);
    }

    public void Decrypt(char[] cArr, char[] cArr2) {
        char[] cArr3 = (char[]) cArr.clone();
        char c = '\b';
        char c2 = '\b';
        while (true) {
            char c3 = 0;
            if (c2 <= 0) {
                break;
            }
            char c4 = '9';
            while (c4 > 0) {
                char c5 = (cArr3[c3] & 1) > 0 ? (char) 1 : c3;
                char c6 = cArr3[1];
                if ((c6 & 1) > 0) {
                    c5 = (char) (c5 | 2);
                }
                if ((cArr3[2] & c) > 0) {
                    c5 = (char) (c5 | 4);
                }
                char c7 = cArr3[3];
                if ((c7 & 2) > 0) {
                    c5 = (char) (c5 | '\b');
                }
                if ((c7 & '@') > 0) {
                    c5 = (char) (c5 | 16);
                }
                char c8 = (char) ((((char) (this.En_De_Code[c5 & 31] << 7)) ^ ((this.Key[c3] ^ c6) ^ c7)) & 255);
                loopl(cArr3);
                if ((c8 & 128) > 0) {
                    cArr3[c3] = (char) (cArr3[c3] | 1);
                }
                char[] cArr4 = this.Key;
                char c9 = cArr4[7];
                char c10 = (char) (c9 & 128 & 255);
                char c11 = (char) (c9 << 1);
                cArr4[7] = c11;
                char c12 = cArr4[6];
                if ((c12 & 128) > 0) {
                    cArr4[7] = (char) (c11 | 1);
                }
                char c13 = (char) (c12 << 1);
                cArr4[6] = c13;
                char c14 = cArr4[5];
                if ((c14 & 128) > 0) {
                    cArr4[6] = (char) (c13 | 1);
                }
                char c15 = (char) (c14 << 1);
                cArr4[5] = c15;
                char c16 = cArr4[4];
                if ((c16 & 128) > 0) {
                    cArr4[5] = (char) (c15 | 1);
                }
                char c17 = (char) (c16 << 1);
                cArr4[4] = c17;
                char c18 = cArr4[3];
                if ((c18 & 128) > 0) {
                    cArr4[4] = (char) (c17 | 1);
                }
                char c19 = (char) (c18 << 1);
                cArr4[3] = c19;
                char c20 = cArr4[2];
                if ((c20 & 128) > 0) {
                    cArr4[3] = (char) (c19 | 1);
                }
                char c21 = (char) (c20 << 1);
                cArr4[2] = c21;
                char c22 = cArr4[1];
                if ((c22 & 128) > 0) {
                    cArr4[2] = (char) (c21 | 1);
                }
                char c23 = (char) (c22 << 1);
                cArr4[1] = c23;
                char c24 = cArr4[0];
                if ((c24 & 128) > 0) {
                    cArr4[1] = (char) (c23 | 1);
                }
                char c25 = (char) (c24 << 1);
                cArr4[0] = c25;
                if ((c10 & 128) > 0) {
                    cArr4[0] = (char) (c25 | 1);
                }
                c4 = (char) (c4 - 1);
                c = '\b';
                c3 = 0;
            }
            c2 = (char) (c2 - 1);
            c = '\b';
        }
        for (char c26 = '\b'; c26 > 0; c26 = (char) (c26 - 1)) {
            char[] cArr5 = this.Key;
            char c27 = cArr5[0];
            char c28 = (char) (c27 & 1 & 255);
            char c29 = (char) (c27 >> 1);
            cArr5[0] = c29;
            char c30 = cArr5[1];
            if ((c30 & 1) > 0) {
                cArr5[0] = (char) (c29 | 128);
            }
            char c31 = (char) (c30 >> 1);
            cArr5[1] = c31;
            char c32 = cArr5[2];
            if ((c32 & 1) > 0) {
                cArr5[1] = (char) (c31 | 128);
            }
            char c33 = (char) (c32 >> 1);
            cArr5[2] = c33;
            char c34 = cArr5[3];
            if ((c34 & 1) > 0) {
                cArr5[2] = (char) (c33 | 128);
            }
            char c35 = (char) (c34 >> 1);
            cArr5[3] = c35;
            char c36 = cArr5[4];
            if ((c36 & 1) > 0) {
                cArr5[3] = (char) (c35 | 128);
            }
            char c37 = (char) (c36 >> 1);
            cArr5[4] = c37;
            char c38 = cArr5[5];
            if ((c38 & 1) > 0) {
                cArr5[4] = (char) (c37 | 128);
            }
            char c39 = (char) (c38 >> 1);
            cArr5[5] = c39;
            char c40 = cArr5[6];
            if ((c40 & 1) > 0) {
                cArr5[5] = (char) (c39 | 128);
            }
            char c41 = (char) (c40 >> 1);
            cArr5[6] = c41;
            char c42 = cArr5[7];
            if ((c42 & 1) > 0) {
                cArr5[6] = (char) (c41 | 128);
            }
            char c43 = (char) (c42 >> 1);
            cArr5[7] = c43;
            if ((c28 & 1) > 0) {
                cArr5[7] = (char) (c43 | 128);
            }
        }
        System.arraycopy(cArr3, 0, cArr2, 0, 4);
    }

    void LoadManufCode(char[] cArr) {
        char[] cArr2 = this.Key;
        cArr2[0] = cArr[0];
        cArr2[1] = cArr[1];
        cArr2[2] = cArr[2];
        cArr2[3] = (char) ((cArr[3] & 255) ^ 60);
        cArr2[4] = (char) ((cArr[4] & 255) ^ 90);
        cArr2[5] = cArr[5];
        cArr2[6] = cArr[6];
        cArr2[7] = cArr[7];
    }

    void loopl(char[] cArr) {
        cArr[0] = (char) (r1 & 255);
        cArr[1] = (char) (r1 & 255);
        long jAbs = (((((Math.abs((int) cArr[0]) + (Math.abs((int) cArr[1]) << 8)) + (Math.abs((int) cArr[2]) << 16)) + (Math.abs((int) cArr[3]) << 24)) * 2) / 256) / 256;
        cArr[2] = (char) (jAbs & 255);
        cArr[3] = (char) ((jAbs / 256) & 255);
    }

    void loopr(char[] cArr) {
        cArr[0] = (char) (r1 & 255);
        cArr[1] = (char) (r1 & 255);
        long jAbs = (((((Math.abs((int) cArr[0]) + (Math.abs((int) cArr[1]) << 8)) + (Math.abs((int) cArr[2]) << 16)) + (Math.abs((int) cArr[3]) << 24)) / 2) / 256) / 256;
        cArr[2] = (char) (jAbs & 255);
        cArr[3] = (char) ((jAbs / 256) & 255);
    }

    public void LoadManufCode1() {
        char[] cArr = this.Key;
        cArr[0] = 146;
        cArr[1] = 'M';
        cArr[2] = 19;
        cArr[3] = 173;
        cArr[4] = 'h';
        cArr[5] = '?';
        cArr[6] = 'G';
        cArr[7] = 249;
    }
}
