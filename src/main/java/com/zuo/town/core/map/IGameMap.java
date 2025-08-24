package com.zuo.town.core.map;

public interface IGameMap {

    /**
     * 获取某个地块的信息
     */
    IGameCell getGameCell(int x, int y);


    /**
     * 创建一个随机地图
     */
    IGameMap getInstance(int x, int y);
}
