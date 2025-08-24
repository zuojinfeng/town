package com.zuo.town.ui.controller;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.map.impl.GameMap;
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
    
    // UI控件
    private CheckBox terrainCheckBox;
    private CheckBox buildingCheckBox;
    private CheckBox characterCheckBox;
    private CheckBox coordinatesCheckBox;
    private CheckBox resourceCountCheckBox;
    private Label statusLabel;
    
    public MapViewController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.mapCanvas = new Canvas();
        this.mapRenderer = new MapRenderer(mapCanvas);
    }
    
    /**
     * 初始化UI界面
     */
    public void initialize() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));
        
        // 创建控制面板
        HBox controlPanel = createControlPanel();
        
        // 创建地图滚动面板
        ScrollPane mapScrollPane = new ScrollPane();
        mapScrollPane.setContent(mapCanvas);
        mapScrollPane.setFitToWidth(false);
        mapScrollPane.setFitToHeight(false);
        mapScrollPane.setPrefSize(800, 600);
        
        // 状态标签
        statusLabel = new Label("游戏未启动");
        
        root.getChildren().addAll(controlPanel, mapScrollPane, statusLabel);
        
        Scene scene = new Scene(root, 1000, 700);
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
        coordinatesCheckBox.setSelected(false);
        coordinatesCheckBox.setOnAction(e -> updateDisplayOptions());
        
        resourceCountCheckBox = new CheckBox("资源数量");
        resourceCountCheckBox.setSelected(false);
        resourceCountCheckBox.setOnAction(e -> updateDisplayOptions());
        
        controlPanel.getChildren().addAll(
            layerLabel, terrainCheckBox, buildingCheckBox, characterCheckBox,
            new Label("|"), // 分隔符
            coordinatesCheckBox, resourceCountCheckBox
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
            String timeInfo = String.format("游戏时间: %d年%d日%d时%d分 (%s)", 
                gameManager.getGameTime().getYear(),
                gameManager.getGameTime().getDay(),
                gameManager.getGameTime().getHour(),
                gameManager.getGameTime().getMinute(),
                gameManager.getGameTime().getState() == 1 ? "白天" : "夜晚"
            );
            statusLabel.setText(timeInfo);
        }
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