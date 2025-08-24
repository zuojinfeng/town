package com.zuo.town.core.map.impl;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.IGameMap;
import com.zuo.town.core.map.TerrainEnum;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 游戏地图实现类
 */
@Data
public class GameMap implements IGameMap, GameObject {
    private volatile static IGameMap iGameMap;
    private int width;
    private int height;
    private Map<String, IGameCell> cells; // 使用"x,y"作为key
    
    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.cells = new HashMap<>();
        generateRandomMap();
    }

    @Override
    public IGameCell getGameCell(int x, int y) {
        String key = x + "," + y;
        return cells.get(key);
    }
    /**
     * 生成随机地图
     */
    private void generateRandomMap() {
        Random random = new Random();
        TerrainEnum[] terrains = TerrainEnum.values();
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // 随机选择地形
                TerrainEnum terrain = terrains[random.nextInt(terrains.length)];
                
                // 创建地块
                GameCell cell = new GameCell(x, y, terrain);
                String key = x + "," + y;
                cells.put(key, cell);
            }
        }
    }
    
    /**
     * 获取地图宽度
     */
    public int getWidth() {
        return width;
    }
    
    /**
     * 获取地图高度
     */
    public int getHeight() {
        return height;
    }
    
    /**
     * 获取所有地块
     */
    public Map<String, IGameCell> getAllCells() {
        return cells;
    }
    
    /**
     * 检查坐标是否有效
     */
    public boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
    
    @Override
    public void update(GameTime gameTime) {
        // 更新地图中的所有地块
        for (IGameCell cell : cells.values()) {
            if (cell instanceof GameObject) {
                ((GameObject) cell).update(gameTime);
            }
        }
    }
    
    @Override
    public void addToGameListener() {
        // 默认实现，可以在需要时扩展
    }
}