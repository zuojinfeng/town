package com.zuo.town.core.character.impl;

import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.character.ITask;
import lombok.Data;

import java.util.function.Function;

/**
 * 任务实现类
 */
@Data
public  class  Task <T> implements ITask {
    
    private int allTime; // 任务总耗时（秒）
    private GameTime startTime; // 开始时间
    private GameTime endTime; // 结束时间
    private ITask nextTask; // 下一个任务
    private boolean isCompleted; // 是否已完成
    private Integer taskingType;
    private Function<T, String> call;
    private T t;
    
    public <T> Task(int allTime, GameTime startTime, T t, Function<T, String> call) {
        this.allTime = allTime;
        this.startTime = startTime;
        this.isCompleted = false;
        
        // 计算结束时间
        this.endTime = startTime.getVirtualGameTime(allTime * 60); // 转换为秒
    }

    @Override
    public int getAllTime() {
        return allTime;
    }

    @Override
    public int getRemindTime() {
        return startTime.getSecond();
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
     * 更新任务进度
     * @param currentTime 当前游戏时间
     */
    public void updateProgress(GameTime currentTime) {
        if (isCompleted) {
            return;
        }
        
        // 计算已经过去的时间（秒）
        int elapsedSeconds = currentTime.getRunDay() * 600 + 
                           currentTime.getHour() * 60 + 
                           currentTime.getMinute() - 
                           (startTime.getRunDay() * 600 + 
                            startTime.getHour() * 60 + 
                            startTime.getMinute());
        
        // 转换为分钟
        int elapsedMinutes = elapsedSeconds / 60;
        
        // 更新剩余时间
        remindTime = Math.max(0, allTime - elapsedMinutes);
        
        // 检查是否完成
        if (remindTime <= 0) {
            isCompleted = true;
            remindTime = 0;
        }
    }
    
    /**
     * 完成任务
     */
    public void complete() {
        this.isCompleted = true;
        this.remindTime = 0;
        call.apply(t);
    }
    
    /**
     * 检查任务是否完成
     */
    public boolean isCompleted() {
        return isCompleted;
    }

    @Override
    public boolean hasNextTask() {
        if (getNextTask() == null) {
            return false;
        }
        return true;
    }

    @Override
    public Integer getTaskingType() {
        return taskingType;
    }

    public Function<T, String> getCall() {
        return call;
    }

    public T getT() {
        return t;
    }

    @Override
    public String call() {
        return call.apply(t);
    }
}