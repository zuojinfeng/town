package com.zuo.town.core;

import org.springframework.context.ConfigurableApplicationContext;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GameManager extends Thread{

    private List<GameObject> gameObjectList = new ArrayList<>();

    private ConfigurableApplicationContext springApp;

    private volatile GameManager gameManager;

    private GameTime gameTime;

    /**
     * 这里实现一个单例模式
     */
    public GameManager getGameManager(ConfigurableApplicationContext run) {
        //TODO
        return null;
    }


    @Override
    public void run() {
        while (true) {
            // TODO 保证每秒只执行一次

            this.update(gameTime);

            gameTime.addActualSecond(1);
        }
    }


    private void update(GameTime gameTime) {
        for (GameObject gameObject : gameObjectList) {
            gameObject.update(gameTime);
        }
    }
}
