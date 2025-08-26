package com.zuo.town.core.time;

/**
 * 游戏时间
 * 不区分季节 10天为一年 一天分为 白天 6分钟 夜晚 4分钟 所以 1 秒钟对应 144秒
 * 游戏开始为 公元 1 年 1 日
 */
public interface GameTime {

    int getAllSecond();

    /**
     */
    int getYear();
    /**
     */
    int getDay();

    int getHour();

    int getMinute();

    int getSecond();

    /**
     * @return 1 白天 0 夜晚
     */
    int getState();

    /**
     * 获取时间总运行天数
     */
    int getRunDay();


    /**
     * @param second 现实世界运行的秒钟数
     */
    int addActualSecond(int second);


    /**
     * 根据当前的虚拟时间
     * @param second 虚拟时间
     * @return 新建的GameTime对象
     */
    GameTime getVirtualGameTime(int second);


    GameTime copy();

    boolean isAfter(GameTime endTime);

    String getGameFormatTime();
}
