package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ILog;
import com.zuo.town.core.character.tool.*;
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
            健康值每分钟(约现实世界1s)下降 0.1 饱食度下降 0.2；具体以实际为准.
            那么请在小镇好好生活吧!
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
    private List<String> logs; // 保留用于Legacy兼容
    private List<ILog> characterLogs; // 新的结构化日志系统
    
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
        this.characterLogs = new ArrayList<>(); // 初始化新的日志列表
        // 初始化所有资源类型为0
        for (IResource.IResourceEnum resourceEnum : IResource.IResourceEnum.values()) {
            resources.put(resourceEnum, 3);

        }
        resources.put(IResource.IResourceEnum.FOOD, 30);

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


        // 每分钟消耗饱腹度
        if (gameTime.getSecond() == 0) { // 每分钟执行一次
            decreaseFullness(new BigDecimal("0.3"));
        }

        if (fullness.compareTo(BigDecimal.ONE) < 0) {
            eat(10);
        }

        decreaseHealth(new BigDecimal("0.1"));

        // 更新当前任务
        if (currentTask != null) {
            if (currentTask.getTaskingType().equals(ITask.MOVING) || currentTask.getTaskingType().equals(ITask.BUILD_BUILDING)) {
                GameTime endTime = currentTask.getEndTime();
                if (GameManager.getInstance().getGameTime().isAfter(endTime)) {
                    String result = currentTask.call();
                    if (currentTask.hasNextTask()) {
                        currentTask = currentTask.getNextTask();
                    } else {
                        currentTask = null;
                    }
                }
            }else if (currentTask.getTaskingType().equals(ITask.EXPLOIT_RESOURCE) || currentTask.getTaskingType().equals(ITask.BUILDING_WORKING)) {
                currentTask.call();
            }
        } else {
            callAI();
        }



//        // 饱腹度影响健康值
//        if (fullness.compareTo(BigDecimal.ZERO) <= 0) {
//            decreaseHealth(new BigDecimal("1.0"));
//        }
    }

    private void eat(int i) {
        Integer remind = resources.get(IResource.IResourceEnum.FOOD);
        if (remind >= i) {
            resources.put(IResource.IResourceEnum.FOOD, remind - i);
            addLog("我想吃 了10个食物恢复饱食度 10");
        }else {
            resources.put(IResource.IResourceEnum.FOOD, 0);
            addLog(String.format("我先吃10个失误但是不够吃了 %d个，恢复饱食度 %d， 我要快想办法收集食物！", remind, remind));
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
            String logs = String.join("\n", getLogs());
            String string = new UserInfoTool().getUserInfo().toString();

//            logs += "\n" +string + "\n下一步准备干什么呢? 先看下资源情况建造一个房屋吧";  // 直接使用日志，不再重复获取信息
            logs += "\n" +string + "\n那么你想做什么呢?";  // 直接使用日志，不再重复获取信息
//            logs += "\n" +string + "\n先造一些建筑然后使用建筑吧。";  // 直接使用日志，不再重复获取信息

            // 让ai知道是哪个对象调用
            ChatResponse chatResponse = chatClient
                    .prompt(logs)
                    .tools(new MoveTool() ,new UserInfoTool(), new MapTool(),new BuildingTool(), new ResourceTool())
                    .call().chatResponse();
            chatResponse.getResult().getOutput().getText();


            isCalling = false;
        });
    }


    
    /**
     * 获取任务类型名称
     */
    private String getTaskTypeName(Integer taskType) {
        if (taskType == null) {
            return "未知";
        }

        int MOVING = ITask.MOVING;
        int BUILD_BUILDING = ITask.BUILD_BUILDING;
        int BUILDING_WORKING = ITask.BUILDING_WORKING;
        int EXPLOIT_RESOURCE= ITask.EXPLOIT_RESOURCE;

        if (taskType == MOVING) {
            return "移动";
        }else

        if (taskType == BUILD_BUILDING) {
            return "建造建筑";
        }else

        if (taskType == BUILDING_WORKING) {
            return "使用建筑物";
        }else

        if (taskType == EXPLOIT_RESOURCE) {
            return "采集资源";
        }else {
            return "未知任务(" + taskType + ")";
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
     * 获取当前游戏时间（从GameManager获取）
     */
    private GameTime getCurrentGameTime() {
        // 从GameManager获取当前游戏时间
        GameManager gameManager = GameManager.getInstance();
        if (gameManager != null && gameManager.getGameTime() != null) {
            return gameManager.getGameTime().copy(); // 返回时间的副本防止意外修改
        }
        // 如果无法获取，则返回新的时间对象作为备用
        return new GameTimeImpl();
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
    public void addLog(String logDesc) {
        // 创建结构化日志对象
        ILog logEntry = new Log(GameManager.getInstance().getGameTime().copy(), logDesc);
        characterLogs.add(logEntry);
        
        // 保留旧的字符串日志用于兼容性
        logs.add(logEntry.toString());
        
        // 控制台输出（包含时间戳）
        System.out.println(name + ": " + logEntry.toString());
        
        // 保持日志数量在合理范围内（最后100条）
        if (characterLogs.size() > 100) {
            characterLogs.remove(0);
        }
        if (logs.size() > 100) {
            logs.remove(0);
        }
    }
    
    @Override
    public List<ILog> getCharacterLogs() {
        return new ArrayList<>(characterLogs);
    }
    
    @Override
    public List<ILog> getRecentLogs(int count) {
        if (count <= 0) {
            return new ArrayList<>();
        }
        
        int size = characterLogs.size();
        if (count >= size) {
            return new ArrayList<>(characterLogs);
        }
        
        return new ArrayList<>(characterLogs.subList(size - count, size));
    }
    
    @Override
    public void clearLogs() {
        characterLogs.clear();
        logs.clear();
    }

    // 这里实现资源扣减，如果不足那么回退资源
    @Override
    public synchronized Boolean coastResource(Map<IResource.IResourceEnum, Integer> createCoast) {
        // 第一步：检查所有资源是否足够
        for (Map.Entry<IResource.IResourceEnum, Integer> entry : createCoast.entrySet()) {
            IResource.IResourceEnum resourceType = entry.getKey();
            Integer requiredAmount = entry.getValue();
            Integer currentAmount = resources.getOrDefault(resourceType, 0);
            
            if (currentAmount < requiredAmount) {
                // 资源不足，记录日志并返回false
                addLog(String.format("资源不足：需要%s %d个，当前只有%d个", 
                    resourceType.getName(), requiredAmount, currentAmount));
                return false;
            }
        }
        
        // 第二步：所有资源都足够，开始扣减
        Map<IResource.IResourceEnum, Integer> consumedResources = new HashMap<>();
        try {
            for (Map.Entry<IResource.IResourceEnum, Integer> entry : createCoast.entrySet()) {
                IResource.IResourceEnum resourceType = entry.getKey();
                Integer requiredAmount = entry.getValue();
                Integer currentAmount = resources.get(resourceType);
                
                // 扣减资源
                Integer newAmount = currentAmount - requiredAmount;
                resources.put(resourceType, newAmount);
                
                // 记录已消耗的资源，用于可能的回退
                consumedResources.put(resourceType, requiredAmount);
                
                // 记录扣减日志
                addLog(String.format("消耗资源：%s %d个，剩余%d个", 
                    resourceType.getName(), requiredAmount, newAmount));
            }
            
            // 所有资源扣减成功
            return true;
            
        } catch (Exception e) {
            // 发生异常，回退所有已扣减的资源
            addLog("资源扣减过程中发生异常，正在回退资源: " + e.getMessage());
            
            for (Map.Entry<IResource.IResourceEnum, Integer> entry : consumedResources.entrySet()) {
                IResource.IResourceEnum resourceType = entry.getKey();
                Integer consumedAmount = entry.getValue();
                Integer currentAmount = resources.getOrDefault(resourceType, 0);
                
                // 回退资源
                resources.put(resourceType, currentAmount + consumedAmount);
                addLog(String.format("回退资源：%s %d个", resourceType.getName(), consumedAmount));
            }
            
            return false;
        }
    }

    public void addHealth(int h) {

        if (health.doubleValue() + h >= 100) {
            health = BigDecimal.valueOf(100);
        }else {
            health = health.add(BigDecimal.valueOf(h));
        }

    }
}