package com.zuo.town.core.building;

import com.zuo.town.core.resource.IResource;

import java.util.Map;

public interface IBuildingModel {
    /**
     * 建造花费
     */
    Map<IResource.IResourceEnum, Integer> getCreateCoast();

    /**
     * 目标位置是否可建
     * @return
     */
    Boolean buildingAble(int x, int y);

}
