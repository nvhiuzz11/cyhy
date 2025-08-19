package com.hyll.ble;

import android.util.Log;
import com.hyll.Utils.Hex;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import java.util.ArrayList;
import java.util.Iterator;
import org.altbeacon.beacon.BeaconManager;
import org.altbeacon.beacon.distance.DistanceCalculator;
import org.altbeacon.beacon.distance.ModelSpecificDistanceCalculator;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class UtilsIBeacon {
    public static final char TST_AUTO_LEFT = ' ';
    public static final int TST_STATUS1 = 1;
    public static final int TST_STATUS2 = 2;
    public static final char TST_VCL_ENG = 16;
    private static UtilsIBeacon gsUtilsIBeacon = new UtilsIBeacon();
    public double _discnt;
    public long _lstime;
    public long _unltm;
    private ArrayList<Double> arrssi;
    public ArrayList<Double> _dis = new ArrayList<>();
    public ArrayList<Integer> _cal = new ArrayList<>();
    public ArrayList<Integer> _cal2 = new ArrayList<>();
    public double _imin = 0.0d;
    public double _imax = 0.0d;
    public double _omin = 0.0d;
    public double _omax = 0.0d;
    public long _ltm = 0;
    public int _unlock = 0;
    public int _lock = 0;
    public DistanceCalculator defaultDistanceCalculator = null;
    public int _hrssi = -1;

    public void init() {
        this._unlock = 0;
        this._lock = 0;
        this._lstime = 0L;
    }

    public void updateDisList() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            String[] strArrSplit = !treeNodeCurdev.get("bt_dev").isEmpty() ? treeNodeCurdev.get("bt_dev").split(",") : null;
            if (strArrSplit != null && strArrSplit.length == 4) {
                try {
                    this._imin = Double.parseDouble(strArrSplit[0]);
                    this._imax = Double.parseDouble(strArrSplit[1]);
                    this._omin = Double.parseDouble(strArrSplit[2]);
                    this._omax = Double.parseDouble(strArrSplit[3]);
                } catch (Exception e) {
                    e.printStackTrace();
                    this._imin = 0.01d;
                    this._imax = 1.3d;
                    this._omin = 1.3d;
                    this._omax = 4.5d;
                }
            } else {
                this._imin = 0.01d;
                this._imax = 1.3d;
                this._omin = 1.3d;
                this._omax = 4.5d;
            }
            updateRate();
        }
    }

    public void updateRate() {
        TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
        if (treeNodeGsRuntime.getInt("config.btpkerate") > 0) {
            double d = treeNodeGsRuntime.getFloat("config.btpkerate") / 100.0f;
            this._imin *= d;
            this._imax *= d;
            this._omin *= d;
            this._omax *= d;
        }
    }

    public double getdis(int i) {
        if (this.defaultDistanceCalculator == null) {
            this.defaultDistanceCalculator = new ModelSpecificDistanceCalculator(MyApplication.getInstance(), BeaconManager.getDistanceModelUpdateUrl());
        }
        return this.defaultDistanceCalculator.calculateDistance(-48, i) * 0.22d;
    }

    public double calcDis(int i) {
        Math.abs(i);
        return getdis(i);
    }

    public void setCapture(ArrayList<Double> arrayList) {
        this.arrssi = arrayList;
    }

    public void setHostRssi(int i) {
        this._hrssi = i;
    }

    public int getHostRssi() {
        int i = this._hrssi;
        this._hrssi = -1;
        return i;
    }

    public int getRssi() {
        if (this._cal2.size() <= 0) {
            return 0;
        }
        int iIntValue = 0;
        for (int i = 0; i < this._cal2.size(); i++) {
            iIntValue += this._cal2.get(i).intValue();
        }
        return Math.abs(iIntValue / this._cal2.size());
    }

    public void addRssi(int i) {
        synchronized (gsUtilsIBeacon) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            this._cal2.add(Integer.valueOf(i));
            if (this._cal2.size() > 5) {
                this._cal2.remove(0);
            }
            if (this._lstime == jCurrentTimeMillis) {
                this._cal.add(Integer.valueOf(i));
                return;
            }
            this._lstime = jCurrentTimeMillis;
            Iterator<Integer> it = this._cal.iterator();
            while (it.hasNext()) {
                i += it.next().intValue();
            }
            int size = i / (this._cal.size() + 1);
            this._cal.clear();
            double dCalcDis = calcDis(size);
            this._discnt = dCalcDis;
            ArrayList<Double> arrayList = this.arrssi;
            if (arrayList != null) {
                arrayList.add(Double.valueOf(dCalcDis));
            }
            addVal(this._discnt);
            int distance = getDistance();
            if (UtilsApp.gsBleSend()._bleins.equals("BT101")) {
                if (BLESend._tmunlock != 0 || BLESend._timeunlock <= 0) {
                    if (BLESend._tmlock != 0 || BLESend._timelock <= 0) {
                        if (BLESend._unlocked != BLESend._locked) {
                            if (distance == 3 && jCurrentTimeMillis - BLESend._timeunlock > 7000) {
                                BLESend.bleLockSet();
                            }
                        } else if (distance < 3 && distance > 0 && jCurrentTimeMillis - BLESend._timelock > 7000) {
                            BLESend.bleUnlock();
                        }
                    } else if (distance == 3) {
                        BLESend.bleLockSet();
                    }
                } else if (distance < 3 && distance > 0) {
                    BLESend.bleUnlock();
                }
            } else if (BLESend._tmunlock != 0 || BLESend._timeunlock <= 0) {
                if (BLESend._tmlock == 0 && BLESend._timelock > 0) {
                    if (distance == 3 && isAutoEnable() == 1) {
                        BLESend.bleLockSet();
                    }
                } else if (BLESend._unlocked != BLESend._locked) {
                    if (distance == 3 && jCurrentTimeMillis - BLESend._timeunlock > 7000 && isAutoEnable() == 1) {
                        BLESend.bleLockSet();
                    }
                } else if (distance < 3 && distance > 0 && jCurrentTimeMillis - BLESend._timelock > 7000 && isAutoEnable() == 1) {
                    BLESend.bleUnlock();
                }
            } else if (distance < 3 && distance > 0 && isAutoEnable() == 1) {
                BLESend.bleUnlock();
            }
        }
    }

    public int isAutoEnable() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            String str = treeNodeCurdev.get("lloc.vst");
            if (str.length() == 16) {
                byte[] bArrHex2byte = Hex.hex2byte(str);
                if ((bArrHex2byte[1] & 32) == 0 && (bArrHex2byte[2] & 16) == 16) {
                    return 0;
                }
            }
        }
        return 1;
    }

    public void addVal(double d) {
        if (this._dis.size() > 10) {
            this._dis.remove(r0.size() - 1);
            this._dis.add(0, Double.valueOf(d));
            return;
        }
        this._dis.add(0, Double.valueOf(d));
    }

    public void checkBtPke() {
        if (getDistance() == 3) {
            BLESend.bleLock();
        } else if (getDistance() < 3) {
            BLESend.bleUnlock();
        }
    }

    public int getDistance() {
        double d = this._omin;
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (this._dis.size() < 2) {
            return 0;
        }
        double d2 = this._imax;
        if (d > d2 * 1.1d) {
            d = d2 * 1.1d;
        }
        if (this._dis.get(0).doubleValue() <= d && this._dis.get(1).doubleValue() <= d) {
            return 1;
        }
        if (BLESend._tmunlock == 0 && BLESend._timeunlock > 0) {
            return getDistanceUnlock();
        }
        if (BLESend._tmlock == 0 && BLESend._timelock > 0) {
            return getDistanceLock();
        }
        if (BLESend._unlocked != BLESend._locked) {
            return getDistanceLock();
        }
        return getDistanceUnlock();
    }

    public int getDistanceUnlock() {
        if (this._dis.size() >= 10) {
            int i = this._dis.get(0).doubleValue() <= this._omax * 1.25d ? 1 : 0;
            if (this._dis.get(1).doubleValue() <= this._omax * 1.25d) {
                i++;
            }
            if (this._dis.get(2).doubleValue() <= this._omax * 1.25d) {
                i++;
            }
            if (i >= 2) {
                return 2;
            }
        } else if (this._dis.size() >= 3) {
            int i2 = this._dis.get(0).doubleValue() <= this._omax * 1.2d ? 1 : 0;
            if (this._dis.get(1).doubleValue() <= this._omax * 1.2d) {
                i2++;
            }
            if (this._dis.get(1).doubleValue() <= this._omax * 1.2d) {
                i2++;
            }
            if (i2 >= 2) {
                return 2;
            }
        } else if (this._dis.size() >= 2) {
            int i3 = this._dis.get(0).doubleValue() <= this._omax * 1.1d ? 1 : 0;
            if (this._dis.get(1).doubleValue() <= this._omax * 1.1d) {
                i3++;
            }
            if (i3 >= 2) {
                return 2;
            }
        }
        return 0;
    }

    public int getDistanceLock() {
        double d = this._omin;
        double d2 = this._imax;
        if (d > d2 * 1.1d) {
            d = d2 * 1.1d;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this._dis.size() >= 3) {
            int i = (this._dis.get(0).doubleValue() > this._omax * 0.8d || this._dis.get(0).doubleValue() < d) ? 0 : 1;
            if (this._dis.get(1).doubleValue() <= this._omax * 0.8d && this._dis.get(1).doubleValue() >= d) {
                i++;
            }
            if (this._dis.get(2).doubleValue() <= this._omax * 0.8d && this._dis.get(2).doubleValue() >= d) {
                i++;
            }
            if (i >= 3) {
                return 2;
            }
        }
        if (jCurrentTimeMillis - BLESend._timeunlock < RangedBeacon.DEFAULT_MAX_TRACKING_AGE) {
            if (this._dis.size() > 4) {
                int i2 = this._dis.get(0).doubleValue() > this._omax * 1.45d ? 1 : 0;
                if (this._dis.get(1).doubleValue() > this._omax * 1.45d) {
                    i2++;
                }
                if (this._dis.get(2).doubleValue() > this._omax * 1.45d) {
                    i2++;
                }
                if (this._dis.get(3).doubleValue() > this._omax * 1.45d) {
                    i2++;
                }
                if (this._dis.get(4).doubleValue() > this._omax * 1.45d) {
                    i2++;
                }
                Log.e("lzhbledis4", i2 + "");
                if (i2 >= 4) {
                    return 3;
                }
            }
        } else if (this._dis.size() > 3) {
            int i3 = this._dis.get(0).doubleValue() > this._omax * 1.2d ? 1 : 0;
            if (this._dis.get(1).doubleValue() > this._omax * 1.2d) {
                i3++;
            }
            if (this._dis.get(2).doubleValue() > this._omax * 1.2d) {
                i3++;
            }
            if (this._dis.get(3).doubleValue() > this._omax * 1.2d) {
                i3++;
            }
            Log.e("lzhbledis", i3 + "");
            if (i3 >= 2) {
                return 3;
            }
        }
        return 0;
    }

    public int getDis() {
        if (this._dis.size() > 3) {
            return (int) (((((this._dis.get(0).doubleValue() + this._dis.get(1).doubleValue()) + this._dis.get(2).doubleValue()) + this._dis.get(3).doubleValue()) * 10.0d) / 4.0d);
        }
        if (this._dis.size() > 2) {
            return (int) ((((this._dis.get(0).doubleValue() + this._dis.get(1).doubleValue()) + this._dis.get(2).doubleValue()) * 10.0d) / 3.0d);
        }
        if (this._dis.size() > 1) {
            return (int) (((this._dis.get(0).doubleValue() + this._dis.get(1).doubleValue()) * 10.0d) / 2.0d);
        }
        if (this._dis.size() == 1) {
            return (int) (this._dis.get(0).doubleValue() * 10.0d);
        }
        return 250;
    }
}
