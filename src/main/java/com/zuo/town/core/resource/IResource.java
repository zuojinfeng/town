package com.zuo.town.core.resource;

import lombok.AllArgsConstructor;
import lombok.Getter;

public interface IResource {

    @AllArgsConstructor
    @Getter
    enum IResourceEnum {
        WOOD(1, "木头"),
        WATER(2, "水"),
        STONE(3, "石头"),
        FOOD(4, "食物");
        private final Integer code;
        private final String name;

        public static IResourceEnum getByCode(int resourceTypeCode) {
            for (IResourceEnum value : values()) {
                if (value.getCode() == resourceTypeCode) {
                    return value;
                }
            }
            return null;
        }
    }

    String getResourceName();


    IResourceEnum getEnum();

    int getCode();
}
