package com.zuo.town.core.map;

public interface IGameMap {

    /**
     * 获取某个地块的信息
     */
    IGameCell getGameCell(int x, int y);

}
