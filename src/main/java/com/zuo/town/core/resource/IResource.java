package com.zuo.town.core.resource;

import lombok.AllArgsConstructor;
import lombok.Getter;

public interface IResource {

    @AllArgsConstructor
    @Getter
    enum IResourceEnum {
        WOOD(1, "木头"),
        WATER(2, "水"),
        STONE(3, "石头");
        private final Integer code;
        private final String name;
    }

    String getResourceName();


}
