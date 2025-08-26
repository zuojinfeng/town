package com.zuo.town.core.character.impl;

import com.zuo.town.core.character.ITask;
import com.zuo.town.core.time.GameTime;

public abstract class AbstractTask implements ITask {
    private int allTime; // 任务总耗时（秒）
    private GameTime startTime; // 开始时间
    private GameTime endTime; // 结束时间
    private ITask nextTask; // 下一个任务
    private boolean isCompleted; // 是否已完成



    public AbstractTask(int allTime, GameTime startTime) {
        this.allTime = allTime;
        this.startTime = startTime;
        this.isCompleted = false;
        GameTime copy = startTime.copy();
        copy.addActualSecond(allTime);
        endTime = copy;


    }

    @Override
    public int getAllTime() {
        return allTime;
    }

    @Override
    public int getRemindTime(GameTime currentTime) {
        return endTime.getAllSecond() - currentTime.getAllSecond();
    }

    @Override
    public GameTime getStartTime() {
        return startTime;
    }

    @Override
    public GameTime getEndTime() {
        return endTime;
    }

    @Override
    public ITask getNextTask() {
        if (!isCompleted) {
            return null; // 当前任务未完成，不能获取下一个任务
        }
        return nextTask;
    }

    /**
     * 设置下一个任务
     */
    public void setNextTask(ITask nextTask) {
        this.nextTask = nextTask;
    }

    /**
     * 检查任务是否完成
     */
    public boolean isCompleted() {
        return isCompleted;
    }

    /**
     * 完成任务
     */
    public void complete() {
        this.isCompleted = true;
    }

    @Override
    public boolean hasNextTask() {
        if (getNextTask() == null) {
            return false;
        }
        return true;
    }







}
