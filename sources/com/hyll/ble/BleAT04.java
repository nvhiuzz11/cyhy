package com.hyll.ble;

/* loaded from: classes2.dex */
public class BleAT04 extends BleAT {
    public BleAT04() {
        this._baud = "32";
    }

    @Override // com.hyll.ble.BleAT
    public void setHBox(String str) {
        this._hbox = new BleHboxAW();
        this._hcode = str;
        this._baud = this._hbox.getBaud();
    }
}
