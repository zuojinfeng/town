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
     * 生成具有河流和山脉的地图
     */
    private void generateRandomMap() {
        Random random = new Random();
        
        // 第一步：初始化为草地
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                GameCell cell = new GameCell(x, y, TerrainEnum.GRASSLAND);
                String key = x + "," + y;
                cells.put(key, cell);
            }
        }
        
        // 第二步：生成斜向河流
        generateDiagonalRiver();
        
        // 第三步：生成山脉
        generateMountainRanges(random);
        
        // 第四步：生成森林
        generateForests(random);
        
        // 第五步：添加一些随机变化
        addRandomVariations(random);
    }
    
    /**
     * 生成斜向河流
     */
    private void generateDiagonalRiver() {
        // 河流从左上角到右下角的斜向流动
        int startX = width / 4;
        int startY = 0;
        int endX = width - width / 4;
        int endY = height - 1;
        
        // 计算河流路径
        int currentX = startX;
        int currentY = startY;
        
        Random riverRandom = new Random(42); // 固定种子保证河流一致
        
        while (currentY < endY && currentX < endX) {
            // 河流宽度 1-3 格
            int riverWidth = 2 + riverRandom.nextInt(2);
            
            for (int w = 0; w < riverWidth; w++) {
                int riverX = currentX + w - riverWidth / 2;
                if (riverX >= 0 && riverX < width && currentY >= 0 && currentY < height) {
                    GameCell cell = new GameCell(riverX, currentY, TerrainEnum.WETLAND);
                    String key = riverX + "," + currentY;
                    cells.put(key, cell);
                }
            }
            
            // 向右下方移动，有一定随机性
            currentY++;
            if (riverRandom.nextDouble() > 0.3) { // 70%概率向右移动
                currentX++;
            }
            
            // 偶尔调整方向
            if (riverRandom.nextDouble() > 0.8) {
                currentX += riverRandom.nextInt(3) - 1; // -1, 0, 1
            }
            
            // 确保不超出边界
            currentX = Math.max(1, Math.min(width - 2, currentX));
        }
    }
    
    /**
     * 生成山脉
     */
    private void generateMountainRanges(Random random) {
        // 生成2-3个山脉区域
        int mountainRanges = 2 + random.nextInt(2);
        
        for (int range = 0; range < mountainRanges; range++) {
            // 随机选择山脉中心点
            int centerX = random.nextInt(width);
            int centerY = random.nextInt(height);
            
            // 山脉大小
            int mountainSize = 8 + random.nextInt(12); // 8-20格的山脉
            
            // 从中心点向外扩散生成山地
            for (int i = 0; i < mountainSize; i++) {
                int mountainX = centerX + random.nextInt(16) - 8; // 中心点周围16格范围
                int mountainY = centerY + random.nextInt(16) - 8;
                
                if (mountainX >= 0 && mountainX < width && mountainY >= 0 && mountainY < height) {
                    // 不覆盖河流
                    IGameCell existingCell = getGameCell(mountainX, mountainY);
                    if (existingCell != null && existingCell.getTerrain() != TerrainEnum.WETLAND) {
                        GameCell cell = new GameCell(mountainX, mountainY, TerrainEnum.HIGHLAND);
                        String key = mountainX + "," + mountainY;
                        cells.put(key, cell);
                    }
                }
            }
        }
    }
    
    /**
     * 生成森林
     */
    private void generateForests(Random random) {
        // 生成3-5个森林区域
        int forestAreas = 3 + random.nextInt(3);
        
        for (int area = 0; area < forestAreas; area++) {
            int centerX = random.nextInt(width);
            int centerY = random.nextInt(height);
            
            int forestSize = 12 + random.nextInt(18); // 12-30格的森林
            
            for (int i = 0; i < forestSize; i++) {
                int forestX = centerX + random.nextInt(12) - 6;
                int forestY = centerY + random.nextInt(12) - 6;
                
                if (forestX >= 0 && forestX < width && forestY >= 0 && forestY < height) {
                    // 不覆盖河流和山地
                    IGameCell existingCell = getGameCell(forestX, forestY);
                    if (existingCell != null && existingCell.getTerrain() == TerrainEnum.GRASSLAND) {
                        GameCell cell = new GameCell(forestX, forestY, TerrainEnum.FOREST);
                        String key = forestX + "," + forestY;
                        cells.put(key, cell);
                    }
                }
            }
        }
    }
    
    /**
     * 添加随机变化
     */
    private void addRandomVariations(Random random) {
        // 在地图中随机添加一些单独的地形块，增加自然性
        int variations = width * height / 20; // 约5%的地块进行随机变化
        
        for (int i = 0; i < variations; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            
            IGameCell existingCell = getGameCell(x, y);
            if (existingCell != null && existingCell.getTerrain() == TerrainEnum.GRASSLAND) {
                // 30%概率变为森林，20%概率变为山地
                TerrainEnum newTerrain;
                double rand = random.nextDouble();
                if (rand < 0.3) {
                    newTerrain = TerrainEnum.FOREST;
                } else if (rand < 0.5) {
                    newTerrain = TerrainEnum.HIGHLAND;
                } else {
                    continue; // 保持草地
                }
                
                GameCell cell = new GameCell(x, y, newTerrain);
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
    
    /**
     * 更新指定位置的地块
     * @param x X坐标
     * @param y Y坐标
     * @param newCell 新的地块
     * @return 是否更新成功
     */
    public boolean updateCell(int x, int y, IGameCell newCell) {
        if (!isValidCoordinate(x, y)) {
            return false;
        }
        
        String key = x + "," + y;
        cells.put(key, newCell);
        return true;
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