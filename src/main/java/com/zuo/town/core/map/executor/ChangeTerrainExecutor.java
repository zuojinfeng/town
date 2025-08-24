package com.zuo.town.core.map.executor;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.TerrainEnum;
import com.zuo.town.core.map.cmd.ChangeTerrainCmd;
import com.zuo.town.core.map.impl.GameCell;
import org.springframework.stereotype.Component;

/**
 * 地形改变执行器
 * 负责执行地形修改命令
 */
@Component
public class ChangeTerrainExecutor {
    
    public boolean execute(ChangeTerrainCmd cmd) {
        try {
            GameManager gameManager = GameManager.getInstance();
            if (gameManager == null || gameManager.getGameMap() == null) {
                throw new IllegalStateException("游戏管理器或地图未初始化");
            }
            
            // 检查坐标是否有效
            if (!gameManager.getGameMap().isValidCoordinate(cmd.getX(), cmd.getY())) {
                throw new IllegalArgumentException("无效的坐标: (" + cmd.getX() + "," + cmd.getY() + ")");
            }
            
            // 获取地形枚举
            TerrainEnum newTerrain = getTerrainEnum(cmd.getTerrainType());
            if (newTerrain == null) {
                throw new IllegalArgumentException("无效的地形类型: " + cmd.getTerrainType());
            }
            
            // 获取当前地块
            IGameCell currentCell = gameManager.getGameMap().getGameCell(cmd.getX(), cmd.getY());
            if (currentCell == null) {
                throw new IllegalStateException("地块不存在: (" + cmd.getX() + "," + cmd.getY() + ")");
            }
            
            // 如果地形没有变化，直接返回成功
            if (currentCell.getTerrain() == newTerrain) {
                System.out.println("位置(" + cmd.getX() + "," + cmd.getY() + ")的地形已经是" + newTerrain.getName());
                return true;
            }
            
            // 创建新的地块
            GameCell newCell = new GameCell(cmd.getX(), cmd.getY(), newTerrain);
            
            // 更新地图中的地块
            updateMapCell(gameManager, cmd.getX(), cmd.getY(), newCell);
            
            System.out.println("成功将位置(" + cmd.getX() + "," + cmd.getY() + ")的地形改为" + newTerrain.getName());
            
            return true;
            
        } catch (Exception e) {
            System.err.println("改变地形失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 根据字符串获取地形枚举
     */
    private TerrainEnum getTerrainEnum(String terrainType) {
        switch (terrainType.toUpperCase()) {
            case "GRASSLAND":
                return TerrainEnum.GRASSLAND;
            case "FOREST":
                return TerrainEnum.FOREST;
            case "WETLAND":
                return TerrainEnum.WETLAND;
            case "HIGHLAND":
                return TerrainEnum.HIGHLAND;
            default:
                return null;
        }
    }
    
    /**
     * 更新地图中的地块
     */
    private void updateMapCell(GameManager gameManager, int x, int y, GameCell newCell) {
        boolean success = gameManager.getGameMap().updateCell(x, y, newCell);
        if (!success) {
            throw new RuntimeException("无法更新地图地块: 坐标无效或其他错误");
        }
    }
}