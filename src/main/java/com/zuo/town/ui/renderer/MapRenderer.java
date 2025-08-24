package com.zuo.town.ui.renderer;

import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.ui.config.TerrainColorConfig;
import com.zuo.town.ui.model.RenderLayer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * 地图渲染器
 * 负责将游戏地图渲染到JavaFX Canvas上
 */
public class MapRenderer {
    
    private static final int CELL_SIZE = 40; // 每个格子的像素大小（增大）
    private static final double CHARACTER_OPACITY = 0.7; // 人物透明度，保证可以看到地形建筑
    
    private Canvas canvas;
    private GraphicsContext gc;
    private GameMap gameMap;
    private Set<RenderLayer> enabledLayers;
    private boolean showCoordinates = false; // 是否显示坐标系
    private boolean showResourceCount = false; // 是否显示资源数量
    
    // 缩放和平移相关
    private double zoomLevel = 1.0; // 缩放级别
    private double translateX = 0; // X轴平移
    private double translateY = 0; // Y轴平移
    private static final double MIN_ZOOM = 0.5; // 最小缩放
    private static final double MAX_ZOOM = 3.0; // 最大缩放
    
    public MapRenderer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.enabledLayers = EnumSet.allOf(RenderLayer.class); // 默认显示所有层
    }
    
    /**
     * 设置要渲染的游戏地图
     */
    public void setGameMap(GameMap gameMap) {
        this.gameMap = gameMap;
        // 调整Canvas大小以适应地图，为坐标轴留出空间
        if (gameMap != null) {
            canvas.setWidth(gameMap.getWidth() * CELL_SIZE + 25); // 左侧留出25像素给Y轴
            canvas.setHeight(gameMap.getHeight() * CELL_SIZE + 20); // 顶部留出20像素给X轴
        }
    }
    
    /**
     * 设置启用的渲染层
     */
    public void setEnabledLayers(Set<RenderLayer> layers) {
        this.enabledLayers = EnumSet.copyOf(layers);
    }
    
    /**
     * 设置是否显示坐标系
     */
    public void setShowCoordinates(boolean showCoordinates) {
        this.showCoordinates = showCoordinates;
    }
    
    /**
     * 设置是否显示资源数量
     */
    public void setShowResourceCount(boolean showResourceCount) {
        this.showResourceCount = showResourceCount;
    }
    
    /**
     * 渲染整个地图
     */
    public void render() {
        if (gameMap == null) {
            return;
        }
        
        // 保存原始变换状态
        gc.save();
        
        // 清空画布
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // 应用缩放和平移变换
        gc.translate(translateX, translateY);
        gc.scale(zoomLevel, zoomLevel);
        
        // 按层次顺序渲染
        if (enabledLayers.contains(RenderLayer.TERRAIN)) {
            renderTerrain();
        }
        
        if (enabledLayers.contains(RenderLayer.BUILDING)) {
            renderBuildings();
        }
        
        if (enabledLayers.contains(RenderLayer.CHARACTER)) {
            renderCharacters();
        }
        
        // 渲染坐标系（在最顶层）
        if (showCoordinates) {
            renderCoordinates();
        }
        
        // 恢复原始变换状态
        gc.restore();
    }
    
    /**
     * 渲染地形层
     */
    private void renderTerrain() {
        for (int x = 0; x < gameMap.getWidth(); x++) {
            for (int y = 0; y < gameMap.getHeight(); y++) {
                IGameCell cell = gameMap.getGameCell(x, y);
                if (cell != null) {
                    renderTerrainCell(x, y, cell);
                }
            }
        }
    }
    
    /**
     * 渲染单个地形格子
     */
    private void renderTerrainCell(int x, int y, IGameCell cell) {
        Color terrainColor = TerrainColorConfig.getTerrainColor(cell.getTerrain());
        
        // 为坐标轴留出空间的偏移
        int offsetX = 25; // Y轴宽度
        int offsetY = 20; // X轴高度
        
        // 设置填充颜色
        gc.setFill(terrainColor);
        gc.fillRect(x * CELL_SIZE + offsetX, y * CELL_SIZE + offsetY, CELL_SIZE, CELL_SIZE);
        
        // 绘制格子边框
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(0.5);
        gc.strokeRect(x * CELL_SIZE + offsetX, y * CELL_SIZE + offsetY, CELL_SIZE, CELL_SIZE);
        
        // 如果开启了资源显示且有资源，在右下角显示资源数量
        if (showResourceCount && cell.getResource() != null && cell.getResourceRemindCount() > 0) {
            gc.setFill(Color.BLACK);
            gc.setFont(javafx.scene.text.Font.font(10));
            gc.fillText(String.valueOf(cell.getResourceRemindCount()), 
                       x * CELL_SIZE + offsetX + CELL_SIZE - 25, 
                       y * CELL_SIZE + offsetY + CELL_SIZE - 5);
        }
    }
    
    /**
     * 渲染建筑层
     */
    private void renderBuildings() {
        // TODO: 当有建筑数据时实现
        // 这里需要从GameManager获取建筑列表
        renderPlaceholder(Color.BROWN, "B");
    }
    
    /**
     * 渲染角色层
     */
    private void renderCharacters() {
        // TODO: 当有角色数据时实现
        // 这里需要从GameManager获取角色列表
        renderPlaceholder(Color.RED.deriveColor(0, 1, 1, CHARACTER_OPACITY), "C");
    }
    
    /**
     * 渲染占位符（用于演示）
     */
    private void renderPlaceholder(Color color, String symbol) {
        if (gameMap == null) return;
        
        // 为坐标轴留出空间的偏移
        int offsetX = 25; // Y轴宽度
        int offsetY = 20; // X轴高度
        
        // 在一些随机位置放置占位符
        gc.setFill(color);
        for (int i = 0; i < 5; i++) {
            int x = (int) (Math.random() * gameMap.getWidth());
            int y = (int) (Math.random() * gameMap.getHeight());
            
            // 绘制圆形表示建筑或角色
            gc.fillOval(x * CELL_SIZE + offsetX + 2, y * CELL_SIZE + offsetY + 2, CELL_SIZE - 4, CELL_SIZE - 4);
            
            // 绘制标识符
            gc.setFill(Color.WHITE);
            gc.fillText(symbol, x * CELL_SIZE + offsetX + CELL_SIZE/2 - 3, y * CELL_SIZE + offsetY + CELL_SIZE/2 + 3);
            gc.setFill(color);
        }
    }
    
    /**
     * 渲染指定区域
     */
    public void renderRegion(int startX, int startY, int endX, int endY) {
        if (gameMap == null) {
            return;
        }
        
        // 限制渲染范围
        startX = Math.max(0, startX);
        startY = Math.max(0, startY);
        endX = Math.min(gameMap.getWidth(), endX);
        endY = Math.min(gameMap.getHeight(), endY);
        
        // 清空指定区域
        gc.clearRect(startX * CELL_SIZE, startY * CELL_SIZE, 
                    (endX - startX) * CELL_SIZE, (endY - startY) * CELL_SIZE);
        
        // 渲染指定区域的地形
        if (enabledLayers.contains(RenderLayer.TERRAIN)) {
            for (int x = startX; x < endX; x++) {
                for (int y = startY; y < endY; y++) {
                    IGameCell cell = gameMap.getGameCell(x, y);
                    if (cell != null) {
                        renderTerrainCell(x, y, cell);
                    }
                }
            }
        }
    }
    
    /**
     * 获取格子大小
     */
    public static int getCellSize() {
        return CELL_SIZE;
    }
    
    /**
     * 根据像素坐标获取地图坐标
     * @param pixelX 像素X坐标
     * @param pixelY 像素Y坐标
     * @return 地图坐标数组 [x, y]，如果超出范围返回null
     */
    public int[] getMapCoordinateFromPixel(double pixelX, double pixelY) {
        if (gameMap == null) return null;
        
        // 考虑缩放和平移变换
        double transformedX = (pixelX - translateX) / zoomLevel;
        double transformedY = (pixelY - translateY) / zoomLevel;
        
        // 考虑坐标轴的偏移
        int offsetX = 25; // Y轴宽度
        int offsetY = 20; // X轴高度
        
        // 计算地图坐标
        int mapX = (int) ((transformedX - offsetX) / CELL_SIZE);
        int mapY = (int) ((transformedY - offsetY) / CELL_SIZE);
        
        // 检查是否在地图范围内
        if (mapX >= 0 && mapX < gameMap.getWidth() && mapY >= 0 && mapY < gameMap.getHeight()) {
            return new int[]{mapX, mapY};
        }
        
        return null;
    }
    
    /**
     * 设置缩放级别
     */
    public void setZoomLevel(double zoom) {
        this.zoomLevel = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
    }
    
    /**
     * 获取缩放级别
     */
    public double getZoomLevel() {
        return zoomLevel;
    }
    
    /**
     * 缩放到指定点
     */
    public void zoomAt(double centerX, double centerY, double zoomFactor) {
        double oldZoom = this.zoomLevel;
        double newZoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, oldZoom * zoomFactor));
        
        if (newZoom != oldZoom) {
            // 计算缩放中心点的世界坐标
            double worldX = (centerX - translateX) / oldZoom;
            double worldY = (centerY - translateY) / oldZoom;
            
            // 更新缩放级别
            this.zoomLevel = newZoom;
            
            // 调整平移使缩放中心保持不变
            this.translateX = centerX - worldX * newZoom;
            this.translateY = centerY - worldY * newZoom;
        }
    }
    
    /**
     * 平移地图
     */
    public void translate(double deltaX, double deltaY) {
        this.translateX += deltaX;
        this.translateY += deltaY;
    }
    
    /**
     * 设置平移值
     */
    public void setTranslation(double x, double y) {
        this.translateX = x;
        this.translateY = y;
    }
    
    /**
     * 获取X轴平移值
     */
    public double getTranslateX() {
        return translateX;
    }
    
    /**
     * 获取Y轴平移值
     */
    public double getTranslateY() {
        return translateY;
    }
    
    /**
     * 重置缩放和平移
     */
    public void resetView() {
        this.zoomLevel = 1.0;
        this.translateX = 0;
        this.translateY = 0;
    }
    
    /**
     * 渲染坐标系
     */
    private void renderCoordinates() {
        if (gameMap == null) return;
        
        // 设置坐标轴的样式
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.setFill(Color.BLACK);
        gc.setFont(javafx.scene.text.Font.font("Arial", 10));
        
        // 绘制X轴（顶部固定）
        gc.strokeLine(0, 0, gameMap.getWidth() * CELL_SIZE, 0);
        for (int x = 0; x < gameMap.getWidth(); x++) {
            // 每个格子都显示坐标
            gc.setFill(Color.WHITE);
            gc.fillRect(x * CELL_SIZE, 0, CELL_SIZE, 20);
            gc.setFill(Color.BLACK);
            gc.strokeRect(x * CELL_SIZE, 0, CELL_SIZE, 20);
            gc.fillText(String.valueOf(x), x * CELL_SIZE + CELL_SIZE/2 - 5, 15);
        }
        
        // 绘制Y轴（左侧固定）
        gc.strokeLine(0, 0, 0, gameMap.getHeight() * CELL_SIZE);
        for (int y = 0; y < gameMap.getHeight(); y++) {
            // 每个格子都显示坐标
            gc.setFill(Color.WHITE);
            gc.fillRect(0, y * CELL_SIZE, 25, CELL_SIZE);
            gc.setFill(Color.BLACK);
            gc.strokeRect(0, y * CELL_SIZE, 25, CELL_SIZE);
            gc.fillText(String.valueOf(y), 5, y * CELL_SIZE + CELL_SIZE/2 + 3);
        }
    }
}