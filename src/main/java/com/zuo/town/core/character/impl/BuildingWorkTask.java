package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask2;
import com.zuo.town.core.time.GameTime;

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
        return ITask2.BUILDING_WORKING;
    }

    @Override
    public String call() {
        ICharacter character = GameManager.getInstance().getCharacterMap().get(characterId);
        // TODO: 实现建筑工作的具体逻辑
        // 这里需要根据建筑类型和工作类型执行相应的操作
        character.addLog(String.format("在建筑 %d 中完成了 %s 工作", buildingId, workType));
        return String.format("%s 在建筑 %d 中完成了 %s 工作", character.getName(), buildingId, workType);
    }
}
