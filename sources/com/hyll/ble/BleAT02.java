package com.hyll.ble;

/* loaded from: classes2.dex */
public class BleAT02 extends BleAT {
    public BleAT02() {
        this._baud = "34";
    }

    @Override // com.hyll.ble.BleAT
    public void setHBox(String str) {
        this._hbox = new BleHboxCardot();
        this._hcode = str;
        this._baud = this._hbox.getBaud();
    }
}
