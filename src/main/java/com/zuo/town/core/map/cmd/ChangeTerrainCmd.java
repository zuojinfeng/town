package com.zuo.town.core.map.cmd;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 改变地形命令
 * 用于动态修改地图上指定位置的地形类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeTerrainCmd {
    private int x;              // X坐标
    private int y;              // Y坐标
    private String terrainType; // 地形类型（GRASSLAND, FOREST, WETLAND, HIGHLAND）
    
    /**
     * Builder模式构建器
     */
    public static class Builder {
        private int x;
        private int y;
        private String terrainType;
        
        public Builder setPosition(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }
        
        public Builder setX(int x) {
            this.x = x;
            return this;
        }
        
        public Builder setY(int y) {
            this.y = y;
            return this;
        }
        
        public Builder setTerrainType(String terrainType) {
            this.terrainType = terrainType;
            return this;
        }
        
        public ChangeTerrainCmd build() {
            return new ChangeTerrainCmd(x, y, terrainType);
        }
    }
    
    /**
     * 创建Builder实例
     */
    public static Builder builder() {
        return new Builder();
    }
}