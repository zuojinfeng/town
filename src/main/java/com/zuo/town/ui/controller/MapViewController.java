package com.zuo.town.ui.controller;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.ui.component.CellDetailPanel;
import com.zuo.town.ui.model.RenderLayer;
import com.zuo.town.ui.renderer.MapRenderer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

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
        
        // 添加交互事件
        setupMapInteractions();
        setupUIScaling(rootContainer, mapScrollPane); // 设置UI缩放
        
        // 初始化UI缩放
        applyUIScale();
        
        mainContent.getChildren().addAll(mapScrollPane, cellDetailPanel);
        
        // 状态标签
        statusLabel = new Label("游戏未启动");
        
        rootContainer.getChildren().addAll(controlPanel, mainContent, statusLabel);
        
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
        });
    }
    
    /**
     * 设置地图交互事件
     */
    private void setupMapInteractions() {
        // 鼠标点击事件 - 显示详细信息
        mapCanvas.setOnMouseClicked(event -> {
            if (!isDragging) { // 只有在非拖动状态下才响应点击
                int[] coords = mapRenderer.getMapCoordinateFromPixel(event.getX(), event.getY());
                if (coords != null && gameManager != null) {
                    IGameCell cell = gameManager.getGameMap().getGameCell(coords[0], coords[1]);
                    cellDetailPanel.showCellDetail(cell, coords[0], coords[1]);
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
}