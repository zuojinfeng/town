package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.building.impl.Building;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.resource.IResource;
import com.zuo.town.core.time.GameTime;

import java.math.BigDecimal;

public class BuildingWorkTask extends AbstractTask {

    private Integer characterId;
    private Integer buildingId;
    private String workType; // 工作类型，如“生产”、“采集”等

    public BuildingWorkTask(int allTime, GameTime startTime, Integer characterId, Integer buildingId, String workType) {
        super(allTime, startTime);
        this.characterId = characterId;
        this.buildingId = buildingId;
        this.workType = workType;
    }

    @Override
    public Integer getTaskingType() {
        return ITask.BUILDING_WORKING;
    }

    @Override
    public String call() {
        GameManager instance = GameManager.getInstance();
        ICharacter character = instance.getCharacterMap().get(characterId);
        // 实现建筑工作的具体逻辑，根据建筑类型和工作类型执行相应的操作

        IBuilding iBuilding = instance.getBuildingMap().get(buildingId);

        BuildingEnum buildingType = iBuilding.getBuildingType();

        if (buildingType.equals(BuildingEnum.FARM)) {
            character.addResource(IResource.IResourceEnum.FOOD, 1);
            character.addLog(String.format("在建筑 %d 中完成了 %s 工作, 获取食物1个", buildingId, workType));

        } else if (buildingType.equals(BuildingEnum.HOUSE)) {
            character.addHealth(5);
            character.addLog(String.format("在建筑 %d 中完成了 %s 睡觉, 健康度增加了5点", buildingId, workType));
        } else if (buildingType.equals(BuildingEnum.MINE)) {
            character.addResource(IResource.IResourceEnum.STONE, 3);
            character.addLog(String.format("在建筑 %d 中完成了 %s 工作, 获取石头3个", buildingId, workType));
        }

        character.addLog(String.format("在建筑 %d 中完成了 %s 工作", buildingId, workType));
        return String.format("%s 在建筑 %d 中完成了 %s 工作", character.getName(), buildingId, workType);
    }

    public IBuilding getBuilding() {
        return GameManager.getInstance().getBuildingMap().get(buildingId);
    }
}
