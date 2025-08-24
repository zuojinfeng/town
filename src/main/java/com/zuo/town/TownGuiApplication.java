package com.zuo.town;

import com.zuo.town.core.GameManager;
import com.zuo.town.ui.controller.MapViewController;
import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * JavaFX主应用程序
 * 整合Spring Boot和JavaFX，启动游戏UI界面
 */
@SpringBootApplication
public class TownGuiApplication extends Application {
    
    private ConfigurableApplicationContext springContext;
    private GameManager gameManager;
    
    @Override
    public void init() throws Exception {
        // 启动Spring Boot应用上下文
        springContext = SpringApplication.run(TownGuiApplication.class);
        
        // 创建游戏管理器
        gameManager = GameManager.createInstance(springContext);
    }
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        // 创建地图视图控制器
        MapViewController mapViewController = new MapViewController(primaryStage);
        
        // 初始化UI
        mapViewController.initialize();
        
        // 设置游戏管理器
        mapViewController.setGameManager(gameManager);
        
        // 启动游戏管理器线程
        if (!gameManager.isAlive()) {
            gameManager.start();
        }
    }
    
    @Override
    public void stop() throws Exception {
        // 关闭Spring上下文
        if (springContext != null) {
            springContext.close();
        }
        
        // 停止游戏管理器线程
        if (gameManager != null && gameManager.isAlive()) {
            gameManager.interrupt();
        }
    }
    
    /**
     * 启动JavaFX应用
     */
    public static void main(String[] args) {
        launch(args);
    }
}