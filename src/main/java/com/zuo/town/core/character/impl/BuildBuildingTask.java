package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.building.cmd.CreateBuildingCmd;
import com.zuo.town.core.building.executor.CreateBuildingExecutor;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.map.impl.GameCell;
import com.zuo.town.core.time.GameTime;

public class BuildBuildingTask extends AbstractTask {

    private Integer characterId;
    private BuildingEnum buildingType;
    private GameCell targetCell;
    private int buildId;


    public BuildBuildingTask(int allTime, GameTime startTime, Integer buildId, Integer characterId, BuildingEnum buildingType, GameCell targetCell) {
        super(allTime, startTime);
        this.characterId = characterId;
        this.buildingType = buildingType;
        this.targetCell = targetCell;
        this.buildId = buildId;
    }

    @Override
    public Integer getTaskingType() {
        return ITask.BUILD_BUILDING;
    }

    @Override
    public String call() {
        ICharacter character = GameManager.getInstance().getCharacterMap().get(characterId);
        if (character == null) {
            return "无法找到角色 ID: " + characterId;
        }
        
        try {
            // 实现建造建筑的具体逻辑
            ICharacter iCharacter = GameManager.getInstance().getCharacterMap().get(characterId);
            IBuilding iBuilding = GameManager.getInstance().getBuildingMap().get(buildId);
            iBuilding.buildDone();
            String log = iBuilding.getBuildingType().getName() + "建筑("+iBuilding.getGameCell().getX()+","+iBuilding.getGameCell().getY()+")完工";
            iCharacter.addLog(log);


        } catch (Exception e) {
            String errorMsg = String.format("建造 %s 发生错误: %s", buildingType.getName(), e.getMessage());
            character.addLog(errorMsg);
            return String.format("%s %s", character.getName(), errorMsg);
        }
        return "";
    }
}
