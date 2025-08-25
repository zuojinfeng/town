package com.zuo.town.core.character;

import com.zuo.town.core.time.GameTime;

import java.util.function.Function;

public interface   ITask<T> {

    Integer MOVING = 1;
    Integer BUILD_BUILDING = 2;
    Integer BUILDING_WORKING = 3;
    Integer EXPLOIT_RESOURCE= 4;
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

    Integer getTaskingType();

    public Function<T, String> getCall();

    T getT();


    String call();

}
