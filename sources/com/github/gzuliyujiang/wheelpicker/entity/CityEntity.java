package com.github.gzuliyujiang.wheelpicker.entity;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class CityEntity extends AddressEntity {
    private List<CountyEntity> countyList;

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ boolean equals(Object o) {
        return super.equals(o);
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ String getCode() {
        return super.getCode();
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ String getName() {
        return super.getName();
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ int hashCode() {
        return super.hashCode();
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity, com.github.gzuliyujiang.wheelview.contract.TextProvider
    public /* bridge */ /* synthetic */ String provideText() {
        return super.provideText();
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ void setCode(String code) {
        super.setCode(code);
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ void setName(String name) {
        super.setName(name);
    }

    @Override // com.github.gzuliyujiang.wheelpicker.entity.AddressEntity
    public /* bridge */ /* synthetic */ String toString() {
        return super.toString();
    }

    public List<CountyEntity> getCountyList() {
        if (this.countyList == null) {
            this.countyList = new ArrayList();
        }
        return this.countyList;
    }

    public void setCountyList(List<CountyEntity> countyList) {
        this.countyList = countyList;
    }
}
