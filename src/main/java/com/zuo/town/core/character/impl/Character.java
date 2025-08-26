package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.tool.MapTool;
import com.zuo.town.core.character.tool.ResourceTool;
import com.zuo.town.core.character.tool.UserInfoTool;
import com.zuo.town.core.character.tool.MoveTool;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.time.GameTimeImpl;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import lombok.Data;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;

import java.util.*;
import java.util.concurrent.atomic.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 角色实现类
 */
@Data
public class Character implements ICharacter {

    private static final  String SYS_CHARACTER_PROMPT = """
            你是一个生活在小镇的居民，系统将给你提供各种小镇操作相关的功能，你可以按照自己的想法在小镇生活。
            """;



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
    private volatile ITask currentTask; // 当前任务
    private ChatClient chatClient; // AI客户端
    private volatile Boolean isCalling = false;
    private List<String> logs;
    
    public Character(String name, GameTime birthdate, BigDecimal balance) {
        id = atomicInteger.getAndAdd(1);
        this.name = name;
        this.birthdate = birthdate;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.health = new BigDecimal("100.0");
        this.fullness = new BigDecimal("100.0");
        this.resources = new HashMap<>();
        this.taskQueue = new LinkedList<>();
        this.logs = new ArrayList<>();
        // 初始化所有资源类型为0
        for (IResource.IResourceEnum resourceEnum : IResource.IResourceEnum.values()) {
            resources.put(resourceEnum, 0);
        }

        updateChatClient();

    }

    @Override
    public int getResourceRemind(IResource.IResourceEnum iResourceEnum) {
        return resources.getOrDefault(iResourceEnum, 0);
    }

    @Override
    public void moveTo(int x, int y) {
        IGameCell gameCell = GameManager.getInstance().getGameMap().getGameCell(x,y);
        this.setCell(gameCell);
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
        ChatModel bean = GameManager.getBean(ChatModel.class);

        this.chatClient = ChatClient
                .builder(bean)
                .defaultAdvisors(new CharacterAdvisor(this.id))
                .defaultSystem(SYS_CHARACTER_PROMPT)
                .build();

        return chatClient;
    }

    private List<Object> getUserTools() {
        List<Object> objects = new ArrayList<>();
        UserInfoTool userInfoTool = new UserInfoTool();

        objects.add(userInfoTool); // 查看个人信息
        MoveTool moveTool = new MoveTool();
//        objects.add(moveTool);

        return objects;
    }

    @Override
    public void update(GameTime gameTime) {
        // 更新当前任务
        if (currentTask != null) {
            if (currentTask.getTaskingType().equals(ITask.MOVING)) {
                GameTime endTime = currentTask.getEndTime();
                if (GameManager.getInstance().getGameTime().isAfter(endTime)) {
                    String result = currentTask.call();
                    if (currentTask.hasNextTask()) {
                        currentTask = currentTask.getNextTask();
                    } else {
                        currentTask = null;
                    }
                }
            }else if (currentTask.getTaskingType().equals(ITask.EXPLOIT_RESOURCE)) {
                currentTask.call();
            }
        } else {
            callAI();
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

    private void callAI() {
        synchronized (this) {

            if (this.currentTask !=null) {
                return;
            }

            if (this.isCalling) {
                return;
            }
            this.isCalling = true;
        }


        Thread.startVirtualThread(() -> {
            CharacterThreadLocal.set(this);
            String info = getInfo();
            String logs = String.join("\n", getLogs());
            logs += "\n"+ info + "\n 下一步准备干什么呢?";

            // 让ai知道是哪个对象调用
            ChatResponse chatResponse = chatClient
                    .prompt(logs)
                    .tools(new MoveTool() ,new UserInfoTool(), new MapTool(), new ResourceTool())
                    .call().chatResponse();
            chatResponse.getResult().getOutput().getText();


            isCalling = false;
        });
    }

    /**
     * TODO 获取个人信息
     */
    private String getInfo() {
        return "";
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

    @Override
    public void doneCurrentTask() {
        synchronized (this) {
            if (currentTask!=null) {
                if (currentTask.hasNextTask()) {
                    currentTask = currentTask.getNextTask();
                }else {
                    currentTask = null;
                }
            }
        }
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

    @Override
    public void appendTask(ITask iTask) {
        synchronized (this) {

            if (this.getCurrentTask() == null) {
                this.currentTask = iTask;
            }else {
                ITask task = this.getCurrentTask();
                while (task.hasNextTask()) {
                    task = task.getNextTask();
                }
                task.setNextTask(iTask);
            }
        }
    }

    @Override
    public void addLog(String log) {
        System.out.println(name + log);
        logs.add(log);
    }
}