package com.zuo.town.ui.controller;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.cmd.CreateBuildingCmd;
import com.zuo.town.core.building.executor.CreateBuildingExecutor;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.cmd.CreateCharacterCmd;
import com.zuo.town.core.character.executor.CreateCharacterExecutor;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.cmd.ChangeTerrainCmd;
import com.zuo.town.core.map.executor.ChangeTerrainExecutor;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.ui.component.CharacterInfoDialog;
import com.zuo.town.ui.component.CellDetailPanel;
import com.zuo.town.ui.model.RenderLayer;
import com.zuo.town.ui.renderer.MapRenderer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 地图视图控制器
 * 管理JavaFX地图界面和用户交互
 */
public class MapViewController {
    
    private Stage primaryStage;
    private Canvas mapCanvas;
    private MapRenderer mapRenderer;
    private GameManager gameManager;
    private Timer refreshTimer;
    private CellDetailPanel cellDetailPanel; // 详细信息面板
    
    // UI控件
    private CheckBox terrainCheckBox;
    private CheckBox buildingCheckBox;
    private CheckBox characterCheckBox;
    private CheckBox coordinatesCheckBox;
    private CheckBox resourceCountCheckBox;
    private CheckBox placeholdersCheckBox; // 占位符显示控制
    private Label statusLabel;
    
    // 拖动相关
    private boolean isDragging = false;
    private double lastMouseX = 0;
    private double lastMouseY = 0;
    
    // UI缩放相关
    private double uiScale = 1.0;
    private static final double MIN_UI_SCALE = 0.7; // 更大的缩放范围
    private static final double MAX_UI_SCALE = 2.0;
    private VBox rootContainer; // 根容器用于缩放
    
    // 全屏相关
    private boolean isFullScreen = false;
    
    // 右键菜单相关
    private ContextMenu contextMenu;
    private int selectedCellX = -1;
    private int selectedCellY = -1;
    
    // 角色信息弹框管理
    private java.util.Map<Integer, CharacterInfoDialog> characterDialogs = new java.util.HashMap<>();
    
    public MapViewController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.mapCanvas = new Canvas();
        this.mapRenderer = new MapRenderer(mapCanvas);
    }
    
    /**
     * 初始化UI界面
     */
    public void initialize() {
        rootContainer = new VBox(10);
        rootContainer.setPadding(new Insets(10));
        
        // 创建控制面板
        HBox controlPanel = createControlPanel();
        
        // 创建主要内容区域（地图 + 详细信息）
        HBox mainContent = new HBox(10);
        
        // 创建地图滚动面板
        ScrollPane mapScrollPane = new ScrollPane();
        mapScrollPane.setContent(mapCanvas);
        mapScrollPane.setFitToWidth(false);
        mapScrollPane.setFitToHeight(false);
        mapScrollPane.setPrefSize(800, 600);
        
        // 创建详细信息面板
        cellDetailPanel = new CellDetailPanel();
        
        // 初始化右键菜单
        initializeContextMenu();
        
        // 添加交互事件
        setupMapInteractions();
        setupUIScaling(rootContainer, mapScrollPane); // 设置UI缩放
        
        // 初始化UI缩放
        applyUIScale();
        
        mainContent.getChildren().addAll(mapScrollPane, cellDetailPanel);
        
        // 状态标签
        statusLabel = new Label("游戏未启动");
        
        // 创建建筑图例面板
        HBox buildingLegendPanel = createBuildingLegendPanel();
        
        rootContainer.getChildren().addAll(controlPanel, mainContent, statusLabel, buildingLegendPanel);
        
        Scene scene = new Scene(rootContainer, 1200, 750); // 增加窗口宽度以适应详细信息面板
        
        // 设置全屏快捷键 (F11)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.F11) {
                toggleFullScreen();
                event.consume();
            }
            // ESC退出全屏
            else if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE && isFullScreen) {
                toggleFullScreen();
                event.consume();
            }
        });
        
        primaryStage.setTitle("Town Map Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // 设置窗口关闭事件
        primaryStage.setOnCloseRequest(e -> {
            if (refreshTimer != null) {
                refreshTimer.cancel();
            }
            // 关闭所有角色信息弹框
            closeAllCharacterDialogs();
        });
    }
    
    /**
     * 设置地图交互事件
     */
    private void setupMapInteractions() {
        // 鼠标点击事件 - 显示详细信息或右键菜单
        mapCanvas.setOnMouseClicked(event -> {
            if (!isDragging) { // 只有在非拖动状态下才响应点击
                int[] coords = mapRenderer.getMapCoordinateFromPixel(event.getX(), event.getY());
                if (coords != null && gameManager != null) {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        // 左键点击 - 检查是否点击了角色
                        ICharacter clickedCharacter = getCharacterAtPosition(coords[0], coords[1]);
                        if (clickedCharacter != null) {
                            // 点击了角色，显示角色信息弹框
                            showCharacterInfoDialog(clickedCharacter);
                        } else {
                            // 点击了地块，显示地块详细信息
                            IGameCell cell = gameManager.getGameMap().getGameCell(coords[0], coords[1]);
                            cellDetailPanel.showCellDetail(cell, coords[0], coords[1]);
                        }
                    } else if (event.getButton() == MouseButton.SECONDARY) {
                        // 右键点击 - 显示上下文菜单
                        selectedCellX = coords[0];
                        selectedCellY = coords[1];
                        showContextMenu(event.getX(), event.getY());
                    }
                }
            }
        });
        
        // 鼠标按下事件 - 开始拖动
        mapCanvas.setOnMousePressed(event -> {
            lastMouseX = event.getX();
            lastMouseY = event.getY();
            isDragging = false;
            mapCanvas.setCursor(javafx.scene.Cursor.CLOSED_HAND);
        });
        
        // 鼠标拖动事件 - 平移地图（优化）
        mapCanvas.setOnMouseDragged(event -> {
            double deltaX = event.getX() - lastMouseX;
            double deltaY = event.getY() - lastMouseY;
            
            // 降低拖动阈值，提高灵敏度
            if (Math.abs(deltaX) > 1 || Math.abs(deltaY) > 1) {
                isDragging = true;
                mapRenderer.translate(deltaX, deltaY);
                mapRenderer.render();
                
                // 更新鼠标位置
                lastMouseX = event.getX();
                lastMouseY = event.getY();
            }
        });
        
        // 鼠标释放事件
        mapCanvas.setOnMouseReleased(event -> {
            mapCanvas.setCursor(javafx.scene.Cursor.OPEN_HAND);
            // 延迟重置拖动状态，防止立即触发点击
            Platform.runLater(() -> {
                try {
                    Thread.sleep(50); // 延迟50毫秒
                    isDragging = false;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        });
        
        // 鼠标滚轮事件 - 只在地图区域缩放地图
        mapCanvas.setOnScroll(event -> {
            double zoomFactor = event.getDeltaY() > 0 ? 1.1 : 0.9;
            mapRenderer.zoomAt(event.getX(), event.getY(), zoomFactor);
            mapRenderer.render();
            
            // 更新状态标签显示缩放级别
            updateZoomInfo();
            event.consume(); // 防止事件冒泡
        });
        
        // 设置鼠标样式
        mapCanvas.setOnMouseEntered(e -> mapCanvas.setCursor(javafx.scene.Cursor.OPEN_HAND));
        mapCanvas.setOnMouseExited(e -> mapCanvas.setCursor(javafx.scene.Cursor.DEFAULT));
    }
    
    /**
     * 创建控制面板
     */
    private HBox createControlPanel() {
        HBox controlPanel = new HBox(15);
        controlPanel.setPadding(new Insets(5));
        
        // 图层控制复选框
        Label layerLabel = new Label("显示图层:");
        
        terrainCheckBox = new CheckBox("地形");
        terrainCheckBox.setSelected(true);
        terrainCheckBox.setOnAction(e -> updateRenderLayers());
        
        buildingCheckBox = new CheckBox("建筑");
        buildingCheckBox.setSelected(true);
        buildingCheckBox.setOnAction(e -> updateRenderLayers());
        
        characterCheckBox = new CheckBox("人物");
        characterCheckBox.setSelected(true);
        characterCheckBox.setOnAction(e -> updateRenderLayers());
        
        // 新增的显示选项
        coordinatesCheckBox = new CheckBox("坐标系");
        coordinatesCheckBox.setSelected(true); // 默认开启坐标系
        coordinatesCheckBox.setOnAction(e -> updateDisplayOptions());
        
        resourceCountCheckBox = new CheckBox("资源数量");
        resourceCountCheckBox.setSelected(false);
        resourceCountCheckBox.setOnAction(e -> updateDisplayOptions());
        
        placeholdersCheckBox = new CheckBox("显示占位符");
        placeholdersCheckBox.setSelected(false); // 默认关闭占位符显示
        placeholdersCheckBox.setOnAction(e -> updateDisplayOptions());
        
        // 全屏控制按钮
        javafx.scene.control.Button fullScreenBtn = new javafx.scene.control.Button("全屏");
        fullScreenBtn.setOnAction(e -> toggleFullScreen());
        
        controlPanel.getChildren().addAll(
            layerLabel, terrainCheckBox, buildingCheckBox, characterCheckBox,
            new Label("|"), // 分隔符
            coordinatesCheckBox, resourceCountCheckBox, placeholdersCheckBox,
            new Label("|"), // 分隔符
            fullScreenBtn
        );
        
        return controlPanel;
    }
    
    /**
     * 创建建筑图例面板
     */
    private HBox createBuildingLegendPanel() {
        HBox legendPanel = new HBox(20);
        legendPanel.setPadding(new Insets(10, 5, 5, 5));
        legendPanel.setAlignment(Pos.CENTER_LEFT);
        legendPanel.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 5;");
        
        Label legendTitle = new Label("建筑图例:");
        legendTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        // 房屋图例
        HBox houseItem = createBuildingLegendItem("房屋", "#8B4513", "#DC143C");
        
        // 农场图例
        HBox farmItem = createBuildingLegendItem("农场", "#A0522D", "#32CD32");
        
        // 矿场图例
        HBox mineItem = createBuildingLegendItem("矿场", "#696969", "#FFD700");
        
        // 仓库图例
        HBox warehouseItem = createBuildingLegendItem("仓库", "#D3D3D3", "#DEB887");
        
        legendPanel.getChildren().addAll(legendTitle, houseItem, farmItem, mineItem, warehouseItem);
        
        return legendPanel;
    }
    
    /**
     * 创建单个建筑图例项
     * @param name 建筑名称
     * @param primaryColor 主色
     * @param secondaryColor 辅助色
     */
    private HBox createBuildingLegendItem(String name, String primaryColor, String secondaryColor) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER_LEFT);
        
        // 创建建筑图标（简化版）
        Canvas iconCanvas = new Canvas(24, 24);
        GraphicsContext gc = iconCanvas.getGraphicsContext2D();
        
        // 清空背景
        gc.clearRect(0, 0, 24, 24);
        
        // 根据建筑类型绘制不同图标
        if ("房屋".equals(name)) {
            drawHouseIcon(gc, primaryColor, secondaryColor);
        } else if ("农场".equals(name)) {
            drawFarmIcon(gc, primaryColor, secondaryColor);
        } else if ("矿场".equals(name)) {
            drawMineIcon(gc, primaryColor, secondaryColor);
        } else if ("仓库".equals(name)) {
            drawWarehouseIcon(gc, primaryColor, secondaryColor);
        }
        
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 11px;");
        
        item.getChildren().addAll(iconCanvas, nameLabel);
        
        return item;
    }
    
    /**
     * 绘制房屋图标
     */
    private void drawHouseIcon(GraphicsContext gc, String primaryColor, String secondaryColor) {
        // 绘制房屋主体
        gc.setFill(Color.web(primaryColor));
        gc.fillRect(6, 12, 12, 8);
        
        // 绘制屋顶
        gc.setFill(Color.web(secondaryColor));
        double[] roofX = {4, 12, 20};
        double[] roofY = {12, 4, 12};
        gc.fillPolygon(roofX, roofY, 3);
        
        // 绘制门
        gc.setFill(Color.DARKBLUE);
        gc.fillRect(10, 16, 4, 4);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.5);
        gc.strokeRect(6, 12, 12, 8);
        gc.strokePolygon(roofX, roofY, 3);
    }
    
    /**
     * 绘制农场图标
     */
    private void drawFarmIcon(GraphicsContext gc, String primaryColor, String secondaryColor) {
        // 绘制农田背景
        gc.setFill(Color.web(primaryColor));
        gc.fillRect(4, 8, 16, 12);
        
        // 绘制作物点
        gc.setFill(Color.web(secondaryColor));
        for (int i = 0; i < 6; i++) {
            double cropX = 6 + (i % 3) * 4;
            double cropY = 10 + (i / 3) * 4;
            gc.fillOval(cropX, cropY, 2, 2);
        }
        
        // 绘制农具
        gc.setStroke(Color.web(primaryColor));
        gc.setLineWidth(1);
        gc.strokeLine(18, 6, 20, 18);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.5);
        gc.strokeRect(4, 8, 16, 12);
    }
    
    /**
     * 绘制矿场图标
     */
    private void drawMineIcon(GraphicsContext gc, String primaryColor, String secondaryColor) {
        // 绘制矿洞入口
        gc.setFill(Color.web(primaryColor));
        gc.fillRect(6, 10, 12, 6);
        
        // 绘制矿洞
        gc.setFill(Color.BLACK);
        gc.fillOval(8, 11, 8, 4);
        
        // 绘制矿车轨道
        gc.setStroke(Color.web(primaryColor));
        gc.setLineWidth(0.5);
        gc.strokeLine(4, 18, 20, 18);
        gc.strokeLine(4, 19, 20, 19);
        
        // 绘制矿石
        gc.setFill(Color.web(secondaryColor));
        gc.fillOval(5, 16, 2, 2);
        gc.fillOval(17, 15, 2, 2);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.5);
        gc.strokeRect(6, 10, 12, 6);
    }
    
    /**
     * 绘制仓库图标
     */
    private void drawWarehouseIcon(GraphicsContext gc, String primaryColor, String secondaryColor) {
        // 绘制仓库主体
        gc.setFill(Color.web(primaryColor));
        gc.fillRect(4, 6, 16, 14);
        
        // 绘制仓库门
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(8, 14, 8, 6);
        
        // 绘制货物箱子
        gc.setFill(Color.web(secondaryColor));
        gc.fillRect(6, 8, 3, 3);
        gc.fillRect(12, 9, 3, 3);
        gc.fillRect(16, 8, 3, 3);
        
        // 绘制边框
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.5);
        gc.strokeRect(4, 6, 16, 14);
        gc.strokeRect(6, 8, 3, 3);
        gc.strokeRect(12, 9, 3, 3);
        gc.strokeRect(16, 8, 3, 3);
    }
    
    /**
     * 更新渲染层设置
     */
    private void updateRenderLayers() {
        Set<RenderLayer> enabledLayers = EnumSet.noneOf(RenderLayer.class);
        
        if (terrainCheckBox.isSelected()) {
            enabledLayers.add(RenderLayer.TERRAIN);
        }
        if (buildingCheckBox.isSelected()) {
            enabledLayers.add(RenderLayer.BUILDING);
        }
        if (characterCheckBox.isSelected()) {
            enabledLayers.add(RenderLayer.CHARACTER);
        }
        
        mapRenderer.setEnabledLayers(enabledLayers);
        mapRenderer.render();
    }
    
    /**
     * 更新显示选项设置
     */
    private void updateDisplayOptions() {
        mapRenderer.setShowCoordinates(coordinatesCheckBox.isSelected());
        mapRenderer.setShowResourceCount(resourceCountCheckBox.isSelected());
        mapRenderer.render();
    }
    
    /**
     * 设置游戏管理器
     */
    public void setGameManager(GameManager gameManager) {
        this.gameManager = gameManager;
        
        if (gameManager != null) {
            // 设置地图
            GameMap gameMap = gameManager.getGameMap();
            mapRenderer.setGameMap(gameMap);
            
            // 应用初始显示选项设置
            updateDisplayOptions();
            updateRenderLayers();
            
            // 初始渲染
            mapRenderer.render();
            
            // 启动定时刷新
            startRefreshTimer();
            
            statusLabel.setText("游戏已启动 - 地图大小: " + gameMap.getWidth() + "x" + gameMap.getHeight());
        }
    }
    
    /**
     * 启动定时刷新
     */
    private void startRefreshTimer() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
        }
        
        refreshTimer = new Timer("MapRefreshTimer", true);
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    if (gameManager != null) {
                        // 更新状态标签
                        updateStatusLabel();
                        
                        // 重新渲染地图
                        mapRenderer.render();
                    }
                });
            }
        }, 1000, 1000); // 每秒刷新一次
    }
    
    /**
     * 更新状态标签
     */
    private void updateStatusLabel() {
        if (gameManager != null && gameManager.getGameTime() != null) {
            String timeInfo = String.format("游戏时间: %d年%d日%d时%d分 (%s) | 地图缩放: %.1fx | UI缩放: %.1fx", 
                gameManager.getGameTime().getYear(),
                gameManager.getGameTime().getDay(),
                gameManager.getGameTime().getHour(),
                gameManager.getGameTime().getMinute(),
                gameManager.getGameTime().getState() == 1 ? "白天" : "夜晚",
                mapRenderer.getZoomLevel(),
                uiScale
            );
            statusLabel.setText(timeInfo);
        }
    }
    
    /**
     * 更新缩放信息
     */
    private void updateZoomInfo() {
        updateStatusLabel();
    }
    
    /**
     * 设置UI缩放功能
     */
    private void setupUIScaling(VBox rootContainer, ScrollPane mapScrollPane) {
        // 为非地图区域设置滚轮事件（UI缩放）
        rootContainer.setOnScroll(event -> {
            // 检查是否在地图区域
            if (!isInMapArea(event.getSource(), event.getX(), event.getY(), mapScrollPane)) {
                double scaleFactor = event.getDeltaY() > 0 ? 1.05 : 0.95;
                double newScale = Math.max(MIN_UI_SCALE, Math.min(MAX_UI_SCALE, uiScale * scaleFactor));
                
                if (newScale != uiScale) {
                    uiScale = newScale;
                    applyUIScale();
                    updateUIScaleInfo();
                }
                event.consume();
            }
        });
        
        // 为详细信息面板设置滚轮事件
        cellDetailPanel.setOnScroll(event -> {
            double scaleFactor = event.getDeltaY() > 0 ? 1.05 : 0.95;
            double newScale = Math.max(MIN_UI_SCALE, Math.min(MAX_UI_SCALE, uiScale * scaleFactor));
            
            if (newScale != uiScale) {
                uiScale = newScale;
                applyUIScale();
                updateUIScaleInfo();
            }
            event.consume();
        });
    }
    
    /**
     * 应用UI缩放（使用CSS字体缩放方式）
     */
    private void applyUIScale() {
        // 计算字体大小
        double baseFontSize = 12; // 基础字体大小
        double scaledFontSize = baseFontSize * uiScale;
        
        // 为根容器设置字体缩放样式
        String fontStyle = String.format("-fx-font-size: %.1fpx;", scaledFontSize);
        rootContainer.setStyle(fontStyle);
        
        // 单独为详细信息面板设置样式
        updateDetailPanelScale();
    }
    
    /**
     * 检查鼠标是否在地图区域
     */
    private boolean isInMapArea(Object source, double x, double y, ScrollPane mapScrollPane) {
        // 简化判断：如果事件源是地图或地图滚动面板，则认为在地图区域
        return source == mapCanvas || source == mapScrollPane;
    }
    
    /**
     * 更新UI缩放信息
     */
    private void updateUIScaleInfo() {
        // 可以在这里添加UI缩放信息的显示
        Platform.runLater(() -> {
            if (statusLabel != null) {
                updateStatusLabel();
            }
        });
    }
    
    /**
     * 更新详细面板缩放
     */
    private void updateDetailPanelScale() {
        if (cellDetailPanel != null) {
            cellDetailPanel.updateFontScale(uiScale);
        }
    }
    
    /**
     * 切换全屏模式
     */
    private void toggleFullScreen() {
        isFullScreen = !isFullScreen;
        primaryStage.setFullScreen(isFullScreen);
        
        // 更新按钮文字
        updateFullScreenButton();
        
        // 在全屏模式下调整布局
        if (isFullScreen) {
            // 全屏时可以调整地图区域大小
            adjustLayoutForFullScreen();
        } else {
            // 退出全屏时恢复原始布局
            adjustLayoutForWindowed();
        }
    }
    
    /**
     * 更新全屏按钮文字
     */
    private void updateFullScreenButton() {
        // 查找全屏按钮并更新文字
        rootContainer.getChildren().stream()
            .filter(node -> node instanceof HBox) // 控制面板
            .map(node -> (HBox) node)
            .flatMap(hbox -> hbox.getChildren().stream())
            .filter(node -> node instanceof javafx.scene.control.Button)
            .map(node -> (javafx.scene.control.Button) node)
            .filter(btn -> btn.getText().equals("全屏") || btn.getText().equals("退出全屏"))
            .findFirst()
            .ifPresent(btn -> btn.setText(isFullScreen ? "退出全屏" : "全屏"));
    }
    
    /**
     * 调整全屏布局
     */
    private void adjustLayoutForFullScreen() {
        // 全屏时可以让地图区域占用更多空间
        Platform.runLater(() -> {
            if (rootContainer.getChildren().size() > 1) {
                HBox mainContent = (HBox) rootContainer.getChildren().get(1);
                if (mainContent.getChildren().size() > 0) {
                    javafx.scene.control.ScrollPane mapScrollPane = (javafx.scene.control.ScrollPane) mainContent.getChildren().get(0);
                    // 在全屏模式下让地图区域占用更多空间
                    mapScrollPane.setPrefSize(javafx.stage.Screen.getPrimary().getVisualBounds().getWidth() - 300, 
                                            javafx.stage.Screen.getPrimary().getVisualBounds().getHeight() - 100);
                }
            }
        });
    }
    
    /**
     * 调整窗口布局
     */
    private void adjustLayoutForWindowed() {
        // 退出全屏时恢复原始大小
        Platform.runLater(() -> {
            if (rootContainer.getChildren().size() > 1) {
                HBox mainContent = (HBox) rootContainer.getChildren().get(1);
                if (mainContent.getChildren().size() > 0) {
                    javafx.scene.control.ScrollPane mapScrollPane = (javafx.scene.control.ScrollPane) mainContent.getChildren().get(0);
                    mapScrollPane.setPrefSize(800, 600);
                }
            }
        });
    }
    
    /**
     * 手动刷新地图
     */
    public void refreshMap() {
        if (mapRenderer != null) {
            mapRenderer.render();
        }
    }
    
    /**
     * 重置地图视图
     */
    public void resetMapView() {
        if (gameManager != null) {
            gameManager.resetGameMap();
            mapRenderer.setGameMap(gameManager.getGameMap());
            mapRenderer.render();
        }
    }
    
    /**
     * 初始化右键上下文菜单
     */
    private void initializeContextMenu() {
        contextMenu = new ContextMenu();
        
        // 新建小人菜单项
        MenuItem createCharacterItem = new MenuItem("新建小人");
        createCharacterItem.setOnAction(e -> handleCreateCharacter());
        
        // 新建建筑子菜单
        Menu createBuildingMenu = new Menu("新建建筑");
        
        MenuItem createHouseItem = new MenuItem("建造房屋");
        createHouseItem.setOnAction(e -> handleCreateBuilding(1)); // 房屋类型代码
        
        MenuItem createFarmItem = new MenuItem("建造农场");
        createFarmItem.setOnAction(e -> handleCreateBuilding(2)); // 农场类型代码
        
        MenuItem createMineItem = new MenuItem("建造矿场");
        createMineItem.setOnAction(e -> handleCreateBuilding(3)); // 矿场类型代码
        
        MenuItem createWarehouseItem = new MenuItem("建造仓库");
        createWarehouseItem.setOnAction(e -> handleCreateBuilding(4)); // 仓库类型代码
        
        createBuildingMenu.getItems().addAll(createHouseItem, createFarmItem, createMineItem, createWarehouseItem);
        
        // 改变地形子菜单
        Menu changeTerrainMenu = new Menu("改变地形");
        
        MenuItem setGrasslandItem = new MenuItem("设置为草地");
        setGrasslandItem.setOnAction(e -> handleChangeTerrain("GRASSLAND"));
        
        MenuItem setForestItem = new MenuItem("设置为森林");
        setForestItem.setOnAction(e -> handleChangeTerrain("FOREST"));
        
        MenuItem setWetlandItem = new MenuItem("设置为水地");
        setWetlandItem.setOnAction(e -> handleChangeTerrain("WETLAND"));
        
        MenuItem setHighlandItem = new MenuItem("设置为山地");
        setHighlandItem.setOnAction(e -> handleChangeTerrain("HIGHLAND"));
        
        changeTerrainMenu.getItems().addAll(setGrasslandItem, setForestItem, setWetlandItem, setHighlandItem);
        
        // 添加分隔符和菜单项
        contextMenu.getItems().addAll(
            createCharacterItem,
            new SeparatorMenuItem(),
            createBuildingMenu,
            new SeparatorMenuItem(), 
            changeTerrainMenu
        );
    }
    
    /**
     * 显示右键上下文菜单
     */
    private void showContextMenu(double x, double y) {
        if (contextMenu != null) {
            // 关闭之前的菜单
            contextMenu.hide();
            
            // 将Canvas局部坐标转换为屏幕坐标
            javafx.geometry.Point2D screenPoint = mapCanvas.localToScreen(x, y);
            
            // 在屏幕坐标位置显示菜单
            contextMenu.show(mapCanvas, screenPoint.getX(), screenPoint.getY());
        }
    }
    
    /**
     * 处理创建小人
     */
    private void handleCreateCharacter() {
        if (selectedCellX >= 0 && selectedCellY >= 0) {
            try {
                // 创建角色命令，传入右键点击的XY坐标
                CreateCharacterExecutor executor = GameManager.getBean(CreateCharacterExecutor.class);
                CreateCharacterCmd cmd = CreateCharacterCmd.builder()
                    .name("小人_" + System.currentTimeMillis() % 10000) // 生成唯一名称
                    .balance(BigDecimal.valueOf(100)) // 初始金钱
                    .birthdate(GameManager.getInstance().getGameTime().copy()) // 当前游戏时间作为出生日期
                    .x(selectedCellX) // 传入X坐标
                    .y(selectedCellY) // 传入Y坐标
                    .build();
                
                // 执行创建命令
                ICharacter newCharacter = executor.execute(cmd);
                
                System.out.println("成功在位置(" + selectedCellX + "," + selectedCellY + ")创建角色: " + newCharacter.getName());
                updateStatusLabel("成功在(" + selectedCellX + "," + selectedCellY + ")创建角色: " + newCharacter.getName());
                
                // 重新渲染地图以显示新角色
                if (mapRenderer != null) {
                    mapRenderer.render();
                }
                
            } catch (Exception e) {
                System.err.println("创建角色失败: " + e.getMessage());
                updateStatusLabel("创建角色失败: " + e.getMessage());
            }
        } else {
            updateStatusLabel("请先右键点击选择位置");
        }
    }
    
    /**
     * 处理创建建筑
     */
    private void handleCreateBuilding(int buildingType) {
        if (selectedCellX >= 0 && selectedCellY >= 0) {
            String buildingName = getBuildingName(buildingType);
            System.out.println("在位置(" + selectedCellX + "," + selectedCellY + ")创建" + buildingName);
            
            try {
                // 创建建筑命令
                CreateBuildingCmd cmd = CreateBuildingCmd.builder()
                    .setCreateCharacterId(1) // 需要选择一个角色
                    .setBuildingType(buildingType)
                    .setPosition(selectedCellX, selectedCellY)
                    .build();
                    
                // 执行建筑创建
                CreateBuildingExecutor executor = new CreateBuildingExecutor();
                boolean success = executor.execute(cmd);
                
                if (success) {
                    updateStatusLabel("成功在(" + selectedCellX + "," + selectedCellY + ")创建" + buildingName);
                    
                    // 重新渲染地图以显示新建筑
                    if (mapRenderer != null) {
                        mapRenderer.render();
                    }
                } else {
                    updateStatusLabel("在(" + selectedCellX + "," + selectedCellY + ")创建" + buildingName + "失败");
                }
                
            } catch (Exception e) {
                System.err.println("创建建筑失败: " + e.getMessage());
                updateStatusLabel("创建建筑失败: " + e.getMessage());
            }
        } else {
            updateStatusLabel("请先右键点击选择位置");
        }
    }
    
    /**
     * 处理改变地形
     */
    private void handleChangeTerrain(String terrainType) {
        if (selectedCellX >= 0 && selectedCellY >= 0 && gameManager != null) {
            System.out.println("将位置(" + selectedCellX + "," + selectedCellY + ")的地形改为" + getTerrainName(terrainType));
            
            // 创建地形改变命令
            ChangeTerrainCmd cmd = ChangeTerrainCmd.builder()
                .setPosition(selectedCellX, selectedCellY)
                .setTerrainType(terrainType)
                .build();
            
            // 执行地形改变
            ChangeTerrainExecutor executor = new ChangeTerrainExecutor();
            boolean success = executor.execute(cmd);
            
            if (success) {
                updateStatusLabel("成功将(" + selectedCellX + "," + selectedCellY + ")改为" + getTerrainName(terrainType));
                
                // 重新渲染地图
                mapRenderer.render();
                
                // 更新详细信息面板
                IGameCell updatedCell = gameManager.getGameMap().getGameCell(selectedCellX, selectedCellY);
                if (updatedCell != null) {
                    cellDetailPanel.showCellDetail(updatedCell, selectedCellX, selectedCellY);
                }
            } else {
                updateStatusLabel("改变地形失败！");
            }
        }
    }
    
    /**
     * 获取建筑名称
     */
    private String getBuildingName(int buildingType) {
        switch (buildingType) {
            case 1: return "房屋";
            case 2: return "农场";
            case 3: return "矿场";
            case 4: return "仓库";
            default: return "未知建筑";
        }
    }
    
    /**
     * 获取地形名称
     */
    private String getTerrainName(String terrainType) {
        switch (terrainType) {
            case "GRASSLAND": return "草地";
            case "FOREST": return "森林";
            case "WETLAND": return "水地";
            case "HIGHLAND": return "山地";
            default: return "未知地形";
        }
    }
    
    /**
     * 更新状态标签（重载方法）
     */
    private void updateStatusLabel(String message) {
        if (statusLabel != null) {
            Platform.runLater(() -> {
                statusLabel.setText(message);
                // 3秒后恢复原始状态
                new Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        Platform.runLater(() -> updateStatusLabel());
                    }
                }, 3000);
            });
        }
    }
    
    /**
     * 获取指定位置的角色
     * @param x 地图坐标X
     * @param y 地图坐标Y
     * @return 在该位置的角色，没有则返回null
     */
    private ICharacter getCharacterAtPosition(int x, int y) {
        if (gameManager == null || gameManager.getCharacterMap() == null) {
            return null;
        }
        
        // 遍历所有角色，查找在指定位置的角色
        for (ICharacter character : gameManager.getCharacterMap().values()) {
            if (character.getCell() != null && 
                character.getCell().getX() == x && 
                character.getCell().getY() == y) {
                return character;
            }
        }
        
        return null;
    }
    
    /**
     * 显示角色信息弹框
     * @param character 要显示信息的角色
     */
    private void showCharacterInfoDialog(ICharacter character) {
        Integer characterId = character.getId();
        
        // 检查是否已经有该角色的弹框
        CharacterInfoDialog existingDialog = characterDialogs.get(characterId);
        
        if (existingDialog != null && existingDialog.isShowing()) {
            // 如果弹框已经存在并且显示，将其置于前台
            existingDialog.show();
        } else {
            // 创建新的弹框
            CharacterInfoDialog dialog = new CharacterInfoDialog(character);
            characterDialogs.put(characterId, dialog);
            dialog.show();
            
            // 更新状态标签
            updateStatusLabel("已显示角色 " + character.getName() + " 的信息弹框");
        }
    }
    
    /**
     * 关闭所有角色信息弹框
     */
    public void closeAllCharacterDialogs() {
        for (CharacterInfoDialog dialog : characterDialogs.values()) {
            if (dialog.isShowing()) {
                dialog.hide();
            }
        }
        characterDialogs.clear();
    }
    
    /**
     * 关闭指定角色的信息弹框
     * @param characterId 角色ID
     */
    public void closeCharacterDialog(Integer characterId) {
        CharacterInfoDialog dialog = characterDialogs.get(characterId);
        if (dialog != null && dialog.isShowing()) {
            dialog.hide();
            characterDialogs.remove(characterId);
        }
    }
}