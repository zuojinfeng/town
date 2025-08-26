package com.zuo.town.core;

import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.executor.CreateCharacterExecutor;
import com.zuo.town.core.character.impl.Character;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.time.GameTimeImpl;
import com.zuo.town.core.time.GameTime;
import lombok.Getter;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class GameManager extends Thread{

    private List<GameObject> gameObjectList = new ArrayList<>();

    private ConfigurableApplicationContext springApp;

    private static volatile GameManager gameManager;

    private GameTime gameTime;

    @Getter
    private GameMap gameMap;



    @Getter
    private ConcurrentHashMap<Integer, ICharacter> characterMap = null;
    @Getter
    private ConcurrentHashMap<Integer, IBuilding> buildingMap = null;

    // 默认地图大小
    private static final int DEFAULT_MAP_WIDTH = 50;
    private static final int DEFAULT_MAP_HEIGHT = 50;

    private GameManager(ConfigurableApplicationContext springApp) {
        this.springApp = springApp;
        // 初始化游戏时间
        this.gameTime = new GameTimeImpl();
        // 初始化游戏地图
        this.gameMap = new GameMap(DEFAULT_MAP_WIDTH, DEFAULT_MAP_HEIGHT);
        characterMap = new ConcurrentHashMap<>();
        buildingMap = new ConcurrentHashMap<>();
        // 将地图添加到游戏对象列表中，以便每帧更新
        addGameObject(gameMap);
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
    
    /**
     * 添加游戏对象到管理列表中
     */
    public void addGameObject(GameObject gameObject) {
        if (gameObject != null && !gameObjectList.contains(gameObject)) {
            gameObjectList.add(gameObject);
        }
    }
    
    /**
     * 从管理列表中移除游戏对象
     */
    public void removeGameObject(GameObject gameObject) {
        gameObjectList.remove(gameObject);
    }
    
    /**
     * 获取当前游戏时间
     */
    public GameTime getGameTime() {
        return gameTime;
    }
    
    /**
     * 创建新的游戏地图
     * @param width 地图宽度
     * @param height 地图高度
     */
    public void createNewGameMap(int width, int height) {
        // 移除旧地图
        if (gameMap != null) {
            removeGameObject(gameMap);
        }
        
        // 创建新地图
        gameMap = new GameMap(width, height);
        addGameObject(gameMap);
    }
    
    /**
     * 重置游戏地图为默认大小
     */
    public void resetGameMap() {
        createNewGameMap(DEFAULT_MAP_WIDTH, DEFAULT_MAP_HEIGHT);
    }


    public static void registerCharacter(ICharacter character) {
        GameManager instance = getInstance();
        instance.getCharacterMap().put(character.getId(), character);
    }


    public static void registerBuilding(IBuilding iBuilding) {
        GameManager instance = getInstance();
        ConcurrentHashMap<Integer, IBuilding> map = instance.getBuildingMap();
        map.put(iBuilding.getId(), iBuilding);
    }

    public static <T> T getBean(Class<T> tClass) {
        GameManager instance = getInstance();
        return instance.springApp.getBean(tClass);
    }

    public void addCharacter(Character character) {
        characterMap.put(character.getId(), character);
        addGameObject(character);
    }

    public synchronized void lockCell() {

    }
}
