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
    
    /**
     * 创建Builder实例
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Builder模式实现
     */
    public static class Builder {
        private CreateBuildingCmd cmd = new CreateBuildingCmd();
        
        public Builder setCreateCharacterId(int createCharacterId) {
            cmd.createCharacterId = createCharacterId;
            return this;
        }
        
        public Builder setBuildingType(int buildingType) {
            cmd.buildingType = buildingType;
            return this;
        }
        
        public Builder setPosition(int x, int y) {
            cmd.x = x;
            cmd.y = y;
            return this;
        }
        
        public Builder setX(int x) {
            cmd.x = x;
            return this;
        }
        
        public Builder setY(int y) {
            cmd.y = y;
            return this;
        }
        
        public CreateBuildingCmd build() {
            return cmd;
        }
    }
}
