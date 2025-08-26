package com.zuo.town.ui.renderer;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.character.impl.MovingTask;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.ui.config.TerrainColorConfig;
import com.zuo.town.ui.model.RenderLayer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
            canvas.setWidth(gameMap.getWidth() * CELL_SIZE + 30); // 左侧留出30像素给Y轴
            canvas.setHeight(gameMap.getHeight() * CELL_SIZE + 25); // 顶部留出25像素给X轴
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

        Map<String, IGameCell> allCells = gameMap.getAllCells();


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
        
        // 为坐标轴留出空间的偏移（与坐标系渲染保持一致）
        int offsetX = 30; // Y轴宽度
        int offsetY = 25; // X轴高度
        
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
        // 从GameManager获取建筑列表
        ConcurrentHashMap<Integer, IBuilding> buildingMap = GameManager.getInstance().getBuildingMap();
        
        // 为坐标轴留出空间的偏移
        int offsetX = 30; // Y轴宽度
        int offsetY = 25; // X轴高度
        
        for (IBuilding building : buildingMap.values()) {
            IGameCell gameCell = building.getGameCell();
            if (gameCell == null) continue;
            
            int x = gameCell.getX();
            int y = gameCell.getY();
            BuildingEnum buildingType = building.getBuildingType();
            
            // 渲染不同类型的建筑
            renderBuildingIcon(x, y, buildingType, building.getState(), offsetX, offsetY);
        }
    }
    
    /**
     * 渲染角色层
     */
    private void renderCharacters() {
        // 从 GameManager 获取角色列表
        GameManager gameManager = GameManager.getInstance();
        GameTime gameTime = gameManager.getGameTime();

        if (gameManager != null && gameManager.getCharacterMap() != null) {
            // 为坐标轴留出空间的偏移
            int offsetX = 30; // Y轴宽度
            int offsetY = 25; // X轴高度
            
            // 遍历所有角色
            gameManager.getCharacterMap().values().forEach(character -> {
                if (character.getCell() != null) {
                    int cellX = character.getCell().getX();
                    int cellY = character.getCell().getY();

                    ITask currentTask = character.getCurrentTask();

                    if (currentTask != null) {
                        if (Objects.equals(currentTask.getTaskingType(), ITask.MOVING)) {
                            MovingTask movingTask = (MovingTask) currentTask;
                            // 绘制箭头并根据进度移动人物位置
                            IGameCell targetCell = movingTask.getTargetCell();
                            IGameCell startCell = movingTask.getStartCell();

                            int allTime = movingTask.getAllTime();
                            int remindTime = movingTask.getRemindTime(gameTime);

                            // 计算进度（0.0 - 1.0）
                            double progress = 1.0 - (double) remindTime / allTime;
                            progress = Math.max(0.0, Math.min(1.0, progress));

                            // 绘制移动路径箭头
                            renderMovementArrow(startCell, targetCell, offsetX, offsetY);

                            // 计算角色在路径上的当前位置
                            double[] currentPos = calculateMovementPosition(startCell, targetCell, progress);
                            
                            // 渲染移动中的角色
                            renderMovingCharacter(character, currentPos[0], currentPos[1], offsetX, offsetY, progress);
                            
                            return; // 移动中的角色不渲染静态位置
                        }else if (Objects.equals(currentTask.getTaskingType(), ITask.BUILD_BUILDING)) {
                            // 渲染建造中的角色（锤子动画效果）
                            renderBuildingCharacter(character, cellX, cellY, offsetX, offsetY, gameTime);
                            return; // 建造中的角色不渲染默认的圆形图标
                        }else if (Objects.equals(currentTask.getTaskingType(), ITask.BUILDING_WORKING)) {
                            // 根据在不同建筑工作显示不同图标，如睡觉zzz，矿场稿子，农田玉米
                            renderWorkingCharacter(character, cellX, cellY, offsetX, offsetY, gameTime, currentTask);
                            return; // 工作中的角色不渲染默认的圆形图标
                        }else if (Objects.equals(currentTask.getTaskingType(), ITask.EXPLOIT_RESOURCE)) {
                            // 渲染收集资源中的角色（根据资源类型显示不同动画）
                            renderResourceCollectingCharacter(character, cellX, cellY, offsetX, offsetY, gameTime, currentTask);
                            return; // 收集资源中的角色不渲染默认的圆形图标
                        }
                    }

                    // 计算渲染位置
                    double renderX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0 - 10; // 居中
                    double renderY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0 - 10;
                    
                    // 绘制角色图标（圆形）
                    gc.setFill(Color.BLUE.deriveColor(0, 1, 1, CHARACTER_OPACITY));
                    gc.fillOval(renderX, renderY, 20, 20);
                    
                    // 绘制边框
                    gc.setStroke(Color.DARKBLUE);
                    gc.setLineWidth(2);
                    gc.strokeOval(renderX, renderY, 20, 20);
                    
                    // 显示角色名称（可选）
                    if (character.getName() != null && !character.getName().isEmpty()) {
                        gc.setFill(Color.BLACK);
                        gc.setFont(javafx.scene.text.Font.font(8));
                        gc.fillText(character.getName(), renderX - 5, renderY + 35);
                    }
                }
            });
        }
        
        // 如果没有真实角色数据，可以显示占位符（可选）
        // renderPlaceholder(Color.RED.deriveColor(0, 1, 1, CHARACTER_OPACITY), "C");
    }
    
    /**
     * 渲染占位符（用于演示）
     */
    private void renderPlaceholder(Color color, String symbol) {
        if (gameMap == null) return;
        
        // 为坐标轴留出空间的偏移（与坐标系渲染保持一致）
        int offsetX = 30; // Y轴宽度
        int offsetY = 25; // X轴高度
        
        // 在一些随机位置放置占位符
        gc.setFill(color);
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
        
        // 考虑坐标轴的偏移（与渲染保持一致）
        int offsetX = 30; // Y轴宽度
        int offsetY = 25; // X轴高度
        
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
        
        // 坐标轴的样式设置
        gc.setStroke(Color.DARKBLUE);
        gc.setLineWidth(1);
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
        
        // 坐标轴的偏移量
        int offsetX = 30; // Y轴宽度（增加了宽度）
        int offsetY = 25; // X轴高度（增加了高度）
        
        // 绘制X轴标签（水平方向，顶部）
        gc.setFill(Color.LIGHTGRAY.deriveColor(0, 1, 1, 0.8));
        gc.fillRect(offsetX, 0, gameMap.getWidth() * CELL_SIZE, offsetY);
        
        gc.setStroke(Color.DARKBLUE);
        gc.strokeRect(offsetX, 0, gameMap.getWidth() * CELL_SIZE, offsetY);
        
        // X轴数字标签（从0开始）
        gc.setFill(Color.DARKBLUE);
        for (int x = 0; x < gameMap.getWidth(); x++) {
            String label = String.valueOf(x); // 从0开始
            
            // 在每个格子中央显示数字
            double textWidth = gc.getFont().getSize() * label.length() * 0.6;
            double textX = offsetX + x * CELL_SIZE + (CELL_SIZE - textWidth) / 2;
            double textY = offsetY / 2 + 5; // 垂直居中
            
            gc.fillText(label, textX, textY);
            
            // 绘制垂直分割线
            if (x > 0) {
                gc.setStroke(Color.GRAY);
                gc.strokeLine(offsetX + x * CELL_SIZE, 0, offsetX + x * CELL_SIZE, offsetY);
                gc.setStroke(Color.DARKBLUE);
            }
        }
        
        // 绘制Y轴标签（垂直方向，左侧）
        gc.setFill(Color.LIGHTGRAY.deriveColor(0, 1, 1, 0.8));
        gc.fillRect(0, offsetY, offsetX, gameMap.getHeight() * CELL_SIZE);
        
        gc.setStroke(Color.DARKBLUE);
        gc.strokeRect(0, offsetY, offsetX, gameMap.getHeight() * CELL_SIZE);
        
        // Y轴数字标签（从0开始）
        gc.setFill(Color.DARKBLUE);
        for (int y = 0; y < gameMap.getHeight(); y++) {
            String label = String.valueOf(y); // 从0开始
            
            // 在每个格子中央显示数字
            double textWidth = gc.getFont().getSize() * label.length() * 0.6;
            double textX = (offsetX - textWidth) / 2;
            double textY = offsetY + y * CELL_SIZE + CELL_SIZE / 2 + 5; // 垂直居中
            
            gc.fillText(label, textX, textY);
            
            // 绘制水平分割线
            if (y > 0) {
                gc.setStroke(Color.GRAY);
                gc.strokeLine(0, offsetY + y * CELL_SIZE, offsetX, offsetY + y * CELL_SIZE);
                gc.setStroke(Color.DARKBLUE);
            }
        }
        
        // 绘制左上角的交叉区域（坐标原点）
        gc.setFill(Color.DARKGRAY.deriveColor(0, 1, 1, 0.8));
        gc.fillRect(0, 0, offsetX, offsetY);
        gc.setStroke(Color.DARKBLUE);
        gc.strokeRect(0, 0, offsetX, offsetY);
        
        // 在左上角显示 "XY" 标识
        gc.setFill(Color.WHITE);
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 10));
        gc.fillText("Y\\X", 8, offsetY - 6);
        
        // 恢复字体
        gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
    }
    
    /**
     * 绘制移动任务的箭头路径
     * @param startCell 起始位置
     * @param targetCell 目标位置
     * @param offsetX X轴偏移
     * @param offsetY Y轴偏移
     */
    private void renderMovementArrow(IGameCell startCell, IGameCell targetCell, int offsetX, int offsetY) {
        // 计算起始和目标位置的像素坐标（格子中心点）
        double startX = startCell.getX() * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
        double startY = startCell.getY() * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
        double targetX = targetCell.getX() * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
        double targetY = targetCell.getY() * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
        
        // 设置箭头样式
        gc.setStroke(Color.BLUE.deriveColor(0, 1, 1, 0.7));
        gc.setLineWidth(2);
        
        // 绘制主箭头线
        gc.strokeLine(startX, startY, targetX, targetY);
        
        // 绘制箭头头部
        double angle = Math.atan2(targetY - startY, targetX - startX);
        double arrowLength = 15;
        double arrowAngle = Math.PI / 6; // 30度
        
        double arrowX1 = targetX - arrowLength * Math.cos(angle - arrowAngle);
        double arrowY1 = targetY - arrowLength * Math.sin(angle - arrowAngle);
        double arrowX2 = targetX - arrowLength * Math.cos(angle + arrowAngle);
        double arrowY2 = targetY - arrowLength * Math.sin(angle + arrowAngle);
        
        gc.strokeLine(targetX, targetY, arrowX1, arrowY1);
        gc.strokeLine(targetX, targetY, arrowX2, arrowY2);
        
        // 绘制起始点标记（绿色圆点）
        gc.setFill(Color.GREEN.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(startX - 4, startY - 4, 8, 8);
        
        // 绘制目标点标记（红色圆点）
        gc.setFill(Color.RED.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(targetX - 4, targetY - 4, 8, 8);
    }
    
    /**
     * 根据进度计算角色在移动路径上的当前位置
     * @param startCell 起始位置
     * @param targetCell 目标位置
     * @param progress 进度（0.0 - 1.0）
     * @return 包含[x, y]的数组，表示当前位置的格子坐标
     */
    private double[] calculateMovementPosition(IGameCell startCell, IGameCell targetCell, double progress) {
        double startX = startCell.getX();
        double startY = startCell.getY();
        double targetX = targetCell.getX();
        double targetY = targetCell.getY();
        
        // 线性插值计算当前位置
        double currentX = startX + (targetX - startX) * progress;
        double currentY = startY + (targetY - startY) * progress;
        
        return new double[]{currentX, currentY};
    }
    
    /**
     * 渲染正在移动中的角色
     * @param character 角色对象
     * @param cellX 角色当前所在的格子X坐标（可以是小数）
     * @param cellY 角色当前所在的格子Y坐标（可以是小数）
     * @param offsetX X轴偏移
     * @param offsetY Y轴偏移
     * @param progress 移动进度（0.0 - 1.0）
     */
    private void renderMovingCharacter(com.zuo.town.core.character.ICharacter character, 
                                     double cellX, double cellY, 
                                     int offsetX, int offsetY, 
                                     double progress) {
        // 计算渲染位置（像素坐标）
        double renderX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0 - 12; // 居中，稍微大一点
        double renderY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0 - 12;
        
        // 绘制移动中的角色图标（橙色，比静态角色大一点）
        gc.setFill(Color.ORANGE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(renderX, renderY, 24, 24);
        
        // 绘制边框
        gc.setStroke(Color.DARKORANGE);
        gc.setLineWidth(3);
        gc.strokeOval(renderX, renderY, 24, 24);
        
        // 显示进度百分比
        gc.setFill(Color.BLACK);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText(String.format("%.0f%%", progress * 100), renderX - 5, renderY + 35);
        
        // 显示角色名称
        if (character.getName() != null && !character.getName().isEmpty()) {
            gc.setFill(Color.DARKBLUE);
            gc.setFont(javafx.scene.text.Font.font(8));
            gc.fillText(character.getName(), renderX - 8, renderY + 50);
        }
    }
    
    /**
     * 渲染建造中的角色（锤子动画效果）
     * @param character 角色对象
     * @param cellX 角色所在的格子X坐标
     * @param cellY 角色所在的格子Y坐标
     * @param offsetX X轴偏移
     * @param offsetY Y轴偏移
     * @param gameTime 游戏时间（用于计算动画帧）
     */
    private void renderBuildingCharacter(com.zuo.town.core.character.ICharacter character, 
                                       int cellX, int cellY, 
                                       int offsetX, int offsetY, 
                                       GameTime gameTime) {
        // 计算基本渲染位置（像素坐标）
        double baseX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
        double baseY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
        
        // 使用游戏时间计算动画帧（每秒打击2次）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double animationCycle = (timeMillis % 500) / 500.0; // 0.5秒一个周期
        
        // 计算锤子的摇摆角度（-45度到+15度的摆动）
        double hammerAngle;
        if (animationCycle < 0.3) {
            // 上挥阶段（0-0.3）：从-45度到+15度
            hammerAngle = -45 + (60 * animationCycle / 0.3);
        } else if (animationCycle < 0.5) {
            // 下砸阶段（0.3-0.5）：从+15度到-30度
            hammerAngle = 15 - (45 * (animationCycle - 0.3) / 0.2);
        } else {
            // 恢复阶段（0.5-1.0）：从-30度到-45度
            hammerAngle = -30 - (15 * (animationCycle - 0.5) / 0.5);
        }
        
        // 转换为弧度
        double hammerAngleRad = Math.toRadians(hammerAngle);
        
        // 锤子的尺寸参数
        double hammerLength = 25; // 锤子柄长度
        double hammerHeadWidth = 12; // 锤子头宽度
        double hammerHeadHeight = 8; // 锤子头高度
        
        // 计算锤子头的位置
        double hammerHeadX = baseX + hammerLength * Math.cos(hammerAngleRad);
        double hammerHeadY = baseY + hammerLength * Math.sin(hammerAngleRad);
        
        // 绘制锤子柄（棕色线条）
        gc.setStroke(Color.SADDLEBROWN);
        gc.setLineWidth(4);
        gc.strokeLine(baseX, baseY, hammerHeadX, hammerHeadY);
        
        // 绘制锤子头（灰色矩形）
        gc.save(); // 保存当前状态
        gc.translate(hammerHeadX, hammerHeadY); // 移动到锤子头位置
        gc.rotate(Math.toDegrees(hammerAngleRad)); // 旋转到锤子角度
        
        // 锤子头主体（深灰色）
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(-hammerHeadWidth/2, -hammerHeadHeight/2, hammerHeadWidth, hammerHeadHeight);
        
        // 锤子头边框（黑色）
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(-hammerHeadWidth/2, -hammerHeadHeight/2, hammerHeadWidth, hammerHeadHeight);
        
        gc.restore(); // 恢复状态
        
        // 绘制手柄位置（小圆点表示手部）
        gc.setFill(Color.PEACHPUFF); // 肉色
        gc.fillOval(baseX - 4, baseY - 4, 8, 8);
        gc.setStroke(Color.BROWN);
        gc.setLineWidth(1);
        gc.strokeOval(baseX - 4, baseY - 4, 8, 8);
        
        // 在建造位置显示特效（小星星或火花）
        if (animationCycle < 0.1) { // 只在打击的瞬间显示
            // 绘制的火花效果
            double sparkX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
            double sparkY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0 + 15; // 在地面位置
            
            gc.setFill(Color.YELLOW.deriveColor(0, 1, 1, 0.8));
            for (int i = 0; i < 3; i++) {
                double sparkOffsetX = (Math.random() - 0.5) * 10;
                double sparkOffsetY = (Math.random() - 0.5) * 5;
                gc.fillOval(sparkX + sparkOffsetX - 1, sparkY + sparkOffsetY - 1, 2, 2);
            }
        }
        
        // 显示建造状态文字
        gc.setFill(Color.DARKRED);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("建造中...", baseX - 20, baseY + 35);
        
        // 显示角色名称
        if (character.getName() != null && !character.getName().isEmpty()) {
            gc.setFill(Color.DARKBLUE);
            gc.setFont(javafx.scene.text.Font.font(8));
            gc.fillText(character.getName(), baseX - 15, baseY + 50);
        }
    }
    
    /**
     * 渲染建筑图标
     * @param x 建筑X坐标
     * @param y 建筑Y坐标
     * @param buildingType 建筑类型
     * @param buildingState 建筑状态
     * @param offsetX X轴偏移
     * @param offsetY Y轴偏移
     */
    private void renderBuildingIcon(int x, int y, BuildingEnum buildingType, Integer buildingState, int offsetX, int offsetY) {
        // 计算建筑位置
        double buildingX = x * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
        double buildingY = y * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
        
        // 根据建筑状态设置透明度
        double opacity = (buildingState != null && buildingState == 1) ? 0.5 : 0.8; // 建造中时半透明
        
        switch (buildingType) {
            case HOUSE:
                renderHouseIcon(buildingX, buildingY, opacity);
                break;
            case FARM:
                renderFarmIcon(buildingX, buildingY, opacity);
                break;
            case MINE:
                renderMineIcon(buildingX, buildingY, opacity);
                break;
            default:
                renderDefaultBuildingIcon(buildingX, buildingY, opacity);
                break;
        }
        
        // 如果建筑正在建造中，显示进度指示
        if (buildingState != null && buildingState == 1) {
            renderBuildingProgress(buildingX, buildingY);
        }
    }
    
    /**
     * 渲染房屋图标
     */
    private void renderHouseIcon(double x, double y, double opacity) {
        // 绘制房屋主体（矩形）
        gc.setFill(Color.SADDLEBROWN.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 12, y - 8, 24, 16);
        
        // 绘制房屋屋顶（三角形）
        gc.setFill(Color.DARKRED.deriveColor(0, 1, 1, opacity));
        double[] roofX = {x - 15, x, x + 15};
        double[] roofY = {y - 8, y - 18, y - 8};
        gc.fillPolygon(roofX, roofY, 3);
        
        // 绘制门（小矩形）
        gc.setFill(Color.DARKGRAY.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 3, y + 2, 6, 6);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x - 12, y - 8, 24, 16);
        gc.strokePolygon(roofX, roofY, 3);
    }
    
    /**
     * 渲染农场图标
     */
    private void renderFarmIcon(double x, double y, double opacity) {
        // 绘制农田背景
        gc.setFill(Color.SIENNA.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 15, y - 10, 30, 20);
        
        // 绘制农作物（小绿点表示作物）
        gc.setFill(Color.LIMEGREEN.deriveColor(0, 1, 1, opacity));
        for (int i = 0; i < 8; i++) {
            double cropX = x - 12 + (i % 4) * 6;
            double cropY = y - 6 + (i / 4) * 6;
            gc.fillOval(cropX, cropY, 3, 3);
        }
        
        // 绘制农具（简单的线条）
        gc.setStroke(Color.BROWN.deriveColor(0, 1, 1, opacity));
        gc.setLineWidth(2);
        gc.strokeLine(x + 8, y - 8, x + 12, y + 8);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x - 15, y - 10, 30, 20);
    }
    
    /**
     * 渲染矿场图标
     */
    private void renderMineIcon(double x, double y, double opacity) {
        // 绘制矿洞入口（深色矩形）
        gc.setFill(Color.DARKGRAY.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 12, y - 6, 24, 12);
        
        // 绘制矿洞（黑色椭圆）
        gc.setFill(Color.BLACK.deriveColor(0, 1, 1, opacity));
        gc.fillOval(x - 8, y - 3, 16, 6);
        
        // 绘制矿车轨道
        gc.setStroke(Color.BROWN.deriveColor(0, 1, 1, opacity));
        gc.setLineWidth(1);
        gc.strokeLine(x - 15, y + 8, x + 15, y + 8);
        gc.strokeLine(x - 15, y + 10, x + 15, y + 10);
        
        // 绘制矿石堆（小圆点）
        gc.setFill(Color.GOLD.deriveColor(0, 1, 1, opacity));
        gc.fillOval(x - 10, y + 4, 4, 4);
        gc.fillOval(x + 6, y + 5, 3, 3);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x - 12, y - 6, 24, 12);
    }
    
    /**
     * 渲染仓库图标
     */
    private void renderWarehouseIcon(double x, double y, double opacity) {
        // 绘制仓库主体（大矩形）
        gc.setFill(Color.LIGHTGRAY.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 15, y - 12, 30, 24);
        
        // 绘制仓库门
        gc.setFill(Color.DARKSLATEGRAY.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 8, y + 4, 16, 8);
        
        // 绘制货物箱子
        gc.setFill(Color.SANDYBROWN.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 10, y - 8, 6, 6);
        gc.fillRect(x + 4, y - 6, 6, 6);
        gc.fillRect(x - 2, y - 4, 6, 6);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x - 15, y - 12, 30, 24);
        gc.strokeRect(x - 10, y - 8, 6, 6);
        gc.strokeRect(x + 4, y - 6, 6, 6);
        gc.strokeRect(x - 2, y - 4, 6, 6);
    }
    
    /**
     * 渲染默认建筑图标
     */
    private void renderDefaultBuildingIcon(double x, double y, double opacity) {
        // 绘制默认建筑（简单矩形）
        gc.setFill(Color.GRAY.deriveColor(0, 1, 1, opacity));
        gc.fillRect(x - 10, y - 10, 20, 20);
        
        // 绘制问号
        gc.setFill(Color.WHITE.deriveColor(0, 1, 1, opacity));
        gc.setFont(javafx.scene.text.Font.font(16));
        gc.fillText("?", x - 5, y + 5);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeRect(x - 10, y - 10, 20, 20);
    }
    
    /**
     * 渲染建造进度指示
     */
    private void renderBuildingProgress(double x, double y) {
        // 绘制施工符号（斜线网格）
        gc.setStroke(Color.ORANGE.deriveColor(0, 1, 1, 0.6));
        gc.setLineWidth(2);
        for (int i = -20; i <= 20; i += 5) {
            gc.strokeLine(x + i - 15, y - 15, x + i + 15, y + 15);
        }
        
        // 绘制"施工中"文字
        gc.setFill(Color.RED);
        gc.setFont(javafx.scene.text.Font.font(8));
        gc.fillText("施工中", x - 12, y + 20);
    }
    
    /**
     * 渲染工作中的角色
     * @param character 角色对象
     * @param cellX 角色所在的格子X坐标
     * @param cellY 角色所在的格子Y坐标
     * @param offsetX X轴偏移
     * @param offsetY Y轴偏移
     * @param gameTime 游戏时间（用于动画）
     * @param currentTask 当前任务
     */
    private void renderWorkingCharacter(com.zuo.town.core.character.ICharacter character,
                                      int cellX, int cellY,
                                      int offsetX, int offsetY,
                                      GameTime gameTime,
                                      ITask currentTask) {
        // 计算基本渲染位置
        double baseX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
        double baseY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
        
        // 获取建筑工作任务
        if (currentTask instanceof com.zuo.town.core.character.impl.BuildingWorkTask) {
            com.zuo.town.core.character.impl.BuildingWorkTask workTask = 
                (com.zuo.town.core.character.impl.BuildingWorkTask) currentTask;
            IBuilding building = workTask.getBuilding();
            BuildingEnum buildingType = building.getBuildingType();

            // 根据建筑类型渲染不同的工作动画
            if (BuildingEnum.HOUSE.equals(buildingType)) {
                renderSleepingCharacter(baseX, baseY, gameTime);
            } else if (BuildingEnum.MINE.equals(buildingType)) {
                renderMiningCharacter(baseX, baseY, gameTime);
            } else if (BuildingEnum.FARM.equals(buildingType)) {
                renderFarmingCharacter(baseX, baseY, gameTime);
            } else {
                renderGenericWorkCharacter(baseX, baseY, gameTime);
            }
        } else {
            // 默认工作状态
            renderGenericWorkCharacter(baseX, baseY, gameTime);
        }
        
        // 显示角色名称
        if (character.getName() != null && !character.getName().isEmpty()) {
            gc.setFill(Color.DARKBLUE);
            gc.setFont(javafx.scene.text.Font.font(8));
            gc.fillText(character.getName(), baseX - 15, baseY + 50);
        }
    }
    
    /**
     * 渲染睡觉的角色（ZZZ效果）
     */
    private void renderSleepingCharacter(double x, double y, GameTime gameTime) {
        // 绘制躺着的角色（椭圆形）
        gc.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 15, y - 5, 30, 10);
        
        // 绘制边框
        gc.setStroke(Color.DARKBLUE);
        gc.setLineWidth(2);
        gc.strokeOval(x - 15, y - 5, 30, 10);
        
        // 绘制ZZZ动画效果
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double animationPhase = (timeMillis % 2000) / 2000.0; // 2秒周期
        
        gc.setFill(Color.PURPLE.deriveColor(0, 1, 1, 0.7 + 0.3 * Math.sin(animationPhase * Math.PI * 2)));
        gc.setFont(javafx.scene.text.Font.font(12));
        gc.fillText("Z", x - 8, y - 15);
        gc.fillText("Z", x - 3, y - 20);
        gc.fillText("Z", x + 2, y - 25);
        
        // 显示状态文字
        gc.setFill(Color.DARKGREEN);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("休息中...", x - 20, y + 20);
    }
    
    /**
     * 渲染采矿的角色（稿子动画）
     */
    private void renderMiningCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体
        gc.setFill(Color.ORANGE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 计算稿子动画
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double animationCycle = (timeMillis % 800) / 800.0; // 0.8秒一个周期
        
        double pickaxeAngle;
        if (animationCycle < 0.4) {
            // 上举阶段
            pickaxeAngle = -30 + (60 * animationCycle / 0.4);
        } else {
            // 下挖阶段
            pickaxeAngle = 30 - (60 * (animationCycle - 0.4) / 0.4);
        }
        
        double pickaxeAngleRad = Math.toRadians(pickaxeAngle);
        double pickaxeLength = 20;
        
        // 绘制稿子柄
        double handleEndX = x + pickaxeLength * Math.cos(pickaxeAngleRad);
        double handleEndY = y + pickaxeLength * Math.sin(pickaxeAngleRad);
        
        gc.setStroke(Color.BROWN);
        gc.setLineWidth(3);
        gc.strokeLine(x, y, handleEndX, handleEndY);
        
        // 绘制稿子头
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(handleEndX - 2, handleEndY - 6, 8, 4);
        
        // 绘制边框
        gc.setStroke(Color.DARKORANGE);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.SADDLEBROWN);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("采矿中...", x - 20, y + 25);
    }
    
    /**
     * 渲染农业生产的角色（玉米图标）
     */
    private void renderFarmingCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体
        gc.setFill(Color.LIGHTGREEN.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 绘制农具（锄头）
        gc.setStroke(Color.BROWN);
        gc.setLineWidth(3);
        gc.strokeLine(x - 12, y + 5, x - 5, y - 2);
        
        // 绘制锄头头部
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x - 8, y - 4, 6, 3);
        
        // 绘制玉米图标（动画效果）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double bounce = Math.sin((timeMillis % 1000) / 1000.0 * Math.PI * 2) * 2;
        
        // 绘制玉米
        gc.setFill(Color.GOLD);
        gc.fillOval(x + 8, y - 10 + bounce, 6, 12);
        
        // 绘制玉米叶子
        gc.setFill(Color.GREEN);
        gc.fillOval(x + 6, y - 12 + bounce, 3, 6);
        gc.fillOval(x + 11, y - 12 + bounce, 3, 6);
        
        // 绘制边框
        gc.setStroke(Color.DARKGREEN);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKGREEN);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("耕作中...", x - 20, y + 25);
    }
    
    /**
     * 渲染仓储管理的角色
     */
    private void renderWarehouseWorkCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体
        gc.setFill(Color.KHAKI.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 绘制手中的货物箱子
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double lift = Math.sin((timeMillis % 1500) / 1500.0 * Math.PI * 2) * 3;
        
        gc.setFill(Color.SANDYBROWN);
        gc.fillRect(x - 5, y - 15 + lift, 8, 6);
        
        // 绘制箱子边框
        gc.setStroke(Color.SADDLEBROWN);
        gc.setLineWidth(1);
        gc.strokeRect(x - 5, y - 15 + lift, 8, 6);
        
        // 绘制角色边框
        gc.setStroke(Color.DARKGOLDENROD);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.SADDLEBROWN);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("整理中...", x - 20, y + 25);
    }
    
    /**
     * 渲染通用工作角色
     */
    private void renderGenericWorkCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体
        gc.setFill(Color.MEDIUMPURPLE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 绘制工作符号（齿轮动画）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double rotation = (timeMillis % 2000) / 2000.0 * 360;
        
        gc.save();
        gc.translate(x, y - 15);
        gc.rotate(rotation);
        
        // 绘制齿轮
        gc.setFill(Color.GRAY.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(-4, -4, 8, 8);
        
        // 绘制齿轮齿
        for (int i = 0; i < 8; i++) {
            double angle = i * 45;
            double radians = Math.toRadians(angle);
            double tipX = 6 * Math.cos(radians);
            double tipY = 6 * Math.sin(radians);
            gc.fillRect(tipX - 1, tipY - 1, 2, 2);
        }
        
        gc.restore();
        
        // 绘制边框
        gc.setStroke(Color.DARKMAGENTA);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKMAGENTA);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("工作中...", x - 20, y + 25);
    }
    
    /**
     * 渲染收集资源中的角色
     * @param character 角色对象
     * @param cellX 角色所在的格子X坐标
     * @param cellY 角色所在的格子Y坐标
     * @param offsetX X轴偏移
     * @param offsetY Y轴偏移
     * @param gameTime 游戏时间（用于动画）
     * @param currentTask 当前收集资源任务
     */
    private void renderResourceCollectingCharacter(com.zuo.town.core.character.ICharacter character,
                                                  int cellX, int cellY,
                                                  int offsetX, int offsetY,
                                                  GameTime gameTime,
                                                  ITask currentTask) {
        // 计算基本渲染位置
        double baseX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
        double baseY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
        
        // 获取收集资源任务
        if (currentTask instanceof com.zuo.town.core.character.impl.ExploitResourceTask) {
            com.zuo.town.core.character.impl.ExploitResourceTask resourceTask = 
                (com.zuo.town.core.character.impl.ExploitResourceTask) currentTask;
            
            // 获取资源类型（通过反射获取私有字段）
            com.zuo.town.core.resource.IResource.IResourceEnum resourceType = getResourceTypeFromTask(resourceTask);
            
            // 根据资源类型渲染不同动画
            if (resourceType != null) {
                switch (resourceType) {
                    case WOOD:
                        renderWoodCollectingCharacter(baseX, baseY, gameTime);
                        break;
                    case STONE:
                        renderStoneCollectingCharacter(baseX, baseY, gameTime);
                        break;
                    case WATER:
                        renderWaterCollectingCharacter(baseX, baseY, gameTime);
                        break;
                    case FOOD:
                        renderFoodCollectingCharacter(baseX, baseY, gameTime);
                        break;
                    default:
                        renderGenericResourceCollectingCharacter(baseX, baseY, gameTime);
                        break;
                }
            } else {
                // 无法确定资源类型，使用通用动画
                renderGenericResourceCollectingCharacter(baseX, baseY, gameTime);
            }
        } else {
            // 不是资源收集任务，使用通用动画
            renderGenericResourceCollectingCharacter(baseX, baseY, gameTime);
        }
        
        // 显示角色名称
        if (character.getName() != null && !character.getName().isEmpty()) {
            gc.setFill(Color.DARKBLUE);
            gc.setFont(javafx.scene.text.Font.font(8));
            gc.fillText(character.getName(), baseX - 15, baseY + 50);
        }
    }
    
    /**
     * 通过反射获取ExploitResourceTask中的资源类型
     */
    private com.zuo.town.core.resource.IResource.IResourceEnum getResourceTypeFromTask(
            com.zuo.town.core.character.impl.ExploitResourceTask task) {
        try {
            // 使用反射获取私有字段resourceType
            java.lang.reflect.Field resourceTypeField = task.getClass().getDeclaredField("resourceType");
            resourceTypeField.setAccessible(true);
            return (com.zuo.town.core.resource.IResource.IResourceEnum) resourceTypeField.get(task);
        } catch (Exception e) {
            // 反射失败，返回null
            return null;
        }
    }
    
    /**
     * 渲染收集木头的角色（斧子动画）
     */
    private void renderWoodCollectingCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体（棕色）
        gc.setFill(Color.FORESTGREEN.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 计算斧子动画（左右摇摆）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double animationCycle = (timeMillis % 1000) / 1000.0; // 1秒一个周期
        
        double axeAngle;
        if (animationCycle < 0.5) {
            // 左挥阶段（0-0.5）：从-30度到+30度
            axeAngle = -30 + (60 * animationCycle / 0.5);
        } else {
            // 右挥阶段（0.5-1.0）：从+30度到-30度
            axeAngle = 30 - (60 * (animationCycle - 0.5) / 0.5);
        }
        
        double axeAngleRad = Math.toRadians(axeAngle);
        double axeLength = 18;
        
        // 绘制斧子柄
        double axeEndX = x + axeLength * Math.cos(axeAngleRad);
        double axeEndY = y + axeLength * Math.sin(axeAngleRad);
        
        gc.setStroke(Color.SADDLEBROWN);
        gc.setLineWidth(3);
        gc.strokeLine(x, y, axeEndX, axeEndY);
        
        // 绘制斧头
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(axeEndX - 3, axeEndY - 6, 6, 8);
        
        // 绘制木屑片动画（飞散效果）
        if (animationCycle < 0.2) { // 只在砥击的瞬间显示
            for (int i = 0; i < 4; i++) {
                double chipX = x + (Math.random() - 0.5) * 20;
                double chipY = y + (Math.random() - 0.5) * 15;
                gc.setFill(Color.BURLYWOOD.deriveColor(0, 1, 1, 0.8));
                gc.fillOval(chipX - 1, chipY - 1, 2, 2);
            }
        }
        
        // 绘制树木图标（右上角）
        gc.setFill(Color.DARKGREEN);
        gc.fillOval(x + 8, y - 12, 8, 8); // 树冠
        gc.setFill(Color.SADDLEBROWN);
        gc.fillRect(x + 10, y - 4, 4, 6); // 树干
        
        // 绘制边框
        gc.setStroke(Color.DARKGREEN);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKGREEN);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("砥树中...", x - 20, y + 25);
    }
    
    /**
     * 渲染收集石头的角色（稿子动画）
     */
    private void renderStoneCollectingCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体（灰色）
        gc.setFill(Color.DARKGRAY.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 计算稿子动画（上下敲击）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double animationCycle = (timeMillis % 800) / 800.0; // 0.8秒一个周期
        
        double pickaxeAngle;
        if (animationCycle < 0.3) {
            // 上举阶段（0-0.3）：从-45度到+10度
            pickaxeAngle = -45 + (55 * animationCycle / 0.3);
        } else if (animationCycle < 0.5) {
            // 下砸阶段（0.3-0.5）：从+10度到-35度
            pickaxeAngle = 10 - (45 * (animationCycle - 0.3) / 0.2);
        } else {
            // 恢复阶段（0.5-1.0）：从-35度到-45度
            pickaxeAngle = -35 - (10 * (animationCycle - 0.5) / 0.5);
        }
        
        double pickaxeAngleRad = Math.toRadians(pickaxeAngle);
        double pickaxeLength = 20;
        
        // 绘制稿子柄
        double pickaxeEndX = x + pickaxeLength * Math.cos(pickaxeAngleRad);
        double pickaxeEndY = y + pickaxeLength * Math.sin(pickaxeAngleRad);
        
        gc.setStroke(Color.BROWN);
        gc.setLineWidth(3);
        gc.strokeLine(x, y, pickaxeEndX, pickaxeEndY);
        
        // 绘制稿子头
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(pickaxeEndX - 2, pickaxeEndY - 6, 8, 4);
        
        // 绘制石块碎片动画
        if (animationCycle < 0.15) { // 只在敲击的瞬间显示
            for (int i = 0; i < 5; i++) {
                double rockX = x + (Math.random() - 0.5) * 15;
                double rockY = y + 10 + (Math.random() * 8);
                gc.setFill(Color.GRAY.deriveColor(0, 1, 1, 0.9));
                gc.fillOval(rockX - 1, rockY - 1, 3, 3);
            }
        }
        
        // 绘制石头图标（右上角）
        gc.setFill(Color.GRAY);
        gc.fillOval(x + 8, y - 12, 8, 8);
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(1);
        gc.strokeOval(x + 8, y - 12, 8, 8);
        
        // 绘制边框
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKGRAY);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("采石中...", x - 20, y + 25);
    }
    
    /**
     * 渲染收集水的角色（水桶动画）
     */
    private void renderWaterCollectingCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体（蓝色）
        gc.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 计算水桶动画（上下晃动）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double wave = Math.sin((timeMillis % 1500) / 1500.0 * Math.PI * 2) * 3;
        
        // 绘制水桶（右侧）
        double bucketX = x + 12;
        double bucketY = y + wave;
        
        // 水桶主体
        gc.setFill(Color.BROWN);
        gc.fillRect(bucketX - 3, bucketY - 2, 6, 8);
        
        // 水桶把手
        gc.setStroke(Color.BROWN);
        gc.setLineWidth(1);
        gc.strokeLine(bucketX - 3, bucketY + 1, bucketX - 6, bucketY - 1);
        
        // 水液效果
        gc.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.7));
        gc.fillRect(bucketX - 2, bucketY - 1, 4, 5);
        
        // 绘制水滴动画
        double dropPhase = (timeMillis % 800) / 800.0;
        if (dropPhase < 0.5) {
            double dropY = bucketY + 6 + (dropPhase * 10);
            gc.setFill(Color.BLUE.deriveColor(0, 1, 1, 0.8));
            gc.fillOval(bucketX - 1, dropY - 1, 2, 2);
        }
        
        // 绘制水源图标（左上角）
        gc.setFill(Color.LIGHTBLUE);
        gc.fillOval(x - 12, y - 12, 6, 6);
        gc.fillOval(x - 10, y - 10, 4, 4);
        gc.fillOval(x - 8, y - 8, 2, 2);
        
        // 绘制边框
        gc.setStroke(Color.DARKBLUE);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKBLUE);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("取水中...", x - 20, y + 25);
    }
    
    /**
     * 渲染收集食物的角色（采摘动画）
     */
    private void renderFoodCollectingCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体（绿色）
        gc.setFill(Color.LIGHTGREEN.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 计算采摘动画（手臂伸缩）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double pickingCycle = (timeMillis % 1200) / 1200.0; // 1.2秒一个周期
        
        double armExtension = Math.sin(pickingCycle * Math.PI * 2) * 5;
        
        // 绘制手臂（伸向果实）
        gc.setStroke(Color.PEACHPUFF);
        gc.setLineWidth(2);
        gc.strokeLine(x, y, x + 10 + armExtension, y - 8);
        
        // 绘制手部
        gc.setFill(Color.PEACHPUFF);
        gc.fillOval(x + 8 + armExtension, y - 10, 4, 4);
        
        // 绘制果实动画（摇摆）
        double fruitBounce = Math.sin((timeMillis % 600) / 600.0 * Math.PI * 2) * 2;
        
        // 苹果图标（右上角）
        gc.setFill(Color.RED);
        gc.fillOval(x + 8, y - 15 + fruitBounce, 6, 6);
        
        // 苹果叶子
        gc.setFill(Color.GREEN);
        gc.fillOval(x + 11, y - 16 + fruitBounce, 2, 3);
        
        // 绘制采摘的果实（在手中）
        if (pickingCycle > 0.7) { // 采摘动作后显示
            gc.setFill(Color.ORANGE);
            gc.fillOval(x + 6 + armExtension, y - 12, 3, 3);
        }
        
        // 绘制边框
        gc.setStroke(Color.DARKGREEN);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKORANGE);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("采摘中...", x - 20, y + 25);
    }
    
    /**
     * 渲染通用资源收集角色
     */
    private void renderGenericResourceCollectingCharacter(double x, double y, GameTime gameTime) {
        // 绘制角色主体（紫色）
        gc.setFill(Color.MEDIUMPURPLE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);
        
        // 绘制收集工具（旋转的团案）
        long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
        double rotation = (timeMillis % 2000) / 2000.0 * 360;
        
        gc.save();
        gc.translate(x, y - 12);
        gc.rotate(rotation);
        
        // 绘制收集符号
        gc.setFill(Color.GOLD.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(-3, -3, 6, 6);
        
        // 绘制射线
        for (int i = 0; i < 6; i++) {
            double angle = i * 60;
            double radians = Math.toRadians(angle);
            double lineX = 5 * Math.cos(radians);
            double lineY = 5 * Math.sin(radians);
            gc.strokeLine(0, 0, lineX, lineY);
        }
        
        gc.restore();
        
        // 绘制边框
        gc.setStroke(Color.DARKMAGENTA);
        gc.setLineWidth(2);
        gc.strokeOval(x - 8, y - 8, 16, 16);
        
        // 显示状态文字
        gc.setFill(Color.DARKMAGENTA);
        gc.setFont(javafx.scene.text.Font.font(10));
        gc.fillText("收集中...", x - 20, y + 25);
    }
}
