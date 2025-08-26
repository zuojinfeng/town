package com.zuo.town.ui.demo;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * 建筑图例演示程序
 * 展示建筑图例面板的显示效果
 */
public class BuildingLegendDemo extends Application {

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("建筑图例演示");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // 创建建筑图例面板
        HBox legendPanel = createBuildingLegendPanel();

        Label description = new Label("这个图例将会显示在游戏界面的状态栏下方，帮助用户识别不同的建筑类型");
        description.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        description.setWrapText(true);

        root.getChildren().addAll(title, legendPanel, description);

        Scene scene = new Scene(root, 800, 200);
        primaryStage.setTitle("建筑图例演示");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 创建建筑图例面板（与MapViewController中的实现相同）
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
        gc.setFill(Color.DARKGRAY);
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

    public static void main(String[] args) {
        launch(args);
    }
}