package com.zuo.town.core.store.impl;

import com.zuo.town.core.resource.IResource;
import com.zuo.town.core.store.IStore;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 存储实现类
 */
@Data
public class Store implements IStore {
    
    private int size; // 存储总量
    private Map<IResource.IResourceEnum, Integer> resources; // 存储的资源
    
    public Store(int size) {
        this.size = size;
        this.resources = new HashMap<>();
        // 初始化所有资源类型为0
        for (IResource.IResourceEnum resourceEnum : IResource.IResourceEnum.values()) {
            resources.put(resourceEnum, 0);
        }
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public int getResource(IResource.IResourceEnum iResourceEnum) {
        return resources.getOrDefault(iResourceEnum, 0);
    }
    
    /**
     * 添加资源
     */
    public void addResource(IResource.IResourceEnum resourceEnum, int amount) {
        int currentAmount = resources.getOrDefault(resourceEnum, 0);
        resources.put(resourceEnum, currentAmount + amount);
    }
    
    /**
     * 消耗资源
     */
    public boolean consumeResource(IResource.IResourceEnum resourceEnum, int amount) {
        int currentAmount = resources.getOrDefault(resourceEnum, 0);
        if (currentAmount >= amount) {
            resources.put(resourceEnum, currentAmount - amount);
            return true;
        }
        return false;
    }
    
    /**
     * 获取当前存储使用量
     */
    public int getCurrentUsage() {
        return resources.values().stream().mapToInt(Integer::intValue).sum();
    }
    
    /**
     * 检查是否还有空间
     */
    public boolean hasSpace(int amount) {
        return getCurrentUsage() + amount <= size;
    }
}