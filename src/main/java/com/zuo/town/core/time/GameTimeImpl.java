package com.zuo.town.core.time;

import lombok.Data;

/**
 * 游戏时间实现类
 * 不区分季节 10天为一年 一天分为 白天 6分钟 夜晚 4分钟 所以 1 秒钟对应 144秒
 * 游戏开始为 公元 1 年 1 日
 */
@Data
public class GameTimeImpl implements GameTime {
    
    private int totalSeconds = 0; // 总秒数，从游戏开始计算
    
    public GameTimeImpl() {
        // 游戏开始为公元1年1日
        this.totalSeconds = 0;
    }
    
    public GameTimeImpl(int totalSeconds) {
        this.totalSeconds = totalSeconds;
    }

    @Override
    public int getYear() {
        // 10天为一年，一天10分钟 = 600秒，所以一年 = 6000秒
        return (totalSeconds / 6000) + 1;
    }

    @Override
    public int getDay() {
        // 当前年内的天数，1-10天
        return ((totalSeconds % 6000) / 600) + 1;
    }

    @Override
    public int getHour() {
        // 一天10分钟，分为白天6分钟(0-5)，夜晚4分钟(6-9)
        int daySeconds = totalSeconds % 600;
        return daySeconds / 60; // 0-9小时
    }

    @Override
    public int getMinute() {
        // 当前小时内的分钟
        int daySeconds = totalSeconds % 600;
        return (daySeconds % 60);
    }

    @Override
    public int getSecond() {
        // 始终为0，因为我们以秒为最小单位
        return 0;
    }

    @Override
    public int getState() {
        // 1 白天(0-5小时) 0 夜晚(6-9小时)
        int hour = getHour();
        return hour < 6 ? 1 : 0;
    }

    @Override
    public int getRunDay() {
        // 游戏运行总天数
        return (totalSeconds / 600) + 1;
    }

    @Override
    public int addActualSecond(int second) {
        this.totalSeconds += second;
        return this.totalSeconds;
    }

    @Override
    public GameTime getVirtualGameTime(int second) {
        return new GameTimeImpl(this.totalSeconds + second);
    }

    /**
     * 复制时间
     * 创建当前GameTime对象的副本，包含相同的totalSeconds值
     * @return 新的GameTime对象副本
     */
    @Override
    public GameTime copy() {
        return new GameTimeImpl(this.totalSeconds);
    }


    @Override
    public int getAllSecond() {
        return this.totalSeconds;
    }
    @Override
    public boolean isAfter(GameTime endTime) {
        return this.totalSeconds >= endTime.getAllSecond();
    }

    public String getGameFormatTime() {
        return String.format("%s年%s日%s时%s分", getYear(), getDay(), getHour(), getMinute());
    }
}