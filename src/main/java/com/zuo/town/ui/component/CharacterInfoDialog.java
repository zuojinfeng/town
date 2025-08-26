package com.zuo.town.ui.component;

import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.dto.CharacterInfoDTO;
import com.zuo.town.core.character.tool.UserInfoTool;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * 可拖动、可缩放的角色信息弹框
 * 符合JavaFX地图渲染与交互优化规范
 */
public class CharacterInfoDialog {
    
    private Stage dialogStage;
    private ICharacter character;
    private CharacterInfoDTO characterInfo;
    
    // 拖动相关
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;
    
    // 缩放相关
    private double currentScale = 1.0;
    private static final double MIN_SCALE = 0.7;
    private static final double MAX_SCALE = 2.0;
    private static final double SCALE_DELTA = 0.1;
    
    // UI组件
    private BorderPane rootPane;
    private VBox contentPane;
    private TextArea infoTextArea;
    private Label titleLabel;
    
    public CharacterInfoDialog(ICharacter character) {
        this.character = character;
        this.characterInfo = getCharacterInfo();
        initializeDialog();
    }
    
    /**
     * 获取角色信息
     */
    private CharacterInfoDTO getCharacterInfo() {
        // 使用UserInfoTool获取结构化的角色信息
        UserInfoTool userInfoTool = new UserInfoTool();
        // 由于UserInfoTool使用CharacterThreadLocal，这里需要模拟设置
        com.zuo.town.core.character.CharacterThreadLocal.set(character);
        return userInfoTool.getUserInfo();
    }
    
    /**
     * 初始化弹框
     */
    private void initializeDialog() {
        dialogStage = new Stage();
        dialogStage.initStyle(StageStyle.UNDECORATED); // 无边框窗口
        dialogStage.setTitle("角色信息 - " + character.getName());
        
        // 创建根面板
        rootPane = new BorderPane();
        rootPane.setStyle("-fx-background-color: #f8f8f8; -fx-border-color: #333333; -fx-border-width: 2;");
        
        // 创建标题栏
        HBox titleBar = createTitleBar();
        rootPane.setTop(titleBar);
        
        // 创建内容区域
        contentPane = createContentPane();
        ScrollPane scrollPane = new ScrollPane(contentPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        rootPane.setCenter(scrollPane);
        
        // 创建控制按钮栏
        HBox buttonBar = createButtonBar();
        rootPane.setBottom(buttonBar);
        
        // 设置拖动事件
        setupDragEvents(titleBar);
        
        // 设置缩放事件
        setupScaleEvents();
        
        // 创建场景
        Scene scene = new Scene(rootPane, 400, 500);
        dialogStage.setScene(scene);
        
        // 设置窗口位置（居中显示）
        dialogStage.centerOnScreen();
    }
    
    /**
     * 创建标题栏
     */
    private HBox createTitleBar() {
        HBox titleBar = new HBox(10);
        titleBar.setPadding(new Insets(8));
        titleBar.setStyle("-fx-background-color: #4a4a4a; -fx-text-fill: white;");
        
        // 角色名称标签
        titleLabel = new Label("角色信息 - " + character.getName());
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        
        // 占位符，推动关闭按钮到右侧
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // 关闭按钮
        Button closeButton = new Button("×");
        closeButton.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        closeButton.setPrefSize(30, 25);
        closeButton.setOnAction(e -> dialogStage.close());
        
        // 设置鼠标悬停效果
        closeButton.setOnMouseEntered(e -> closeButton.setStyle("-fx-background-color: #ff5252; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;"));
        closeButton.setOnMouseExited(e -> closeButton.setStyle("-fx-background-color: #ff6b6b; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;"));
        
        titleBar.getChildren().addAll(titleLabel, spacer, closeButton);
        return titleBar;
    }
    
    /**
     * 创建内容面板
     */
    private VBox createContentPane() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        
        // 创建信息显示区域
        infoTextArea = new TextArea();
        infoTextArea.setEditable(false);
        infoTextArea.setWrapText(true);
        infoTextArea.setPrefRowCount(20);
        infoTextArea.setStyle("-fx-font-family: 'Microsoft YaHei', sans-serif; -fx-font-size: 12px;");
        
        // 设置角色信息内容
        updateCharacterInfo();
        
        content.getChildren().add(infoTextArea);
        return content;
    }
    
    /**
     * 创建按钮栏
     */
    private HBox createButtonBar() {
        HBox buttonBar = new HBox(10);
        buttonBar.setPadding(new Insets(10));
        buttonBar.setStyle("-fx-background-color: #e8e8e8;");
        
        // 刷新按钮
        Button refreshButton = new Button("刷新信息");
        refreshButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        refreshButton.setOnAction(e -> {
            this.characterInfo = getCharacterInfo();
            updateCharacterInfo();
        });
        
        // 缩放控制按钮
        Button zoomInButton = new Button("放大 (+)");
        zoomInButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        zoomInButton.setOnAction(e -> scaleDialog(SCALE_DELTA));
        
        Button zoomOutButton = new Button("缩小 (-)");
        zoomOutButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        zoomOutButton.setOnAction(e -> scaleDialog(-SCALE_DELTA));
        
        Button resetScaleButton = new Button("重置大小");
        resetScaleButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        resetScaleButton.setOnAction(e -> resetScale());
        
        // 占位符
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        buttonBar.getChildren().addAll(refreshButton, spacer, zoomOutButton, resetScaleButton, zoomInButton);
        return buttonBar;
    }
    
    /**
     * 更新角色信息显示
     */
    private void updateCharacterInfo() {
        if (characterInfo != null) {
            infoTextArea.setText(characterInfo.toString());
        }
    }
    
    /**
     * 设置拖动事件
     */
    private void setupDragEvents(HBox titleBar) {
        titleBar.setOnMousePressed(event -> {
            dragOffsetX = event.getSceneX();
            dragOffsetY = event.getSceneY();
            titleBar.setCursor(Cursor.MOVE);
        });
        
        titleBar.setOnMouseDragged(event -> {
            dialogStage.setX(event.getScreenX() - dragOffsetX);
            dialogStage.setY(event.getScreenY() - dragOffsetY);
        });
        
        titleBar.setOnMouseReleased(event -> {
            titleBar.setCursor(Cursor.DEFAULT);
        });
        
        // 鼠标悬停效果
        titleBar.setOnMouseEntered(e -> titleBar.setCursor(Cursor.MOVE));
        titleBar.setOnMouseExited(e -> titleBar.setCursor(Cursor.DEFAULT));
    }
    
    /**
     * 设置缩放事件
     */
    private void setupScaleEvents() {
        rootPane.setOnScroll(event -> {
            if (event.isControlDown()) { // Ctrl + 滚轮缩放
                double scaleFactor = event.getDeltaY() > 0 ? SCALE_DELTA : -SCALE_DELTA;
                scaleDialog(scaleFactor);
                event.consume();
            }
        });
    }
    
    /**
     * 缩放弹框
     */
    private void scaleDialog(double scaleFactor) {
        double newScale = currentScale + scaleFactor;
        newScale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
        
        if (newScale != currentScale) {
            currentScale = newScale;
            
            // 应用缩放变换
            rootPane.setScaleX(currentScale);
            rootPane.setScaleY(currentScale);
            
            // 更新标题显示当前缩放比例
            titleLabel.setText(String.format("角色信息 - %s (%.0f%%)", 
                character.getName(), currentScale * 100));
        }
    }
    
    /**
     * 重置缩放
     */
    private void resetScale() {
        currentScale = 1.0;
        rootPane.setScaleX(currentScale);
        rootPane.setScaleY(currentScale);
        titleLabel.setText("角色信息 - " + character.getName());
    }
    
    /**
     * 显示弹框
     */
    public void show() {
        dialogStage.show();
        dialogStage.toFront();
    }
    
    /**
     * 隐藏弹框
     */
    public void hide() {
        dialogStage.hide();
    }
    
    /**
     * 检查弹框是否显示
     */
    public boolean isShowing() {
        return dialogStage.isShowing();
    }
}