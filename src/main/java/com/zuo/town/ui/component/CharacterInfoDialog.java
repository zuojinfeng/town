package com.zuo.town.ui.component;

import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.dto.CharacterInfoDTO;
import com.zuo.town.core.character.tool.UserInfoTool;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.math.BigDecimal;
import java.util.List;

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
    
    // 状态条组件
    private ProgressBar healthBar;
    private ProgressBar fullnessBar;
    private Label healthLabel;
    private Label fullnessLabel;
    private Label balanceLabel;
    private Label positionLabel;
    private Label taskLabel;
    
    // 资源显示组件
    private GridPane resourceGrid;
    private VBox logContainer;
    
    // 基本信息组件
    private Circle statusIndicator;
    private Label statusText;
    private Label nameLabel;
    
    // 自动刷新定时器
    private Timeline autoRefreshTimer;
    
    public CharacterInfoDialog(ICharacter character) {
        this.character = character;
        this.characterInfo = getCharacterInfo();
        initializeDialog();
        updateCharacterInfo(); // 确保界面正确显示角色信息
        setupAutoRefresh(); // 设置自动刷新
    }
    
    /**
     * 获取角色信息
     */
    private CharacterInfoDTO getCharacterInfo() {
        try {
            // 使用UserInfoTool获取结构化的角色信息
            UserInfoTool userInfoTool = new UserInfoTool();
            // 由于UserInfoTool使用CharacterThreadLocal，这里需要模拟设置
            com.zuo.town.core.character.CharacterThreadLocal.set(character);
            return userInfoTool.getUserInfo();
        } catch (Exception e) {
            // 如果获取失败，返回空值，并记录错误
            System.err.println("获取角色信息失败: " + e.getMessage());
            return null;
        }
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
        Scene scene = new Scene(rootPane, 480, 600);
        dialogStage.setScene(scene);
        
        // 设置窗口位置（居中显示）
        dialogStage.centerOnScreen();
    }
    
    /**
     * 创建标题栏
     */
    private HBox createTitleBar() {
        HBox titleBar = new HBox(10);
        titleBar.setPadding(new Insets(12));
        titleBar.setStyle("-fx-background-color: linear-gradient(to bottom, #34495e, #2c3e50); -fx-text-fill: white;");
        
        // 角色名称标签
        titleLabel = new Label("👤 角色信息 - " + character.getName());
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px;");
        titleLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 15));
        
        // 占位符，推动关闭按钮到右侧
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // 关闭按钮
        Button closeButton = new Button("✕");
        closeButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 15; -fx-border-radius: 15;");
        closeButton.setPrefSize(30, 30);
        closeButton.setOnAction(e -> {
            // 停止自动刷新定时器
            if (autoRefreshTimer != null) {
                autoRefreshTimer.stop();
            }
            dialogStage.close();
        });
        
        // 设置鼠标悬停效果
        closeButton.setOnMouseEntered(e -> closeButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 15; -fx-border-radius: 15;"));
        closeButton.setOnMouseExited(e -> closeButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 15; -fx-border-radius: 15;"));
        
        titleBar.getChildren().addAll(titleLabel, spacer, closeButton);
        return titleBar;
    }
    
    /**
     * 创建内容面板
     */
    private VBox createContentPane() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #ffffff;");
        
        // 基本信息区域
        VBox basicInfoSection = createBasicInfoSection();
        
        // 状态信息区域
        VBox statusSection = createStatusSection();
        
        // 任务信息区域
        VBox taskSection = createTaskSection();
        
        // 资源信息区域
        VBox resourceSection = createResourceSection();
        
        // 日志信息区域
        VBox logSection = createLogSection();
        
        // 添加分隔线
        content.getChildren().addAll(
            basicInfoSection,
            new Separator(),
            statusSection,
            new Separator(),
            taskSection,
            new Separator(),
            resourceSection,
            new Separator(),
            logSection
        );
        
        return content;
    }
    
    /**
     * 创建基本信息区域
     */
    private VBox createBasicInfoSection() {
        VBox section = new VBox(10);
        
        Label sectionTitle = new Label("👤 基本信息");
        sectionTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.web("#2c3e50"));
        
        // 角色名称和ID
        HBox nameBox = new HBox(12);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        
        nameLabel = new Label(character.getName());
        nameLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 15));
        nameLabel.setTextFill(Color.web("#2c3e50"));
        
        // 状态指示器 - 更大更明显
        statusIndicator = new Circle(7);
        if (character.getCurrentTask() != null) {
            statusIndicator.setFill(Color.web("#f39c12")); // 橙色 - 忙碌
        } else {
            statusIndicator.setFill(Color.web("#27ae60")); // 绿色 - 空闲
        }
        statusIndicator.setStroke(Color.WHITE);
        statusIndicator.setStrokeWidth(2);
        statusIndicator.setEffect(new DropShadow(3, Color.rgb(0, 0, 0, 0.25)));
        
        // 状态文本
        statusText = new Label(character.getCurrentTask() != null ? "🛠 忙碌中" : "😴 空闲");
        statusText.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 11));
        statusText.setTextFill(character.getCurrentTask() != null ? Color.web("#f39c12") : Color.web("#27ae60"));
        
        nameBox.getChildren().addAll(nameLabel, statusIndicator, statusText);
        
        // ID信息
        HBox idBox = new HBox(8);
        idBox.setAlignment(Pos.CENTER_LEFT);
        Label idIcon = new Label("🏷");
        idIcon.setFont(Font.font(12));
        Label idLabel = new Label("ID: " + character.getId());
        idLabel.setFont(Font.font("Microsoft YaHei", 11));
        idLabel.setTextFill(Color.web("#7f8c8d"));
        idBox.getChildren().addAll(idIcon, idLabel);
        
        section.getChildren().addAll(sectionTitle, nameBox, idBox);
        return section;
    }
    
    /**
     * 创建状态信息区域
     */
    private VBox createStatusSection() {
        VBox section = new VBox(10);
        
        Label sectionTitle = new Label("📊 状态信息");
        sectionTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.web("#2c3e50"));
        
        // 健康值状态条
        VBox healthBox = createProgressBarSection(
            "♥ 健康值", 
            Color.web("#e74c3c"), 
            Color.web("#c0392b")
        );
        healthBar = (ProgressBar) ((HBox) healthBox.getChildren().get(1)).getChildren().get(0);
        healthLabel = (Label) ((HBox) healthBox.getChildren().get(1)).getChildren().get(1);
        
        // 饱腹度状态条
        VBox fullnessBox = createProgressBarSection(
            "🍽 饱腹度", 
            Color.web("#f39c12"), 
            Color.web("#d68910")
        );
        fullnessBar = (ProgressBar) ((HBox) fullnessBox.getChildren().get(1)).getChildren().get(0);
        fullnessLabel = (Label) ((HBox) fullnessBox.getChildren().get(1)).getChildren().get(1);
        
        // 金钱信息
        HBox balanceBox = new HBox(10);
        balanceBox.setAlignment(Pos.CENTER_LEFT);
        Label balanceIcon = new Label("💰 金钱:");
        balanceIcon.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
        balanceLabel = new Label();
        balanceLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
        balanceLabel.setTextFill(Color.web("#27ae60"));
        balanceBox.getChildren().addAll(balanceIcon, balanceLabel);
        
        section.getChildren().addAll(sectionTitle, healthBox, fullnessBox, balanceBox);
        return section;
    }
    
    /**
     * 创建进度条区域
     */
    private VBox createProgressBarSection(String labelText, Color barColor, Color textColor) {
        VBox section = new VBox(5);
        
        Label label = new Label(labelText);
        label.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
        
        HBox progressBox = new HBox(10);
        progressBox.setAlignment(Pos.CENTER_LEFT);
        
        ProgressBar progressBar = new ProgressBar();
        progressBar.setPrefWidth(180);  // 增加宽度使更明显
        progressBar.setPrefHeight(22);  // 增加高度提高可视性
        
        // 设置进度条样式 - 添加阴影和更好的视觉效果
        String progressStyle = String.format(
            "-fx-accent: linear-gradient(to right, %s, %s); " +
            "-fx-background-color: #ecf0f1; " +
            "-fx-border-radius: 12; " +
            "-fx-background-radius: 12; " +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);",
            toRGBCode(barColor.darker()),
            toRGBCode(barColor)
        );
        progressBar.setStyle(progressStyle);
        
        Label valueLabel = new Label();
        valueLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 11));
        valueLabel.setTextFill(textColor);
        
        progressBox.getChildren().addAll(progressBar, valueLabel);
        section.getChildren().addAll(label, progressBox);
        
        return section;
    }
    
    /**
     * 创建任务信息区域
     */
    private VBox createTaskSection() {
        VBox section = new VBox(8);
        
        Label sectionTitle = new Label("🎯 任务状态");
        sectionTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.web("#2c3e50"));
        
        taskLabel = new Label();
        taskLabel.setFont(Font.font("Microsoft YaHei", 12));
        taskLabel.setWrapText(true);
        
        // 位置信息
        HBox positionBox = new HBox(10);
        positionBox.setAlignment(Pos.CENTER_LEFT);
        Label positionIcon = new Label("📍 位置:");
        positionIcon.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 12));
        positionLabel = new Label();
        positionLabel.setFont(Font.font("Microsoft YaHei", 12));
        positionBox.getChildren().addAll(positionIcon, positionLabel);
        
        section.getChildren().addAll(sectionTitle, taskLabel, positionBox);
        return section;
    }
    
    /**
     * 创建资源信息区域
     */
    private VBox createResourceSection() {
        VBox section = new VBox(8);
        
        Label sectionTitle = new Label("🎒 背包资源");
        sectionTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.web("#2c3e50"));
        
        resourceGrid = new GridPane();
        resourceGrid.setHgap(15);
        resourceGrid.setVgap(8);
        resourceGrid.setPadding(new Insets(5));
        
        section.getChildren().addAll(sectionTitle, resourceGrid);
        return section;
    }
    
    /**
     * 创建日志信息区域
     */
    private VBox createLogSection() {
        VBox section = new VBox(8);
        
        Label sectionTitle = new Label("📜 最近日志");
        sectionTitle.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.web("#2c3e50"));
        
        logContainer = new VBox(5);
        logContainer.setPadding(new Insets(10));
        logContainer.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 8;");
        
        ScrollPane logScrollPane = new ScrollPane(logContainer);
        logScrollPane.setFitToWidth(true);
        logScrollPane.setPrefHeight(120);
        logScrollPane.setStyle("-fx-background-color: transparent;");
        
        section.getChildren().addAll(sectionTitle, logScrollPane);
        return section;
    }
    
    /**
     * 创建按钮栏
     */
    private HBox createButtonBar() {
        HBox buttonBar = new HBox(12);
        buttonBar.setPadding(new Insets(15));
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 1 0 0 0;");
        
        // 刷新按钮
        Button refreshButton = createStyledButton("🔄 刷新信息", "#27ae60", "#2ecc71");
        refreshButton.setOnAction(e -> {
            // 重新设置角色上下文
            com.zuo.town.core.character.CharacterThreadLocal.set(character);
            // 重新获取最新角色信息
            this.characterInfo = getCharacterInfo();
            // 更新界面显示
            updateCharacterInfo();
            // 更新基本信息区域（比如状态指示器）
            updateBasicInfoSection();
        });
        
        // 缩放控制按钮
        Button zoomInButton = createStyledButton("🔍", "#3498db", "#5dade2");
        zoomInButton.setOnAction(e -> scaleDialog(SCALE_DELTA));
        
        Button zoomOutButton = createStyledButton("🔎", "#3498db", "#5dade2");
        zoomOutButton.setOnAction(e -> scaleDialog(-SCALE_DELTA));
        
        Button resetScaleButton = createStyledButton("🏠 重置", "#e67e22", "#f39c12");
        resetScaleButton.setOnAction(e -> resetScale());
        
        buttonBar.getChildren().addAll(refreshButton, zoomOutButton, resetScaleButton, zoomInButton);
        return buttonBar;
    }
    
    /**
     * 创建样式化按钮
     */
    private Button createStyledButton(String text, String normalColor, String hoverColor) {
        Button button = new Button(text);
        button.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 11));
        button.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 8 16 8 16;",
            normalColor
        ));
        
        // 悬停效果
        button.setOnMouseEntered(e -> button.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 8 16 8 16; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 2);",
            hoverColor
        )));
        
        button.setOnMouseExited(e -> button.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 8 16 8 16;",
            normalColor
        )));
        
        return button;
    }
    
    /**
     * 更新角色信息显示
     */
    private void updateCharacterInfo() {
        if (characterInfo != null) {
            // 更新状态条
            updateStatusBars();
            
            // 更新任务信息
            updateTaskInfo();
            
            // 更新资源信息
            updateResourceInfo();
            
            // 更新日志信息
            updateLogInfo();
        }
    }
    
    /**
     * 更新基本信息区域
     */
    private void updateBasicInfoSection() {
        if (nameLabel != null) {
            nameLabel.setText(character.getName());
        }
        
        if (statusIndicator != null) {
            if (character.getCurrentTask() != null) {
                statusIndicator.setFill(Color.web("#f39c12")); // 橙色 - 忙碌
            } else {
                statusIndicator.setFill(Color.web("#27ae60")); // 绿色 - 空闲
            }
        }
        
        if (statusText != null) {
            String text = character.getCurrentTask() != null ? "🛠 忙碌中" : "😴 空闲";
            Color color = character.getCurrentTask() != null ? Color.web("#f39c12") : Color.web("#27ae60");
            statusText.setText(text);
            statusText.setTextFill(color);
        }
    }
    
    /**
     * 更新状态条
     */
    private void updateStatusBars() {
        if (healthBar != null && characterInfo != null && characterInfo.getHealth() != null) {
            double healthValue = characterInfo.getHealth().doubleValue() / 100.0;
            healthBar.setProgress(healthValue);
            healthLabel.setText(String.format("%.1f/100.0", characterInfo.getHealth()));
            
            // 根据健康值动态调整颜色
            String healthColor;
            if (healthValue > 0.7) {
                healthColor = "#27ae60";  // 绿色 - 健康
            } else if (healthValue > 0.3) {
                healthColor = "#f39c12";  // 橙色 - 警告
            } else {
                healthColor = "#e74c3c";  // 红色 - 危险
            }
            
            String healthStyle = String.format(
                "-fx-accent: linear-gradient(to right, %s, %s); " +
                "-fx-background-color: #ecf0f1; " +
                "-fx-border-radius: 12; " +
                "-fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);",
                toRGBCode(Color.web(healthColor).darker()),
                healthColor
            );
            healthBar.setStyle(healthStyle);
        }
        
        if (fullnessBar != null && characterInfo != null && characterInfo.getFullness() != null) {
            double fullnessValue = characterInfo.getFullness().doubleValue() / 100.0;
            fullnessBar.setProgress(fullnessValue);
            fullnessLabel.setText(String.format("%.1f/100.0", characterInfo.getFullness()));
            
            // 根据饱腹度动态调整颜色
            String fullnessColor;
            if (fullnessValue > 0.7) {
                fullnessColor = "#2ecc71";  // 绿色 - 吃饱
            } else if (fullnessValue > 0.3) {
                fullnessColor = "#f39c12";  // 橙色 - 饥饿
            } else {
                fullnessColor = "#e74c3c";  // 红色 - 非常饥饿
            }
            
            String fullnessStyle = String.format(
                "-fx-accent: linear-gradient(to right, %s, %s); " +
                "-fx-background-color: #ecf0f1; " +
                "-fx-border-radius: 12; " +
                "-fx-background-radius: 12; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 3, 0, 0, 1);",
                toRGBCode(Color.web(fullnessColor).darker()),
                fullnessColor
            );
            fullnessBar.setStyle(fullnessStyle);
        }
        
        if (balanceLabel != null && characterInfo != null && characterInfo.getBalance() != null) {
            String balanceText = String.format("%.2f", characterInfo.getBalance());
            balanceLabel.setText(balanceText);
            
            // 根据金钱数量设置颜色
            double balance = characterInfo.getBalance().doubleValue();
            if (balance >= 1000) {
                balanceLabel.setTextFill(Color.web("#27ae60")); // 绿色 - 富有
            } else if (balance >= 100) {
                balanceLabel.setTextFill(Color.web("#f39c12")); // 橙色 - 中等
            } else {
                balanceLabel.setTextFill(Color.web("#e74c3c")); // 红色 - 贫穷
            }
        }
    }
    
    /**
     * 更新任务信息
     */
    private void updateTaskInfo() {
        if (taskLabel != null) {
            String taskText;
            if (characterInfo.getCurrentTaskType() != null) {
                taskText = String.format("🛠 当前任务: %s\n🔄 状态: %s", 
                    getTaskTypeName(characterInfo.getCurrentTaskType()),
                    characterInfo.getTaskStatus() != null ? characterInfo.getTaskStatus() : "执行中"
                );
                taskLabel.setTextFill(Color.web("#e67e22"));
            } else {
                taskText = "😴 当前任务: 无\n👍 状态: 空闲，可以接受新任务";
                taskLabel.setTextFill(Color.web("#27ae60"));
            }
            taskLabel.setText(taskText);
        }
        
        if (positionLabel != null && characterInfo.getCell() != null) {
            String positionText = String.format("(%d, %d) - %s", 
                characterInfo.getCell().getX(), 
                characterInfo.getCell().getY(),
                characterInfo.getTerrainType() != null ? characterInfo.getTerrainType() : "未知"
            );
            
            if (characterInfo.getLocationResource() != null && characterInfo.getLocationResourceCount() != null && characterInfo.getLocationResourceCount() > 0) {
                positionText += String.format(" | 🌳 %s (%d)", 
                    characterInfo.getLocationResource(), 
                    characterInfo.getLocationResourceCount()
                );
            }
            
            positionLabel.setText(positionText);
        }
    }
    
    /**
     * 更新资源信息
     */
    private void updateResourceInfo() {
        if (resourceGrid != null) {
            resourceGrid.getChildren().clear();
            
            if (characterInfo.getResources() != null) {
                int row = 0;
                int col = 0;
                boolean hasResources = false;
                
                for (var entry : characterInfo.getResources().entrySet()) {
                    if (entry.getValue() > 0) {
                        hasResources = true;
                        
                        HBox resourceItem = createResourceItem(
                            getResourceIcon(entry.getKey()),
                            entry.getKey().getName(),  // 使用getResourceName()方法
                            entry.getValue()
                        );
                        
                        resourceGrid.add(resourceItem, col, row);
                        
                        col++;
                        if (col >= 2) {
                            col = 0;
                            row++;
                        }
                    }
                }
                
                if (!hasResources) {
                    Label emptyLabel = new Label("📦 背包为空");
                    emptyLabel.setFont(Font.font("Microsoft YaHei", 11));
                    emptyLabel.setTextFill(Color.web("#95a5a6"));
                    resourceGrid.add(emptyLabel, 0, 0);
                }
            }
        }
    }
    
    /**
     * 更新日志信息
     */
    private void updateLogInfo() {
        if (logContainer != null) {
            logContainer.getChildren().clear();
            
            if (characterInfo.getRecentLogs() != null && !characterInfo.getRecentLogs().isEmpty()) {
                List<com.zuo.town.core.character.ILog> logs = characterInfo.getRecentLogs();
                int logCount = Math.min(logs.size(), 5);
                
                for (int i = logs.size() - logCount; i < logs.size(); i++) {
                    com.zuo.town.core.character.ILog log = logs.get(i);
                    Label logLabel = new Label(log.toString());
                    logLabel.setFont(Font.font("Microsoft YaHei", 10));
                    logLabel.setTextFill(Color.web("#34495e"));
                    logLabel.setWrapText(true);
                    logLabel.setStyle("-fx-padding: 3 0 3 0;");
                    logContainer.getChildren().add(logLabel);
                }
            } else {
                Label emptyLabel = new Label("📄 暂无日志记录");
                emptyLabel.setFont(Font.font("Microsoft YaHei", 11));
                emptyLabel.setTextFill(Color.web("#95a5a6"));
                logContainer.getChildren().add(emptyLabel);
            }
        }
    }
    
    /**
     * 创建资源项目
     */
    private HBox createResourceItem(String icon, String name, int count) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(14));
        
        Label nameLabel = new Label(name + ":");
        nameLabel.setFont(Font.font("Microsoft YaHei", 11));
        
        Label countLabel = new Label(String.valueOf(count));
        countLabel.setFont(Font.font("Microsoft YaHei", FontWeight.BOLD, 11));
        countLabel.setTextFill(Color.web("#2980b9"));
        
        item.getChildren().addAll(iconLabel, nameLabel, countLabel);
        return item;
    }
    
    /**
     * 获取资源图标
     */
    private String getResourceIcon(com.zuo.town.core.resource.IResource.IResourceEnum resourceType) {
        switch (resourceType) {
            case WOOD: return "🌳";
            case STONE: return "🪨";
            case WATER: return "💧";
//            case FOOD: return "🍎";
            default: return "📦";
        }
    }
    
    /**
     * 获取任务类型名称
     */
    private String getTaskTypeName(Integer taskType) {
        if (taskType == null) {
            return "未知";
        }
        
        try {
            if (taskType.equals(com.zuo.town.core.character.ITask.MOVING)) {
                return "移动";
            } else if (taskType.equals(com.zuo.town.core.character.ITask.EXPLOIT_RESOURCE)) {
                return "采集资源";
            } else if (taskType.equals(com.zuo.town.core.character.ITask.BUILD_BUILDING)) {
                return "建造建筑";
            } else if (taskType.equals(com.zuo.town.core.character.ITask.BUILDING_WORKING)) {
                return "建筑工作";
            } else {
                return "未知任务(" + taskType + ")";
            }
        } catch (Exception e) {
            return "未知任务(" + taskType + ")";
        }
    }
    
    /**
     * 将Color转换为RGB颜色代码
     */
    private String toRGBCode(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255)
        );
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
            titleLabel.setText(String.format("👤 角色信息 - %s (%.0f%%)", 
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
     * 设置自动刷新
     */
    private void setupAutoRefresh() {
        // 创建定时器，每2秒刷新一次
        autoRefreshTimer = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            try {
                // 重新设置角色上下文
                com.zuo.town.core.character.CharacterThreadLocal.set(character);
                // 重新获取最新角色信息
                CharacterInfoDTO newCharacterInfo = getCharacterInfo();
                if (newCharacterInfo != null) {
                    this.characterInfo = newCharacterInfo;
                    // 更新界面显示
                    updateCharacterInfo();
                    updateBasicInfoSection();
                }
            } catch (Exception ex) {
                System.err.println("自动刷新失败: " + ex.getMessage());
            }
        }));
        
        // 设置为无限循环
        autoRefreshTimer.setCycleCount(Timeline.INDEFINITE);
        
        // 启动定时器
        autoRefreshTimer.play();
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
        // 停止自动刷新定时器
        if (autoRefreshTimer != null) {
            autoRefreshTimer.stop();
        }
        dialogStage.hide();
    }
    
    /**
     * 手动刷新角色信息（供外部调用）
     */
    public void refreshCharacterInfo() {
        try {
            // 重新设置角色上下文
            com.zuo.town.core.character.CharacterThreadLocal.set(character);
            // 重新获取最新角色信息
            CharacterInfoDTO newCharacterInfo = getCharacterInfo();
            if (newCharacterInfo != null) {
                this.characterInfo = newCharacterInfo;
                // 更新界面显示
                updateCharacterInfo();
                updateBasicInfoSection();
            }
        } catch (Exception ex) {
            System.err.println("手动刷新失败: " + ex.getMessage());
        }
    }
    
    /**
     * 检查弹框是否显示
     */
    public boolean isShowing() {
        return dialogStage.isShowing();
    }
}