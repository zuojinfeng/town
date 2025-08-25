package com.zuo.town.core.character;

import com.zuo.town.core.time.GameTime;

public interface ITask {

    Integer MOVING = 1;
    Integer BUILDING_WORKING = 2;
    Integer TERRAIN_WORKING = 3;
    /**
     * 获取任务耗时 单位分钟
     */
    int getAllTime();

    /**
     * 获取任务剩余时间
     */
    int getRemindTime();

    /**
     * 获取任务开始时间
     */
    GameTime getStartTime();


    /**
     * 获取任务结束时间
     */
    GameTime getEndTime();


    /**
     * 获取下一个任务
     * 如果当前任务没有结束那么失败
     */
    ITask getNextTask();

    boolean hasNextTask();

    void setNextTask(ITask iTask);
}
