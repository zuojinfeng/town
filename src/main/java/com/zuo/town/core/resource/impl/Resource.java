package com.zuo.town.core.resource.impl;

import com.zuo.town.core.resource.IResource;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 资源实现类
 */
@Data
@AllArgsConstructor
public class Resource implements IResource {
    
    private IResourceEnum resourceType;
    
    @Override
    public String getResourceName() {
        return resourceType.getName();
    }

    @Override
    public IResourceEnum getEnum() {
        return resourceType;
    }

    @Override
    public int getCode() {
        return resourceType.getCode();
    }
}