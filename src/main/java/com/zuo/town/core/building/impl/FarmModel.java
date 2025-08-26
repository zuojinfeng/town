package com.zuo.town.core.building.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.TerrainEnum;
import com.zuo.town.core.resource.IResource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 农场建筑模型
 * 适合在草地地形上建造，主要生产水资源（代表食物）
 */
@Component
public class FarmModel implements IBuildingModel {
    
    @Override
    public Map<IResource.IResourceEnum, Integer> getCreateCoast() {
        Map<IResource.IResourceEnum, Integer> cost = new HashMap<>();
        cost.put(IResource.IResourceEnum.WOOD, 5);  // 需要5个木头
        cost.put(IResource.IResourceEnum.WATER, 10); // 需要10个水资源
        return cost;
    }
    
    @Override
    public Boolean buildingAble(int x, int y) {
        GameManager gameManager = GameManager.getInstance();
        if (gameManager == null || gameManager.getGameMap() == null) {
            return false;
        }
        
        // 检查坐标是否有效
        if (!gameManager.getGameMap().isValidCoordinate(x, y)) {
            return false;
        }
        
        IGameCell cell = gameManager.getGameMap().getGameCell(x, y);
        if (cell == null) {
            return false;
        }
        
        // 农场只能在草地地形上建造
        return cell.getTerrain() == TerrainEnum.GRASSLAND;
    }
    
    @Override
    public IBuilding createInstance(ICharacter character) {
        return new Building("farm", character.getCell(), character) {
            @Override
            public Integer getId() {
                return character.getId() * 1000 + (int)(Math.random() * 1000); // 简单的ID生成
            }
        };
    }
    
    @Override
    public TerrainEnum getTerrain() {
        // 农场只能在草地地形上建造
        return TerrainEnum.GRASSLAND;
    }
}
