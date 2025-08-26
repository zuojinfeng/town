package com.zuo.town.core.character;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import org.springframework.ai.chat.client.ChatClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ICharacter extends GameObject {


    Integer getId();

    String getName();

    /**
     * 获取角色私有资源数量
     */
    int getResourceRemind(IResource.IResourceEnum iResourceEnum);


    /**
     * 前往某个位置
     * 这里把前往某地加入任务队列中
     */
    void moveTo(int x, int y);


    /**
     * 获取当前任务
     */
    ITask getCurrentTask();


    /**
     * 获取角色私有的金钱数量 保留2位小数
     */
    BigDecimal getBalance();

    /**
     * 获取健康状态 0-100 保留1位小数
     */
    BigDecimal health();


    /**
     * 获取饱腹度 0-100 保留1位小数
     */
    BigDecimal getFullness();

    /**
     * 获取位置
     */
    IGameCell getCell();


    /**
     * 获取AI客户端
     * 保证每个 小人对应一个并且拥有独立的聊天记录
     */
    ChatClient getChatClient();

    /**
     * 当角色可以调用的方法变更时候重新创建客户端
     */
    ChatClient updateChatClient();


    void appendTask(ITask iTask);

    void addLog(String log);

    void addResource(IResource.IResourceEnum resourceType, int expectedAmount);

    void doneCurrentTask();

    List<String> getLogs();
    
    /**
     * 获取结构化日志列表
     * @return ILog列表
     */
    List<ILog> getCharacterLogs();
    
    /**
     * 获取最近的N条日志
     * @param count 日志数量
     * @return 最近的日志列表
     */
    List<ILog> getRecentLogs(int count);
    
    /**
     * 清空所有日志
     */
    void clearLogs();

    Boolean coastResource(Map<IResource.IResourceEnum, Integer> createCoast);

    void addHealth(int health);
}
