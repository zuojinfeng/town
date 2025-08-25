package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.map.impl.GameCell;
import com.zuo.town.core.time.GameTime;

public class BuildBuildingTask extends AbstractTask {

    private Integer characterId;
    private BuildingEnum buildingType;
    private GameCell targetCell;



    public BuildBuildingTask(int allTime, GameTime startTime, Integer characterId, BuildingEnum buildingType, GameCell targetCell) {
        super(allTime, startTime);
        this.characterId = characterId;
        this.buildingType = buildingType;
        this.targetCell = targetCell;
    }

    @Override
    public Integer getTaskingType() {
        return ITask.BUILD_BUILDING;
    }

    @Override
    public String call() {
        ICharacter character = GameManager.getInstance().getCharacterMap().get(characterId);
        // TODO: 实现建造建筑的具体逻辑
        // 这里需要调用建筑创建命令和执行器
        character.addLog(String.format("已在位置 (%d,%d) 建造了 %s", targetCell.getX(), targetCell.getY(), buildingType.name()));
        return String.format("%s 已在位置 (%d,%d) 建造了 %s", character.getName(), targetCell.getX(), targetCell.getY(), buildingType.name());
    }
}
