package com.zuo.town.core.building.impl;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.impl.Character;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 建筑实现类
 */
@Data
public  class Building implements IBuilding {
    private Integer id;

    private Integer x;
    private Integer y;
    private Integer masterId;
    private Integer buildingType; // 建筑类型
    private Integer state; // 建筑状态 1 建造中， 2 开放中 3 使用中
    private GameTime startBuildTime;
    private GameTime endBuildTime;
    
    public Building(String buildingType, IGameCell gameCell, ICharacter master) {
        this.buildingType = buildingType;
        this.gameCell = gameCell;
        this.master = master;
        this.isBuilt = false;
        this.remainingBuildTime = 0;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public IGameCell getGameCell() {
        return gameCell;
    }

    @Override
    public ICharacter getMaster() {
        return master;
    }


    @Override
    public void update(GameTime gameTime) {
        // 如果正在建造中，减少剩余建造时间
        if (!isBuilt && remainingBuildTime > 0) {
            remainingBuildTime--;
            if (remainingBuildTime <= 0) {
                isBuilt = true;
                onBuildingComplete();
            }
        }
        
        // 如果建筑已完成，执行建筑特定的更新逻辑
        if (isBuilt) {
            performBuildingFunction(gameTime);
        }
    }

    @Override
    public void addToGameListener() {
        // 默认实现
    }

    
    /**
     * 开始建造
     */
    public boolean startConstruction() {
        if (master == null) {
            return false;
        }
        
        // 检查主人是否有足够的资源
        for (Map.Entry<IResource.IResourceEnum, Integer> entry : createCost.entrySet()) {
            if (master instanceof Character) {
                Character character = (Character) master;
                if (character.getResourceRemind(entry.getKey()) < entry.getValue()) {
                    return false; // 资源不足
                }
            }
        }
        
        // 消耗资源
        for (Map.Entry<IResource.IResourceEnum, Integer> entry : createCost.entrySet()) {
            if (master instanceof Character) {
                Character character = (Character) master;
                character.consumeResource(entry.getKey(), entry.getValue());
            }
        }
        
        remainingBuildTime = buildTime;
        return true;
    }
    
    /**
     * 建造完成时的回调
     */
    private void onBuildingComplete() {
        // 建筑完成时的逻辑
        System.out.println(buildingType + " 建造完成！位置：(" + gameCell.getX() + "," + gameCell.getY() + ")");
    }
    
    /**
     * 执行建筑功能
     */
    private void performBuildingFunction(GameTime gameTime) {
        switch (buildingType.toLowerCase()) {
            case "farm":
                // 农场每小时产生食物（这里用水代替）
                if (gameTime.getMinute() == 0) { // 每小时
                    if (master instanceof Character) {
                        Character character = (Character) master;
                        character.addResource(IResource.IResourceEnum.WATER, 1);
                    }
                }
                break;
            case "mine":
                // 矿场每小时产生石头
                if (gameTime.getMinute() == 0) { // 每小时
                    if (master instanceof Character) {
                        Character character = (Character) master;
                        character.addResource(IResource.IResourceEnum.STONE, 1);
                    }
                }
                break;
            case "house":
                // 房屋每小时恢复健康值
                if (gameTime.getMinute() == 0) { // 每小时
                    if (master instanceof Character) {
                        Character character = (Character) master;
                        // 如果角色在房屋位置，恢复健康值
                        if (character.getCell() != null && 
                            character.getCell().getX() == gameCell.getX() && 
                            character.getCell().getY() == gameCell.getY()) {
                            character.increaseHealth(new java.math.BigDecimal("5.0"));
                        }
                    }
                }
                break;
            default:
                // 默认建筑无特殊功能
                break;
        }
    }

}