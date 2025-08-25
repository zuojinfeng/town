package com.zuo.town.core.map.impl;

import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.resource.impl.Resource;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.TerrainEnum;
import com.zuo.town.core.resource.IResource;
import lombok.Data;

/**
 * 游戏地块实现类
 */
@Data
public class GameCell implements IGameCell {
    
    private int x;
    private int y;
    private IResource resource;
    private Integer resourceRemindCount;
    private TerrainEnum terrain;
    
    public GameCell(int x, int y, TerrainEnum terrain) {
        this.x = x;
        this.y = y;
        this.terrain = terrain;
        this.resourceRemindCount = 0;
        
        // 根据地形设置资源
        switch (terrain) {
            case FOREST:
                this.resource = new Resource(IResource.IResourceEnum.WOOD);
                this.resourceRemindCount = 100; // 森林初始100木头
                break;
            case WETLAND:
                this.resource = new Resource(IResource.IResourceEnum.WATER);
                this.resourceRemindCount = 100; // 水地初始100水
                break;
            case HIGHLAND:
                this.resource = new Resource(IResource.IResourceEnum.STONE);
                this.resourceRemindCount = 100; // 山地初始100石头
                break;
            case GRASSLAND:
            default:
                this.resource = null;
                this.resourceRemindCount = 0;
                break;
        }
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public IResource getResource() {
        return resource;
    }

    @Override
    public Integer getResourceRemindCount() {
        return resourceRemindCount;
    }

    @Override
    public TerrainEnum getTerrain() {
        return terrain;
    }

    @Override
    public void update(GameTime gameTime) {
        // 草地 无
        // 山地 无
        // 森林 每秒增加 1 木头
        if (terrain == TerrainEnum.FOREST && resourceRemindCount < 1000) { // 限制最大1000
            resourceRemindCount += 1;
        }
    }

    @Override
    public void addToGameListener() {
        // 默认实现，可以在需要时扩展
    }
    
    /**
     * 采集资源
     */
    public int harvestResource(int amount) {
        if (resourceRemindCount >= amount) {
            resourceRemindCount -= amount;
            return amount;
        } else {
            int harvested = resourceRemindCount;
            resourceRemindCount = 0;
            return harvested;
        }
    }

    @Override
    public boolean moveAble() {
        return true;
    }
}