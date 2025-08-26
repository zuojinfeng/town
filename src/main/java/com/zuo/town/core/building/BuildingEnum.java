package com.zuo.town.core.building;

import com.zuo.town.core.building.impl.FarmModel;
import com.zuo.town.core.building.impl.HouseModel;
import com.zuo.town.core.building.impl.MineModel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BuildingEnum {
    
    HOUSE(1, "房屋", "house", "人物可休息，持续恢复生命值"),
    FARM(2, "农场", "farm", "人物可工作，持续获取食物"),
    MINE(3, "矿场", "mine", "人物工作，持续快速获取石头");

    private final Integer code;
    private final String name;
    private final String type;
    private final String desc;

    public static IBuildingModel getModelByBuildingEnum(BuildingEnum buildingEnum) {
        switch (buildingEnum) {
            case HOUSE:
                return new HouseModel();
            case FARM:
                return new FarmModel();
            case MINE:
                return new MineModel();

            default:
                throw new IllegalArgumentException("不支持的建筑类型: " + buildingEnum);
        }
    }

    public static IBuildingModel getModelByBuildingEnum(int code) {
        BuildingEnum buildingEnum = getBuildingByCode(code);
        switch (buildingEnum) {
            case HOUSE:
                return new HouseModel();
            case FARM:
                return new FarmModel();
            case MINE:
                return new MineModel();

            default:
                throw new IllegalArgumentException("不支持的建筑类型: " + buildingEnum);
        }
    }


    
    /**
     * 根据代码获取建筑类型
     */
    public static BuildingEnum getBuildingByCode(int code) {
        for (BuildingEnum building : values()) {
            if (building.getCode().equals(code)) {
                return building;
            }
        }
        throw new IllegalArgumentException("不支持的建筑代码: " + code);
    }
}
