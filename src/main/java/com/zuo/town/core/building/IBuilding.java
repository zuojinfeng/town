package com.zuo.town.core.building;

import com.zuo.town.core.GameObject;
import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;

import java.util.Map;

public interface IBuilding extends GameObject {

    Integer getId();

    /**
     * 完工
     * @return
     */
    Boolean buildDone();


    /**
     * 获取建筑物所在位置
     */
    IGameCell getGameCell();

    /**
     * 获取建筑物主人
     */
    ICharacter getMaster();

    Integer getState();


    GameTime getStartBuildTime();
    GameTime getEndBuildTime();

    BuildingEnum getBuildingType();


    @Override
    void update(GameTime gameTime);


    void work();



}
