package com.zuo.town.core.store;

import com.zuo.town.core.resource.IResource;

public interface IStore {

    /**
     * 可以存储物品的总量
     */
    int getSize();


    /**
     * 获取这个存储单位中某个资源的数量
     */
    int getResource(IResource.IResourceEnum iResourceEnum);

}
