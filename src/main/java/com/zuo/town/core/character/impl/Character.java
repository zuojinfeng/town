package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.map.IGameMap;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.time.GameTimeImpl;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import lombok.Data;
import org.springframework.ai.chat.client.ChatClient;
import java.util.concurrent.atomic.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.function.Function;

/**
 * 角色实现类
 */
@Data
public class Character implements ICharacter {

    private static volatile AtomicInteger atomicInteger = new AtomicInteger();

    private Integer id;
    private String name; // 角色名称
    private GameTime birthdate; // 出生日期
    private BigDecimal balance; // 金钱
    private BigDecimal health; // 健康值 0-100
    private BigDecimal fullness; // 饱腹度 0-100
    private IGameCell cell; // 当前位置
    private Map<IResource.IResourceEnum, Integer> resources; // 私有资源
    private Queue<ITask> taskQueue; // 任务队列
    private ITask currentTask; // 当前任务
    private ChatClient chatClient; // AI客户端
    
    public Character(String name, GameTime birthdate, BigDecimal balance) {
        id = atomicInteger.getAndAdd(1);
        this.name = name;
        this.birthdate = birthdate;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.health = new BigDecimal("100.0");
        this.fullness = new BigDecimal("100.0");
        this.resources = new HashMap<>();
        this.taskQueue = new LinkedList<>();

        // 初始化所有资源类型为0
        for (IResource.IResourceEnum resourceEnum : IResource.IResourceEnum.values()) {
            resources.put(resourceEnum, 0);
        }
    }

    @Override
    public int getResourceRemind(IResource.IResourceEnum iResourceEnum) {
        return resources.getOrDefault(iResourceEnum, 0);
    }

    @Override
    public int moveTo(int x, int y) {
        // 创建移动任务并加入任务队列
        // 这里简化处理，实际应该根据距离计算移动时间
        int moveTime = calculateMoveTime(x, y); // 移动耗时（分钟）
        
        GameTime currentTime = getCurrentGameTime();
        Task moveTask = new Task(moveTime, currentTime, this, new Function<Object, String>() {

            @Override
            public String apply(Object object) {
                if (!(object instanceof Character character)) {
                    return "任务回调异常";
                }

                IGameMap instance = GameManager.getInstance().getGameMap();
                IGameCell gameCell = instance.getGameCell(x, y);
                character.setCell(gameCell);
                return "移动成功";
            }
        });


        
        taskQueue.offer(moveTask);
        
        if (currentTask == null) {
            currentTask = taskQueue.poll();
        }
        
        return moveTime;
    }

    @Override
    public ITask getCurrentTask() {
        return currentTask;
    }

    @Override
    public BigDecimal getBalance() {
        return balance.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal health() {
        return health.setScale(1, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getFullness() {
        return fullness.setScale(1, RoundingMode.HALF_UP);
    }

    @Override
    public IGameCell getCell() {
        return cell;
    }

    @Override
    public ChatClient getChatClient() {
        return chatClient;
    }

    @Override
    public ChatClient updateChatClient() {
        // TODO: 这里需要重新创建ChatClient，当角色可调用方法变更时
        // 需要Spring AI的支持
        return chatClient;
    }

    @Override
    public void update(GameTime gameTime) {
        // 更新当前任务
        if (currentTask != null) {
            if (currentTask instanceof Task) {
                ((Task) currentTask).updateProgress(gameTime);
                if (((Task) currentTask).isCompleted()) {
                    ((Task) currentTask).complete();
                    currentTask = taskQueue.poll(); // 获取下一个任务
                }
            }
        }
        
        // 每分钟消耗饱腹度
        if (gameTime.getSecond() == 0) { // 每分钟执行一次
            decreaseFullness(new BigDecimal("0.1"));
        }
        
        // 饱腹度影响健康值
        if (fullness.compareTo(BigDecimal.ZERO) <= 0) {
            decreaseHealth(new BigDecimal("1.0"));
        }
    }

    @Override
    public void addToGameListener() {
        // 默认实现
    }
    
    /**
     * 添加资源
     */
    public void addResource(IResource.IResourceEnum resourceEnum, int amount) {
        int currentAmount = resources.getOrDefault(resourceEnum, 0);
        resources.put(resourceEnum, currentAmount + amount);
    }
    
    /**
     * 消耗资源
     */
    public boolean consumeResource(IResource.IResourceEnum resourceEnum, int amount) {
        int currentAmount = resources.getOrDefault(resourceEnum, 0);
        if (currentAmount >= amount) {
            resources.put(resourceEnum, currentAmount - amount);
            return true;
        }
        return false;
    }
    
    /**
     * 增加金钱
     */
    public void addBalance(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }
    
    /**
     * 消耗金钱
     */
    public boolean consumeBalance(BigDecimal amount) {
        if (this.balance.compareTo(amount) >= 0) {
            this.balance = this.balance.subtract(amount);
            return true;
        }
        return false;
    }
    
    /**
     * 设置位置
     */
    public void setCell(IGameCell cell) {
        this.cell = cell;
    }
    
    /**
     * 恢复健康值
     */
    public void increaseHealth(BigDecimal amount) {
        this.health = this.health.add(amount);
        if (this.health.compareTo(new BigDecimal("100")) > 0) {
            this.health = new BigDecimal("100");
        }
    }
    
    /**
     * 减少健康值
     */
    public void decreaseHealth(BigDecimal amount) {
        this.health = this.health.subtract(amount);
        if (this.health.compareTo(BigDecimal.ZERO) < 0) {
            this.health = BigDecimal.ZERO;
        }
    }
    
    /**
     * 增加饱腹度
     */
    public void increaseFullness(BigDecimal amount) {
        this.fullness = this.fullness.add(amount);
        if (this.fullness.compareTo(new BigDecimal("100")) > 0) {
            this.fullness = new BigDecimal("100");
        }
    }
    
    /**
     * 减少饱腹度
     */
    public void decreaseFullness(BigDecimal amount) {
        this.fullness = this.fullness.subtract(amount);
        if (this.fullness.compareTo(BigDecimal.ZERO) < 0) {
            this.fullness = BigDecimal.ZERO;
        }
    }
    
    /**
     * 计算移动时间
     */
    private int calculateMoveTime(int targetX, int targetY) {
        if (cell == null) {
            return 1; // 默认1分钟
        }
        
        int deltaX = Math.abs(targetX - cell.getX());
        int deltaY = Math.abs(targetY - cell.getY());
        int distance = deltaX + deltaY; // 曼哈顿距离
        
        return Math.max(1, distance); // 每格至少1分钟
    }
    
    /**
     * 获取当前游戏时间（这里需要从GameManager获取）
     */
    private GameTime getCurrentGameTime() {
        // TODO: 需要从GameManager获取当前时间
        return new GameTimeImpl(); // 临时返回新的时间对象
    }
}