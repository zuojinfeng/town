package com.zuo.town.core.map;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * UI 中使用 背景 颜色区分
 * 地形 草地-绿色， 山地-暗黄色， 水流-蓝色 森林-深绿色
 */
@AllArgsConstructor
@Getter
public enum TerrainEnum {

    GRASSLAND(1, "草地"),
    HIGHLAND(2, "山地"),
    WETLAND(3, "水地"),
    FOREST(4, "森林");



    private final Integer code;

    private final String name;

}
