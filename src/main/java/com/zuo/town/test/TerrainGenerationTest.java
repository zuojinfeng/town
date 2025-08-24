package com.zuo.town.test;

import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.TerrainEnum;
import com.zuo.town.core.map.impl.GameMap;

/**
 * 地形生成测试类
 * 用于验证新的地形生成算法
 */
public class TerrainGenerationTest {
    
    public static void main(String[] args) {
        System.out.println("=== 地形生成测试 ===");
        
        // 创建一个较小的地图用于测试
        GameMap testMap = new GameMap(30, 20);
        
        // 统计各种地形的数量
        int grassCount = 0;
        int forestCount = 0;
        int wetlandCount = 0;
        int highlandCount = 0;
        
        System.out.println("地图大小: " + testMap.getWidth() + "x" + testMap.getHeight());
        System.out.println();
        
        // 打印地图并统计地形
        System.out.println("地形地图 (G=草地, F=森林, W=水地, H=山地):");
        for (int y = 0; y < testMap.getHeight(); y++) {
            for (int x = 0; x < testMap.getWidth(); x++) {
                IGameCell cell = testMap.getGameCell(x, y);
                if (cell != null) {
                    char symbol = ' ';
                    switch (cell.getTerrain()) {
                        case GRASSLAND:
                            symbol = 'G';
                            grassCount++;
                            break;
                        case FOREST:
                            symbol = 'F';
                            forestCount++;
                            break;
                        case WETLAND:
                            symbol = 'W';
                            wetlandCount++;
                            break;
                        case HIGHLAND:
                            symbol = 'H';
                            highlandCount++;
                            break;
                    }
                    System.out.print(symbol + " ");
                } else {
                    System.out.print("? ");
                }
            }
            System.out.println();
        }
        
        System.out.println();
        System.out.println("=== 地形统计 ===");
        System.out.println("草地 (G): " + grassCount + " 格");
        System.out.println("森林 (F): " + forestCount + " 格");
        System.out.println("水地 (W): " + wetlandCount + " 格");
        System.out.println("山地 (H): " + highlandCount + " 格");
        System.out.println("总计: " + (grassCount + forestCount + wetlandCount + highlandCount) + " 格");
        
        // 验证河流是否斜向连续
        System.out.println();
        System.out.println("=== 河流连续性检查 ===");
        validateRiverContinuity(testMap);
        
        // 验证山脉聚集性
        System.out.println();
        System.out.println("=== 山脉聚集性检查 ===");
        validateMountainClustering(testMap);
    }
    
    /**
     * 验证河流的连续性
     */
    private static void validateRiverContinuity(GameMap testMap) {
        int riverSegments = 0;
        boolean foundRiver = false;
        
        for (int y = 0; y < testMap.getHeight(); y++) {
            for (int x = 0; x < testMap.getWidth(); x++) {
                IGameCell cell = testMap.getGameCell(x, y);
                if (cell != null && cell.getTerrain() == TerrainEnum.WETLAND) {
                    riverSegments++;
                    foundRiver = true;
                }
            }
        }
        
        if (foundRiver) {
            System.out.println("✓ 发现河流，共 " + riverSegments + " 个水地格子");
            
            // 检查河流是否大致呈斜向分布
            int diagonalRiverCount = 0;
            for (int y = 0; y < testMap.getHeight() - 1; y++) {
                for (int x = 0; x < testMap.getWidth() - 1; x++) {
                    IGameCell current = testMap.getGameCell(x, y);
                    IGameCell rightDown = testMap.getGameCell(x + 1, y + 1);
                    
                    if (current != null && rightDown != null &&
                        current.getTerrain() == TerrainEnum.WETLAND &&
                        rightDown.getTerrain() == TerrainEnum.WETLAND) {
                        diagonalRiverCount++;
                    }
                }
            }
            
            if (diagonalRiverCount > 0) {
                System.out.println("✓ 河流呈斜向流动，发现 " + diagonalRiverCount + " 个斜向连接");
            } else {
                System.out.println("⚠ 河流不呈明显斜向流动");
            }
        } else {
            System.out.println("✗ 未发现河流");
        }
    }
    
    /**
     * 验证山脉的聚集性
     */
    private static void validateMountainClustering(GameMap testMap) {
        int mountainClusters = 0;
        int totalMountains = 0;
        
        for (int y = 0; y < testMap.getHeight(); y++) {
            for (int x = 0; x < testMap.getWidth(); x++) {
                IGameCell cell = testMap.getGameCell(x, y);
                if (cell != null && cell.getTerrain() == TerrainEnum.HIGHLAND) {
                    totalMountains++;
                    
                    // 检查周围是否有其他山地（聚集性）
                    boolean hasNeighborMountain = false;
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            if (dx == 0 && dy == 0) continue;
                            
                            int nx = x + dx;
                            int ny = y + dy;
                            if (nx >= 0 && nx < testMap.getWidth() && 
                                ny >= 0 && ny < testMap.getHeight()) {
                                
                                IGameCell neighbor = testMap.getGameCell(nx, ny);
                                if (neighbor != null && neighbor.getTerrain() == TerrainEnum.HIGHLAND) {
                                    hasNeighborMountain = true;
                                    break;
                                }
                            }
                        }
                        if (hasNeighborMountain) break;
                    }
                    
                    if (hasNeighborMountain) {
                        mountainClusters++;
                    }
                }
            }
        }
        
        if (totalMountains > 0) {
            double clusteringRatio = (double) mountainClusters / totalMountains;
            System.out.println("✓ 发现 " + totalMountains + " 个山地格子");
            System.out.println("✓ 其中 " + mountainClusters + " 个山地有相邻山地");
            System.out.println("✓ 山脉聚集度: " + String.format("%.1f%%", clusteringRatio * 100));
            
            if (clusteringRatio > 0.3) {
                System.out.println("✓ 山脉聚集效果良好");
            } else {
                System.out.println("⚠ 山脉过于分散");
            }
        } else {
            System.out.println("✗ 未发现山地");
        }
    }
}