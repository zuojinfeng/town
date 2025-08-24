package com.zuo.town.core.building.cmd;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
public class CreateBuildingCmd {
    private int createCharacterId;  // 创建者角色ID
    private int buildingType;       // 建筑类型代码
    private int x;                  // X坐标
    private int y;                  // Y坐标
}
