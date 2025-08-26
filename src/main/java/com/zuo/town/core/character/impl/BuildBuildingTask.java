package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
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
        if (character == null) {
            return "无法找到角色 ID: " + characterId;
        }
        
        try {
            // 实现建造建筑的具体逻辑
            // 创建建筑命令
            CreateBuildingCmd cmd = CreateBuildingCmd.builder()
                .setCreateCharacterId(characterId)
                .setBuildingType(buildingType.getCode())
                .setPosition(targetCell.getX(), targetCell.getY())
                .build();
                
            // 执行建筑创建
            CreateBuildingExecutor executor = new CreateBuildingExecutor();
            boolean success = executor.execute(cmd);
            
            if (success) {
                String successMsg = String.format("已在位置 (%d,%d) 成功建造了 %s", 
                    targetCell.getX(), targetCell.getY(), buildingType.getName());
                character.addLog(successMsg);
                return String.format("%s %s", character.getName(), successMsg);
            } else {
                String failMsg = String.format("在位置 (%d,%d) 建造 %s 失败", 
                    targetCell.getX(), targetCell.getY(), buildingType.getName());
                character.addLog(failMsg);
                return String.format("%s %s", character.getName(), failMsg);
            }
        } catch (Exception e) {
            String errorMsg = String.format("建造 %s 发生错误: %s", buildingType.getName(), e.getMessage());
            character.addLog(errorMsg);
            return String.format("%s %s", character.getName(), errorMsg);
        }
    }
}
