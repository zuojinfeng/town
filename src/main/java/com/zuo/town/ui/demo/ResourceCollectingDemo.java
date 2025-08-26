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
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.time.GameTimeImpl;

/**
 * 收集资源任务UI效果演示程序
 * 展示不同资源类型的收集动画效果
 */
public class ResourceCollectingDemo extends Application {

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("收集资源任务UI效果演示");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // 创建演示画布
        HBox canvasPanel = new HBox(30);
        canvasPanel.setAlignment(Pos.CENTER);

        // 创建不同资源类型的演示画布
        VBox woodDemo = createResourceDemo("收集木头", this::renderWoodCollectingCharacter);
        VBox stoneDemo = createResourceDemo("收集石头", this::renderStoneCollectingCharacter);
        VBox waterDemo = createResourceDemo("收集水", this::renderWaterCollectingCharacter);
        VBox foodDemo = createResourceDemo("收集食物", this::renderFoodCollectingCharacter);

        canvasPanel.getChildren().addAll(woodDemo, stoneDemo, waterDemo, foodDemo);

        Label description = new Label(
            "这些动画效果会显示在地图上正在收集资源的角色旁边，帮助用户了解角色当前的活动状态。\n" +
            "每个资源类型都有独特的动画效果，使游戏体验更加生动。"
        );
        description.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        description.setWrapText(true);

        root.getChildren().addAll(title, canvasPanel, description);

        Scene scene = new Scene(root, 900, 300);
        primaryStage.setTitle("收集资源任务UI效果演示");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 创建资源类型演示面板
     */
    private VBox createResourceDemo(String title, CharacterRenderer renderer) {
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold;");

        Canvas canvas = new Canvas(100, 100);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // 清空画布
        gc.clearRect(0, 0, 100, 100);

        // 渲染角色动画（使用固定时间以确保一致性）
        GameTime gameTime = new GameTimeImpl(1000); // 固定时间
        renderer.render(gc, 50, 50, gameTime);

        panel.getChildren().addAll(titleLabel, canvas);
        return panel;
    }

    /**
     * 渲染收集木头的角色（斧子动画）
     */
    private void renderWoodCollectingCharacter(GraphicsContext gc, double x, double y, GameTime gameTime) {
        // 绘制角色主体（棕色）
        gc.setFill(Color.FORESTGREEN.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);

        // 固定斧子角度（演示用）
        double axeAngle = 15;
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
    private void renderStoneCollectingCharacter(GraphicsContext gc, double x, double y, GameTime gameTime) {
        // 绘制角色主体（灰色）
        gc.setFill(Color.DARKGRAY.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);

        // 固定稿子角度（演示用）
        double pickaxeAngle = 0;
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
    private void renderWaterCollectingCharacter(GraphicsContext gc, double x, double y, GameTime gameTime) {
        // 绘制角色主体（蓝色）
        gc.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);

        // 固定水桶位置（演示用）
        double bucketX = x + 12;
        double bucketY = y;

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
    private void renderFoodCollectingCharacter(GraphicsContext gc, double x, double y, GameTime gameTime) {
        // 绘制角色主体（绿色）
        gc.setFill(Color.LIGHTGREEN.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(x - 8, y - 8, 16, 16);

        // 固定手臂位置（演示用）
        double armExtension = 0;

        // 绘制手臂（伸向果实）
        gc.setStroke(Color.PEACHPUFF);
        gc.setLineWidth(2);
        gc.strokeLine(x, y, x + 10 + armExtension, y - 8);

        // 绘制手部
        gc.setFill(Color.PEACHPUFF);
        gc.fillOval(x + 8 + armExtension, y - 10, 4, 4);

        // 苹果图标（右上角）
        gc.setFill(Color.RED);
        gc.fillOval(x + 8, y - 15, 6, 6);

        // 苹果叶子
        gc.setFill(Color.GREEN);
        gc.fillOval(x + 11, y - 16, 2, 3);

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
     * 角色渲染器函数接口
     */
    @FunctionalInterface
    private interface CharacterRenderer {
        void render(GraphicsContext gc, double x, double y, GameTime gameTime);
    }

    public static void main(String[] args) {
        launch(args);
    }
}