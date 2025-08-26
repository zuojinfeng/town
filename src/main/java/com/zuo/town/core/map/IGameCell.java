package com.zuo.town.core.map;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.resource.IResource;

public interface IGameCell extends GameObject {

    /**
     * x坐标位置
     */
    int getX();

    /**
     * Y坐标位置
     */
    int getY();

    /**
     * 资源类型
     */
    IResource getResource();

    /**
     * 资源剩余数量
     */
    Integer getResourceRemindCount();

    /**
     * 获取地形
     */
    TerrainEnum getTerrain();



    /**
     * 草地 无
     * 山地 无
     * 森林 每秒增加 1 木头
     */
    @Override
    void update(GameTime gameTime);

    boolean moveAble();
}
