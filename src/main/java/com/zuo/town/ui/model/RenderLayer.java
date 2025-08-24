package com.zuo.town.ui.model;

/**
 * 渲染层枚举
 * 定义不同的显示层，支持组合显示
 */
public enum RenderLayer {
    TERRAIN("地形"),
    BUILDING("建筑"),
    CHARACTER("人物");
    
    private final String displayName;
    
    RenderLayer(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}