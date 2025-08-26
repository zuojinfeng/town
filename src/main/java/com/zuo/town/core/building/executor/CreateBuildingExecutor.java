package com.zuo.town.core.building.executor;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.building.cmd.CreateBuildingCmd;
import com.zuo.town.core.building.impl.Building;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.impl.Character;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 创建建筑执行器
 */
@Component
public class CreateBuildingExecutor {

    public boolean execute(CreateBuildingCmd cmd) {
        try {
            GameManager instance = GameManager.getInstance();
            if (instance == null) {
                throw new IllegalStateException("游戏管理器未初始化");
            }
            
            // 获取角色
            ICharacter iCharacter = instance.getCharacterMap().get(cmd.getCreateCharacterId());
            if (iCharacter == null) {
                throw new IllegalArgumentException("角色不存在: " + cmd.getCreateCharacterId());
            }
            
            // 获取建筑类型
            BuildingEnum buildingEnum = BuildingEnum.getBuildingByCode(cmd.getBuildingType());
            IBuildingModel buildingModel = BuildingEnum.getModelByBuildingEnum(buildingEnum);
            
            // 检查是否可以建造
            if (!buildingModel.buildingAble(cmd.getX(), cmd.getY())) {
                throw new IllegalArgumentException("该位置不能建造" + buildingEnum.getName() + "：(" + cmd.getX() + "," + cmd.getY() + ")");
            }
            
            // 检查资源是否足够
            Map<IResource.IResourceEnum, Integer> cost = buildingModel.getCreateCoast();
            if (iCharacter instanceof Character) {
                Character character = (Character) iCharacter;
                for (Map.Entry<IResource.IResourceEnum, Integer> entry : cost.entrySet()) {
                    if (character.getResourceRemind(entry.getKey()) < entry.getValue()) {
                        throw new IllegalArgumentException("资源不足：需要" + entry.getValue() + "个" + entry.getKey().getName());
                    }
                }
            }
            
            // 获取建造位置
            IGameCell gameCell = instance.getGameMap().getGameCell(cmd.getX(), cmd.getY());
            if (gameCell == null) {
                throw new IllegalArgumentException("无效的建造位置: (" + cmd.getX() + "," + cmd.getY() + ")");
            }
            
            // 创建建筑实例（这里需要根据具体的建筑类型创建不同的实例）
            Building building = createBuildingInstance(buildingEnum, gameCell, iCharacter);
            
            // 开始建造（消耗资源）
            if (building.startConstruction()) {
                // 将建筑添加到游戏管理器中
                instance.addGameObject(building);
                
                System.out.println("开始建造" + buildingEnum.getName() + "，位置: (" + cmd.getX() + "," + cmd.getY() + ")");
                return true;
            } else {
                throw new RuntimeException("建造失败：资源不足或其他错误");
            }
            
        } catch (Exception e) {
            System.err.println("创建建筑失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 根据建筑类型创建对应的建筑实例
     * 这里可以扩展为工厂模式
     */
    private Building createBuildingInstance(BuildingEnum buildingEnum, IGameCell gameCell, ICharacter master) {
        // 这里简化实现，直接返回一个具体的Building实例
        // 在实际项目中，可以根据不同的建筑类型创建不同的子类
        return new Building(buildingEnum.getType(), gameCell, master) {
            @Override
            public Integer getId() {
                return 0;
            }
            // 匿名内部类实现，满足Building的abstract要求
        };
    }
}
