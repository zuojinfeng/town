package com.zuo.town.ui.config;

import com.zuo.town.core.map.TerrainEnum;
import javafx.scene.paint.Color;

import java.util.EnumMap;
import java.util.Map;

/**
 * 地形颜色配置类
 * 根据地形类型返回对应的渲染颜色
 */
public class TerrainColorConfig {
    
    private static final Map<TerrainEnum, Color> TERRAIN_COLORS = new EnumMap<>(TerrainEnum.class);
    
    static {
        // 根据注释中的颜色要求配置
        TERRAIN_COLORS.put(TerrainEnum.GRASSLAND, Color.LIGHTGREEN);    // 草地-绿色
        TERRAIN_COLORS.put(TerrainEnum.HIGHLAND, Color.DARKGOLDENROD);  // 山地-暗黄色
        TERRAIN_COLORS.put(TerrainEnum.WETLAND, Color.LIGHTBLUE);       // 水地-蓝色
        TERRAIN_COLORS.put(TerrainEnum.FOREST, Color.DARKGREEN);        // 森林-深绿色
    }
    
    /**
     * 获取地形对应的颜色
     * @param terrain 地形类型
     * @return 颜色
     */
    public static Color getTerrainColor(TerrainEnum terrain) {
        return TERRAIN_COLORS.getOrDefault(terrain, Color.GRAY);
    }
    
    /**
     * 获取所有地形颜色配置
     * @return 地形颜色映射
     */
    public static Map<TerrainEnum, Color> getAllTerrainColors() {
        return new EnumMap<>(TERRAIN_COLORS);
    }
}