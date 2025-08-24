package com.zuo.town.core.building.cmd;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建建筑命令
 * 使用Builder模式构建
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBuildingCmd {
    private int createCharacterId;  // 创建者角色ID
    private int buildingType;       // 建筑类型代码
    private int x;                  // X坐标
    private int y;                  // Y坐标

    /**
     * Builder模式构建器
     */
    public static class Builder {
        private int createCharacterId;
        private int buildingType;
        private int x;
        private int y;

        public Builder setCreateCharacterId(int createCharacterId) {
            this.createCharacterId = createCharacterId;
            return this;
        }

        public Builder setBuildingType(int buildingType) {
            this.buildingType = buildingType;
            return this;
        }

        public Builder setPosition(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder setX(int x) {
            this.x = x;
            return this;
        }

        public Builder setY(int y) {
            this.y = y;
            return this;
        }

        public CreateBuildingCmd build() {
            return new CreateBuildingCmd(createCharacterId, buildingType, x, y);
        }
    }

    /**
     * 创建 Builder 实例
     */
    public static Builder builder() {
        return new Builder();
    }
}
