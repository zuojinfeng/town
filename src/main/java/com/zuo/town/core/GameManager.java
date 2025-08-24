package com.zuo.town.core;

import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.time.GameTimeImpl;
import com.zuo.town.core.time.GameTime;
import lombok.Getter;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.ArrayList;
import java.util.List;

public class GameManager extends Thread{

    private List<GameObject> gameObjectList = new ArrayList<>();

    private ConfigurableApplicationContext springApp;

    private static volatile GameManager gameManager;

    private GameTime gameTime;

    private GameMap gameMap;


    private GameManager(ConfigurableApplicationContext springApp) {
        this.springApp = springApp;
        // 初始化游戏时间
        this.gameTime = new GameTimeImpl();
    }

    /**
     * 这里实现一个单例模式
     */
    public static GameManager createInstance(ConfigurableApplicationContext run) {
        if (gameManager == null) {
            synchronized (GameManager.class) {
                if (gameManager == null) {
                    gameManager = new GameManager(run);
                }
            }
        }
        return gameManager;
    }
    public static GameManager getInstance() {
        return gameManager;
    }
    @Override
    public void run() {
        while (true) {
            try {
                // 保证每秒只执行一次
                long startTime = System.currentTimeMillis();
                
                this.update(gameTime);
                gameTime.addActualSecond(1);
                
                long endTime = System.currentTimeMillis();
                long sleepTime = 1000 - (endTime - startTime);
                
                if (sleepTime > 0) {
                    Thread.sleep(sleepTime);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }


    private void update(GameTime gameTime) {
        for (GameObject gameObject : gameObjectList) {
            gameObject.update(gameTime);
        }
    }
}
