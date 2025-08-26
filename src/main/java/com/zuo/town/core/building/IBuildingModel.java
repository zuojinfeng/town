package com.zuo.town.core.building;

import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.map.TerrainEnum;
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

    /**
     * 创建建筑实例
     * @param character 建筑主人
     * @return 建筑实例
     */
    IBuilding createInstance(ICharacter character);

    /**
     * // TODO 在实现类中实现
     * 建筑需要的地形
     * @return
     */
    TerrainEnum getTerrain();


    String getDesc();

}
