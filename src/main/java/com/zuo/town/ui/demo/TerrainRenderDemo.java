package com.zuo.town.ui.demo;

import com.zuo.town.core.GameManager;
import com.zuo.town.ui.controller.MapViewController;
import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 地形渲染演示
 * 演示如何使用JavaFX渲染地形系统
 */
public class TerrainRenderDemo extends Application {
    
    private ConfigurableApplicationContext springContext;
    
    @Override
    public void init() throws Exception {
        // 启动Spring Boot应用上下文
        springContext = SpringApplication.run(com.zuo.town.TownApplication.class);
    }
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        // 创建游戏管理器实例
        GameManager gameManager = GameManager.createInstance(springContext);
        
        // 创建一个较小的地图用于演示
        gameManager.createNewGameMap(30, 20);
        
        // 创建地图视图控制器
        MapViewController mapViewController = new MapViewController(primaryStage);
        
        // 初始化UI界面
        mapViewController.initialize();
        
        // 设置游戏管理器
        mapViewController.setGameManager(gameManager);
        
        // 启动游戏管理器线程
        if (!gameManager.isAlive()) {
            gameManager.start();
        }
        
        System.out.println("地形渲染演示已启动！");
        System.out.println("功能说明：");
        System.out.println("- 绿色: 草地");
        System.out.println("- 深绿色: 森林（会自动生成木头资源）");
        System.out.println("- 蓝色: 水地");
        System.out.println("- 暗黄色: 山地");
        System.out.println("- 右下角数字: 资源数量");
        System.out.println("- 可以通过复选框控制显示的图层");
    }
    
    @Override
    public void stop() throws Exception {
        // 关闭Spring上下文
        if (springContext != null) {
            springContext.close();
        }
    }
    
    /**
     * 启动演示
     */
    public static void main(String[] args) {
        launch(args);
    }
}