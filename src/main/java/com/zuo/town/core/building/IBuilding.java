package com.zuo.town.core.building;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;

import java.util.Map;

public interface IBuilding extends GameObject {

    /**
     * 获取建筑物所在位置
     */
    IGameCell getGameCell();


    /**
     * 获取建筑物主人
     */
    ICharacter getMaster();


    /**
     * 建造花费
     */
    Map<IResource.IResourceEnum, Integer> getCreateCoast();


    @Override
    void update(GameTime gameTime);
}
