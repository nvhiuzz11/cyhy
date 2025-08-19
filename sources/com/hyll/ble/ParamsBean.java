package com.hyll.ble;

import com.hyll.Utils.FileUtils;
import java.io.Serializable;

/* loaded from: classes2.dex */
public class ParamsBean implements Serializable {
    public static final byte REMOTE_TYPE_ZA = 1;
    public int CmdDelayTime;
    public String autoRaiseWindowTime;
    public String compileTime;
    public int compileTimeLength;
    public String deviceId;
    public int deviceMode;
    public String hardwareVersion;
    public int hardwareVersionLength;
    public int hoursOfAwayMode;
    public boolean isAutoRaiseWindow;
    public boolean isCMDSuccess;
    public boolean isCharging;
    public boolean isDoubleLock;
    public boolean isDoubleTrunk;
    public boolean isDoubleUnlock;
    public boolean isPowerSupplyDelay;
    public boolean isRead;
    public boolean isRssiPkeOpen;
    public boolean isShortCMD;
    public boolean keySupplyStatus;
    public String lic;
    public int lockTime;
    public int minuteOfAwayMode;
    public int pkeSwitch;
    public int power;
    public String powerSupplyDelayTime;
    public int productType;
    public int productVersion;
    public int remoteType;
    public String softwareVersion;
    public int temperature;
    public byte windowUpMode = 0;
    public int isDoorClosed = -1;

    public int getHardwareVersionStartIndex() {
        return 26;
    }

    public boolean isShortCMD() {
        return this.isShortCMD;
    }

    public void setShortCMD(boolean z) {
        this.isShortCMD = z;
    }

    public int getProductVersion() {
        return this.productVersion;
    }

    public void setProductVersion(int i) {
        this.productVersion = i;
    }

    public boolean getPkeSwitch() {
        return this.pkeSwitch == 1;
    }

    public void setPkeSwitch(int i) {
        this.pkeSwitch = i;
    }

    public boolean isCharging() {
        return this.isCharging;
    }

    public void setCharging(boolean z) {
        this.isCharging = z;
    }

    public int getTemperature() {
        return this.temperature;
    }

    public void setTemperature(int i) {
        this.temperature = i;
    }

    public int getPower() {
        return this.power;
    }

    public void setPower(int i) {
        this.power = i;
    }

    public int getRemoteType() {
        return this.remoteType;
    }

    public void setRemoteType(int i) {
        this.remoteType = i;
    }

    public String getLic() {
        return this.lic;
    }

    public void setLic(String str) {
        this.lic = str;
    }

    public boolean isGetDoorStatus() {
        return this.isDoorClosed != -1;
    }

    public boolean isDoorClosed() {
        return this.isDoorClosed == 1;
    }

    public void setDoorClosed(int i) {
        this.isDoorClosed = i;
    }

    public static ParamsBean parse(byte[] bArr) {
        ParamsBean paramsBean = new ParamsBean();
        if (bArr.length >= 2) {
            paramsBean.setCMDSuccess(bArr[1] == 0);
            paramsBean.setRead(bArr[2] == 0);
            if (bArr.length >= 21) {
                paramsBean.setPowerSupplyDelay(bArr[3] == 1);
                paramsBean.setPowerSupplyDelayTime(String.valueOf(bArr[4] & 255));
                paramsBean.setKeySupplyStatus(bArr[5] == 1);
                paramsBean.setCmdDelayTime(bArr[6] & 12750);
                paramsBean.setAutoRaiseWindowTime(String.format("%02x", Byte.valueOf(bArr[7])));
                paramsBean.setAutoRaiseWindow(bArr[8] == 1);
                paramsBean.setDoubleUnlock(bArr[9] == 1);
                paramsBean.setIsDoubleTrunk(bArr[10] == 1);
                paramsBean.setLockTime(bArr[11] & 255);
                paramsBean.setRssiPkeOpen(bArr[12] == 1);
                if (bArr[13] == 0) {
                    paramsBean.setDeviceMode(0);
                } else if (bArr[14] == 1) {
                    paramsBean.setDeviceMode(1);
                    paramsBean.setHoursOfAwayMode(bArr[15] & 255);
                    paramsBean.setMinuteOfAwayMode(bArr[16] & 255);
                } else {
                    paramsBean.setDeviceMode(2);
                }
                String str = String.format("%02X", Byte.valueOf(bArr[17])) + FileUtils.FILE_EXTENSION_SEPARATOR + String.format("%02X", Byte.valueOf(bArr[18])) + FileUtils.FILE_EXTENSION_SEPARATOR + String.format("%02X", Byte.valueOf(bArr[19])) + FileUtils.FILE_EXTENSION_SEPARATOR + String.format("%02X", Byte.valueOf(bArr[20]));
                paramsBean.setProductType(bArr[18] & 255);
                paramsBean.setProductVersion(parseVersion(bArr));
                paramsBean.setSoftwareVersion(str);
            }
            if (bArr.length >= 25) {
                byte[] bArr2 = new byte[2];
                System.arraycopy(bArr, 21, bArr2, 0, 2);
                if ((bArr2[0] & 255) == 0) {
                    paramsBean.setTemperature(bArr2[1] & 255);
                } else {
                    paramsBean.setTemperature(-(bArr2[1] & 255));
                }
                byte[] bArr3 = new byte[2];
                System.arraycopy(bArr, 23, bArr3, 0, 2);
                paramsBean.setCharging((bArr3[0] & 255) == 1);
                paramsBean.setPower(bArr3[1] & 255);
                paramsBean.setShortCMD(true);
                if (bArr.length > 25) {
                    paramsBean.setHardwareVersionLength(bArr[25] & 255);
                    if (bArr.length > paramsBean.getHardwareVersionLength() + 25) {
                        System.arraycopy(bArr, paramsBean.getHardwareVersionStartIndex(), new byte[paramsBean.getHardwareVersionLength()], 0, paramsBean.getHardwareVersionLength());
                        if (paramsBean.getHardwareVersionLength() > 0 && bArr.length > paramsBean.getHardwareVersionStartIndex() + paramsBean.getHardwareVersionLength()) {
                            paramsBean.compileTimeLength = bArr[paramsBean.getHardwareVersionStartIndex() + paramsBean.getHardwareVersionLength()];
                            int length = bArr.length;
                            int compileTimeStartIndex = paramsBean.getCompileTimeStartIndex();
                            int i = paramsBean.compileTimeLength;
                            if (length >= compileTimeStartIndex + i) {
                                System.arraycopy(bArr, paramsBean.getCompileTimeStartIndex(), new byte[i], 0, paramsBean.compileTimeLength);
                                if (bArr.length >= paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 6) {
                                    int compileTimeStartIndex2 = paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength;
                                    paramsBean.setDeviceId(String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex2 + 2])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex2 + 3])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex2 + 4])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex2 + 5])));
                                }
                                if (bArr.length >= paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 12) {
                                    int compileTimeStartIndex3 = paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength;
                                    paramsBean.setLic(String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex3 + 6])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex3 + 7])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex3 + 8])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex3 + 9])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex3 + 10])) + String.format("%02X", Byte.valueOf(bArr[compileTimeStartIndex3 + 11])));
                                }
                                if (bArr.length >= paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 13) {
                                    paramsBean.setRemoteType(bArr[paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 12] & 255);
                                }
                                if (bArr.length >= paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 14) {
                                    paramsBean.setPkeSwitch(bArr[paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 13] & 255);
                                    paramsBean.setShortCMD(false);
                                }
                                if (bArr.length >= paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 15) {
                                    paramsBean.setDoorClosed(bArr[paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 14] & 255);
                                }
                                if (bArr.length >= paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 16) {
                                    paramsBean.setWindowUpMode(bArr[paramsBean.getCompileTimeStartIndex() + paramsBean.compileTimeLength + 15]);
                                } else {
                                    paramsBean.setWindowUpMode((byte) -1);
                                }
                            }
                        }
                    }
                }
            }
        }
        return paramsBean;
    }

    public void setKeySupplyStatus(boolean z) {
        this.keySupplyStatus = z;
    }

    public void setCmdDelayTime(int i) {
        this.CmdDelayTime = i;
    }

    public void setCMDSuccess(boolean z) {
        this.isCMDSuccess = z;
    }

    public void setRead(boolean z) {
        this.isRead = z;
    }

    public void setPowerSupplyDelay(boolean z) {
        this.isPowerSupplyDelay = z;
    }

    public void setPowerSupplyDelayTime(String str) {
        this.powerSupplyDelayTime = str;
    }

    public void setAutoRaiseWindow(boolean z) {
        this.isAutoRaiseWindow = z;
    }

    public void setAutoRaiseWindowTime(String str) {
        this.autoRaiseWindowTime = str;
    }

    public byte getWindowUpMode() {
        return this.windowUpMode;
    }

    public void setWindowUpMode(byte b) {
        this.windowUpMode = b;
    }

    public void setDoubleUnlock(boolean z) {
        this.isDoubleUnlock = z;
    }

    public void setIsDoubleTrunk(boolean z) {
        this.isDoubleTrunk = z;
    }

    public void setLockTime(int i) {
        this.lockTime = i;
        setDoubleLock(i == 2);
    }

    public void setDoubleLock(boolean z) {
        this.isDoubleLock = z;
    }

    public void setRssiPkeOpen(boolean z) {
        this.isRssiPkeOpen = z;
    }

    public void setDeviceMode(int i) {
        this.deviceMode = i;
    }

    public void setHoursOfAwayMode(int i) {
        this.hoursOfAwayMode = i;
    }

    public void setMinuteOfAwayMode(int i) {
        this.minuteOfAwayMode = i;
    }

    public void setSoftwareVersion(String str) {
        this.softwareVersion = str;
    }

    public void setHardwareVersionLength(int i) {
        this.hardwareVersionLength = i;
    }

    public void setHardwareVersion(String str) {
        this.hardwareVersion = str;
    }

    public void setCompileTimeLength(int i) {
        this.compileTimeLength = i;
    }

    public void setCompileTime(String str) {
        this.compileTime = str;
    }

    public void setDeviceId(String str) {
        this.deviceId = str;
    }

    public boolean isPowerSupplyDelay() {
        return this.isPowerSupplyDelay;
    }

    public String getPowerSupplyDelayTime() {
        return this.powerSupplyDelayTime;
    }

    public boolean isAutoRaiseWindow() {
        return this.isAutoRaiseWindow;
    }

    public String getAutoRaiseWindowTime() {
        return this.autoRaiseWindowTime;
    }

    public boolean isDoubleUnlock() {
        return this.isDoubleUnlock;
    }

    public boolean getIsDoubleTrunk() {
        return this.isDoubleTrunk;
    }

    public int getLockTime() {
        return this.lockTime;
    }

    public boolean isDoubleLock() {
        return this.isDoubleLock;
    }

    public boolean isRssiPkeOpen() {
        return this.isRssiPkeOpen;
    }

    public int getDeviceMode() {
        return this.deviceMode;
    }

    public int getHoursOfAwayMode() {
        return this.hoursOfAwayMode;
    }

    public int getMinuteOfAwayMode() {
        return this.minuteOfAwayMode;
    }

    public String getSoftwareVersion() {
        return this.softwareVersion;
    }

    public int getHardwareVersionLength() {
        return this.hardwareVersionLength;
    }

    public int getCompileTimeStartIndex() {
        return this.hardwareVersionLength + 26 + 1;
    }

    public String getHardwareVersion() {
        return this.hardwareVersion;
    }

    public int getCompileTimeLength() {
        return this.compileTimeLength;
    }

    public String getCompileTime() {
        return this.compileTime;
    }

    public String getDeviceId() {
        return this.deviceId;
    }

    public int getProductType() {
        return this.productType;
    }

    public void setProductType(int i) {
        this.productType = i;
    }

    public static int parseVersion(byte[] bArr) throws NumberFormatException {
        if ((String.format("%02X", Byte.valueOf(bArr[17])) + String.format("%02X", Byte.valueOf(bArr[18])) + String.format("%02X", Byte.valueOf(bArr[19])) + String.format("%02X", Byte.valueOf(bArr[20]))).matches("[0-9]+")) {
            int i = Integer.parseInt(String.format("%02X", Byte.valueOf(bArr[17])));
            int i2 = Integer.parseInt(String.format("%02X", Byte.valueOf(bArr[20])));
            if (i >= 1) {
                return ((i - 1) * 100) + i2;
            }
        }
        return -1;
    }
}
