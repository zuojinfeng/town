package com.zuo.town.core.building.cmd;


import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * TODO 提供構造器模式，
 */

@Data
public class CreateBuildingCmd {
    private int createCharacterId;
    private int buildingType;
    private int x;
    private int y;
}
