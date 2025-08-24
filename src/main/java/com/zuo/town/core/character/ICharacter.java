package com.zuo.town.core.character;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;

import java.math.BigDecimal;

public interface ICharacter extends GameObject {


    /**
     * 获取角色私有资源数量
     */
    int getResourceRemind(IResource.IResourceEnum iResourceEnum);


    /**
     * 前往某个位置
     * 这里把前往某地加入任务队列中
     */
    int moveTo(int x, int y);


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
}
