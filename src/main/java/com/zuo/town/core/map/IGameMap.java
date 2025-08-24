package com.zuo.town.core.map;

import com.zuo.town.core.building.IBuilding;

import java.util.List;

public interface IGameMap {

    /**
     * 获取某个地块的信息
     */
    IGameCell getGameCell(int x, int y);
}
