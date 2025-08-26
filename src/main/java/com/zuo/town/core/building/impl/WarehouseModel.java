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
 * 仓库建筑模型
 * 可以在草地或森林地形上建造，用于存储资源
 */
@Component
public class WarehouseModel implements IBuildingModel {
    
    @Override
    public Map<IResource.IResourceEnum, Integer> getCreateCoast() {
        Map<IResource.IResourceEnum, Integer> cost = new HashMap<>();
        cost.put(IResource.IResourceEnum.WOOD, 20);  // 需要20个木头
        cost.put(IResource.IResourceEnum.STONE, 10); // 需要10个石头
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
        
        // 仓库可以在草地或森林地形上建造，但不能在水地或山地上
        return cell.getTerrain() == TerrainEnum.GRASSLAND || 
               cell.getTerrain() == TerrainEnum.FOREST;
    }
    
    @Override
    public IBuilding createInstance(ICharacter character) {
        return new Building("warehouse", character.getCell(), character) {
            @Override
            public Integer getId() {
                return character.getId() * 1000 + (int)(Math.random() * 1000); // 简单的ID生成
            }
        };
    }
    
    @Override
    public TerrainEnum getTerrain() {
        // 仓库主要适合草地地形，但也可以在森林建造
        return TerrainEnum.GRASSLAND;
    }
}