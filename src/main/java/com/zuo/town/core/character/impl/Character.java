package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ILog;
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
            String logs = String.join("\n", getLogs());
            String string = new UserInfoTool().getUserInfo().toString();

            logs += "\n" +string + "\n下一步准备干什么呢?";  // 直接使用日志，不再重复获取信息

            // 让ai知道是哪个对象调用
            ChatResponse chatResponse = chatClient
                    .prompt(logs)
                    .tools(new MoveTool() ,new UserInfoTool(), new MapTool(), new ResourceTool(), new com.zuo.town.core.character.tool.LogTool())
                    .call().chatResponse();
            chatResponse.getResult().getOutput().getText();


            isCalling = false;
        });
    }

    /**
     * 获取个人信息，提供角色的核心信息给AI
     */
    private String getInfo() {
        StringBuilder info = new StringBuilder();
        
        // 基本信息
        info.append("=== 角色信息 ===").append("\n");
        info.append("角色名称: ").append(name).append("\n");
        info.append("角色ID: ").append(id).append("\n");
        
        // 状态信息
        info.append("\n=== 状态信息 ===").append("\n");
        info.append("健康值: ").append(health().toString()).append("/100.0").append("\n");
        info.append("饱腹度: ").append(getFullness().toString()).append("/100.0").append("\n");
        info.append("金钱: ").append(getBalance().toString()).append("\n");
        
        // 当前任务状态
        info.append("\n=== 任务状态 ===").append("\n");
        if (currentTask != null) {
            info.append("当前任务: ").append(getTaskTypeName(currentTask.getTaskingType())).append("\n");
            if (currentTask.getTaskingType().equals(ITask.MOVING)) {
                info.append("任务状态: 移动中").append("\n");
            } else {
                info.append("任务状态: 执行中").append("\n");
            }
        } else {
            info.append("当前任务: 无").append("\n");
            info.append("状态: 空闲，可以接受新任务").append("\n");
        }
        
        // 位置信息
        info.append("\n=== 位置信息 ===").append("\n");
        if (cell != null) {
            info.append("当前位置: (").append(cell.getX()).append(", ").append(cell.getY()).append(")").append("\n");
            info.append("地形类型: ").append(cell.getTerrain().getName()).append("\n");
            
            // 当前位置的资源信息
            if (cell.getResource() != null && cell.getResourceRemindCount() > 0) {
                info.append("位置资源: ").append(cell.getResource().getResourceName())
                    .append(" (剩余: ").append(cell.getResourceRemindCount()).append(")").append("\n");
            } else {
                info.append("位置资源: 无").append("\n");
            }
        } else {
            info.append("当前位置: 未知").append("\n");
        }
        
        // 背包资源信息
        info.append("\n=== 背包资源 ===").append("\n");
        boolean hasResources = false;
        for (Map.Entry<IResource.IResourceEnum, Integer> entry : resources.entrySet()) {
            if (entry.getValue() > 0) {
                info.append(entry.getKey().getName()).append(": ").append(entry.getValue()).append("\n");
                hasResources = true;
            }
        }
        if (!hasResources) {
            info.append("背包为空").append("\n");
        }
        
        return info.toString();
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
        Set<IResource.IResourceEnum> iResourceEnums = createCoast.keySet();
        for (IResource.IResourceEnum iResourceEnum : iResourceEnums) {

        }
        return null;
    }
}