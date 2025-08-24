package com.zuo.town.ui.component;

import com.zuo.town.core.map.IGameCell;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * 地块详细信息面板
 * 显示选中地块的详细信息
 */
public class CellDetailPanel extends VBox {
    
    private Label titleLabel;
    private Label coordinateLabel;
    private Label terrainLabel;
    private Label resourceLabel;
    private Label resourceCountLabel;
    private Rectangle terrainColorRect;
    private GridPane detailGrid;
    
    public CellDetailPanel() {
        initializeComponents();
        setupLayout();
        showEmptyState();
    }
    
    /**
     * 初始化组件
     */
    private void initializeComponents() {
        titleLabel = new Label("地块详情");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        coordinateLabel = new Label();
        coordinateLabel.setStyle("-fx-font-size: 12px;");
        
        terrainLabel = new Label();
        terrainLabel.setStyle("-fx-font-size: 12px;");
        
        resourceLabel = new Label();
        resourceLabel.setStyle("-fx-font-size: 12px;");
        
        resourceCountLabel = new Label();
        resourceCountLabel.setStyle("-fx-font-size: 12px;");
        
        terrainColorRect = new Rectangle(20, 20);
        terrainColorRect.setStroke(Color.BLACK);
        terrainColorRect.setStrokeWidth(1);
        
        detailGrid = new GridPane();
        detailGrid.setHgap(10);
        detailGrid.setVgap(5);
        detailGrid.setPadding(new Insets(10));
    }
    
    /**
     * 设置布局
     */
    private void setupLayout() {
        this.setPadding(new Insets(10));
        this.setSpacing(10);
        this.setStyle("-fx-border-color: gray; -fx-border-width: 1; -fx-background-color: #f8f8f8;");
        this.setPrefWidth(250);
        
        // 添加组件到网格
        detailGrid.add(new Label("坐标:"), 0, 0);
        detailGrid.add(coordinateLabel, 1, 0);
        
        detailGrid.add(new Label("地形:"), 0, 1);
        detailGrid.add(terrainLabel, 1, 1);
        
        detailGrid.add(new Label("地形颜色:"), 0, 2);
        detailGrid.add(terrainColorRect, 1, 2);
        
        detailGrid.add(new Label("资源类型:"), 0, 3);
        detailGrid.add(resourceLabel, 1, 3);
        
        detailGrid.add(new Label("资源数量:"), 0, 4);
        detailGrid.add(resourceCountLabel, 1, 4);
        
        this.getChildren().addAll(titleLabel, detailGrid);
    }
    
    /**
     * 显示地块详细信息
     */
    public void showCellDetail(IGameCell cell, int x, int y) {
        if (cell == null) {
            showEmptyState();
            return;
        }
        
        coordinateLabel.setText(String.format("(%d, %d)", x, y));
        terrainLabel.setText(cell.getTerrain().getName());
        
        // 设置地形颜色
        Color terrainColor = getTerrainColor(cell.getTerrain());
        terrainColorRect.setFill(terrainColor);
        
        // 资源信息
        if (cell.getResource() != null) {
            resourceLabel.setText(cell.getResource().getResourceName());
            resourceCountLabel.setText(String.valueOf(cell.getResourceRemindCount()));
        } else {
            resourceLabel.setText("无");
            resourceCountLabel.setText("0");
        }
        
        titleLabel.setText(String.format("地块详情 (%d, %d)", x, y));
    }
    
    /**
     * 显示空状态
     */
    public void showEmptyState() {
        titleLabel.setText("地块详情");
        coordinateLabel.setText("请点击地图选择地块");
        terrainLabel.setText("-");
        resourceLabel.setText("-");
        resourceCountLabel.setText("-");
        terrainColorRect.setFill(Color.WHITE);
    }
    
    /**
     * 获取地形颜色（复制TerrainColorConfig的逻辑）
     */
    private Color getTerrainColor(com.zuo.town.core.map.TerrainEnum terrain) {
        switch (terrain) {
            case GRASSLAND:
                return Color.LIGHTGREEN;
            case HIGHLAND:
                return Color.DARKGOLDENROD;
            case WETLAND:
                return Color.LIGHTBLUE;
            case FOREST:
                return Color.DARKGREEN;
            default:
                return Color.GRAY;
        }
    }
}