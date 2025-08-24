package com.zuo.town.example;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * GameManager 和 GameMap 使用示例
 */
public class GameMapExample {
    
    /**
     * 演示如何使用GameManager创建和管理GameMap
     */
    public static void demonstrateGameMapUsage(ConfigurableApplicationContext applicationContext) {
        // 创建GameManager实例（单例模式）
        GameManager gameManager = GameManager.createInstance(applicationContext);
        
        // 获取默认创建的游戏地图
        GameMap gameMap = gameManager.getGameMap();
        System.out.println("默认地图大小: " + gameMap.getWidth() + "x" + gameMap.getHeight());
        
        // 打印地图中的一些地块信息
        printMapInfo(gameMap, 0, 0, 5, 5);
        
        // 创建一个新的更小的地图
        gameManager.createNewGameMap(20, 20);
        System.out.println("新地图大小: " + gameManager.getGameMap().getWidth() + "x" + gameManager.getGameMap().getHeight());
        
        // 重置为默认大小的地图
        gameManager.resetGameMap();
        System.out.println("重置后地图大小: " + gameManager.getGameMap().getWidth() + "x" + gameManager.getGameMap().getHeight());
        
        // 启动游戏循环（这会在后台线程中运行）
        gameManager.start();
        
        System.out.println("游戏管理器已启动，地图将在后台更新...");
    }
    
    /**
     * 打印指定区域的地图信息
     */
    private static void printMapInfo(GameMap gameMap, int startX, int startY, int endX, int endY) {
        System.out.println("地图区域 (" + startX + "," + startY + ") 到 (" + endX + "," + endY + ") 的信息:");
        
        for (int x = startX; x < endX && x < gameMap.getWidth(); x++) {
            for (int y = startY; y < endY && y < gameMap.getHeight(); y++) {
                IGameCell cell = gameMap.getGameCell(x, y);
                if (cell != null) {
                    System.out.println(String.format("位置(%d,%d): 地形=%s, 资源=%s, 数量=%d", 
                        x, y, 
                        cell.getTerrain().getName(),
                        cell.getResource() != null ? cell.getResource().getResourceName() : "无",
                        cell.getResourceRemindCount()
                    ));
                }
            }
        }
        System.out.println();
    }
    
    /**
     * 演示地图的一些基本操作
     */
    public static void demonstrateMapOperations(GameManager gameManager) {
        GameMap gameMap = gameManager.getGameMap();
        
        // 检查坐标有效性
        System.out.println("坐标(10,10)是否有效: " + gameMap.isValidCoordinate(10, 10));
        System.out.println("坐标(100,100)是否有效: " + gameMap.isValidCoordinate(100, 100));
        
        // 获取特定位置的地块
        IGameCell cell = gameMap.getGameCell(10, 10);
        if (cell != null) {
            System.out.println("位置(10,10)的地形: " + cell.getTerrain().getName());
        }
        
        // 获取所有地块的数量
        System.out.println("地图总地块数: " + gameMap.getAllCells().size());
    }
}