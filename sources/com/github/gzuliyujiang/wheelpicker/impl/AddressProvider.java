package com.github.gzuliyujiang.wheelpicker.impl;

import com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider;
import com.github.gzuliyujiang.wheelpicker.entity.CityEntity;
import com.github.gzuliyujiang.wheelpicker.entity.CountyEntity;
import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class AddressProvider implements LinkageProvider {
    private final List<ProvinceEntity> data;
    private final int mode;

    public AddressProvider(List<ProvinceEntity> data, int mode) {
        this.data = data;
        this.mode = mode;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public boolean firstLevelVisible() {
        int i = this.mode;
        return i == 0 || i == 1;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public boolean thirdLevelVisible() {
        int i = this.mode;
        return i == 0 || i == 2;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public List<ProvinceEntity> provideFirstData() {
        return this.data;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public List<CityEntity> linkageSecondData(int firstIndex) {
        if (this.data.size() == 0) {
            return new ArrayList();
        }
        if (firstIndex == -1) {
            firstIndex = 0;
        }
        return this.data.get(firstIndex).getCityList();
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public List<CountyEntity> linkageThirdData(int firstIndex, int secondIndex) {
        List<CityEntity> listLinkageSecondData = linkageSecondData(firstIndex);
        if (listLinkageSecondData.size() == 0) {
            return new ArrayList();
        }
        if (secondIndex == -1) {
            secondIndex = 0;
        }
        return listLinkageSecondData.get(secondIndex).getCountyList();
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public int findFirstIndex(Object firstValue) {
        if (firstValue == null) {
            return -1;
        }
        if (firstValue instanceof ProvinceEntity) {
            return this.data.indexOf(firstValue);
        }
        int size = this.data.size();
        for (int i = 0; i < size; i++) {
            ProvinceEntity provinceEntity = this.data.get(i);
            if (provinceEntity.getCode().equals(firstValue.toString()) || provinceEntity.getName().contains(firstValue.toString())) {
                return i;
            }
        }
        return -1;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public int findSecondIndex(int firstIndex, Object secondValue) {
        if (secondValue == null) {
            return -1;
        }
        List<CityEntity> listLinkageSecondData = linkageSecondData(firstIndex);
        if (secondValue instanceof CityEntity) {
            return listLinkageSecondData.indexOf(secondValue);
        }
        int size = listLinkageSecondData.size();
        for (int i = 0; i < size; i++) {
            CityEntity cityEntity = listLinkageSecondData.get(i);
            if (cityEntity.getCode().equals(secondValue.toString()) || cityEntity.getName().contains(secondValue.toString())) {
                return i;
            }
        }
        return -1;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.LinkageProvider
    public int findThirdIndex(int firstIndex, int secondIndex, Object thirdValue) {
        if (thirdValue == null) {
            return -1;
        }
        List<CountyEntity> listLinkageThirdData = linkageThirdData(firstIndex, secondIndex);
        if (thirdValue instanceof CountyEntity) {
            return listLinkageThirdData.indexOf(thirdValue);
        }
        int size = listLinkageThirdData.size();
        for (int i = 0; i < size; i++) {
            CountyEntity countyEntity = listLinkageThirdData.get(i);
            if (countyEntity.getCode().equals(thirdValue.toString()) || countyEntity.getName().contains(thirdValue.toString())) {
                return i;
            }
        }
        return -1;
    }
}
