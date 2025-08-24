package com.zuo.town.example;

import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.building.cmd.CreateBuildingCmd;
import com.zuo.town.core.building.executor.CreateBuildingExecutor;
import com.zuo.town.core.resource.IResource;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Map;

/**
 * 建筑模型使用示例
 * 演示如何使用建筑系统创建不同类型的建筑
 */
public class BuildingModelExample {
    
    public static void demonstrateBuildingModels() {
        System.out.println("=== 建筑模型功能演示 ===\n");
        
        // 1. 演示各种建筑模型的基本信息
        demonstrateBuildingTypes();
        
        // 2. 演示建筑建造条件检查
        demonstrateBuildingConditions();
        
        // 3. 演示Builder模式创建建筑命令
        demonstrateBuilderPattern();
        
        System.out.println("\n=== 演示完成 ===");
    }
    
    /**
     * 演示各种建筑类型的基本信息
     */
    private static void demonstrateBuildingTypes() {
        System.out.println("1. 建筑类型和花费:");
        
        for (BuildingEnum buildingType : BuildingEnum.values()) {
            System.out.println("- " + buildingType.getName() + " (" + buildingType.getType() + "):");
            System.out.println("  代码: " + buildingType.getCode());
            
            IBuildingModel model = BuildingEnum.getModelByBuildingEnum(buildingType);
            Map<IResource.IResourceEnum, Integer> cost = model.getCreateCoast();
            
            System.out.print("  建造花费: ");
            for (Map.Entry<IResource.IResourceEnum, Integer> entry : cost.entrySet()) {
                System.out.print(entry.getKey().getName() + "×" + entry.getValue() + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
    
    /**
     * 演示建筑建造条件检查
     */
    private static void demonstrateBuildingConditions() {
        System.out.println("2. 建筑建造条件演示:");
        System.out.println("注意：以下测试需要GameManager已初始化并有地图数据");
        
        // 获取各种建筑模型
        IBuildingModel farmModel = BuildingEnum.getModelByBuildingEnum(BuildingEnum.FARM);
        IBuildingModel houseModel = BuildingEnum.getModelByBuildingEnum(BuildingEnum.HOUSE);
        IBuildingModel mineModel = BuildingEnum.getModelByBuildingEnum(BuildingEnum.MINE);
        IBuildingModel warehouseModel = BuildingEnum.getModelByBuildingEnum(BuildingEnum.WAREHOUSE);
        
        // 测试不同位置的建造条件（这里只是示例，实际需要有效的地图数据）
        int testX = 10, testY = 10;
        
        System.out.println("- 农场在位置(" + testX + "," + testY + ")的建造条件: 需要草地地形");
        System.out.println("- 房屋在位置(" + testX + "," + testY + ")的建造条件: 需要草地或森林地形");
        System.out.println("- 矿场在位置(" + testX + "," + testY + ")的建造条件: 需要山地地形");
        System.out.println("- 仓库在位置(" + testX + "," + testY + ")的建造条件: 需要草地或森林地形");
        System.out.println();
    }
    
    /**
     * 演示Builder模式创建建筑命令
     */
    private static void demonstrateBuilderPattern() {
        System.out.println("3. Builder模式创建建筑命令:");
        
        // 使用Builder模式创建不同的建筑命令
        CreateBuildingCmd farmCmd = CreateBuildingCmd.builder()
                .setCreateCharacterId(1)
                .setBuildingType(BuildingEnum.FARM.getCode())
                .setPosition(5, 5)
                .build();
        
        CreateBuildingCmd houseCmd = CreateBuildingCmd.builder()
                .setCreateCharacterId(1)
                .setBuildingType(BuildingEnum.HOUSE.getCode())
                .setX(10)
                .setY(10)
                .build();
        
        CreateBuildingCmd mineCmd = CreateBuildingCmd.builder()
                .setCreateCharacterId(2)
                .setBuildingType(BuildingEnum.MINE.getCode())
                .setPosition(15, 20)
                .build();
        
        // 显示创建的命令
        System.out.println("- 农场建造命令: 角色" + farmCmd.getCreateCharacterId() + 
                          " 在位置(" + farmCmd.getX() + "," + farmCmd.getY() + ") 建造 " +
                          BuildingEnum.getBuildingByCode(farmCmd.getBuildingType()).getName());
        
        System.out.println("- 房屋建造命令: 角色" + houseCmd.getCreateCharacterId() + 
                          " 在位置(" + houseCmd.getX() + "," + houseCmd.getY() + ") 建造 " +
                          BuildingEnum.getBuildingByCode(houseCmd.getBuildingType()).getName());
        
        System.out.println("- 矿场建造命令: 角色" + mineCmd.getCreateCharacterId() + 
                          " 在位置(" + mineCmd.getX() + "," + mineCmd.getY() + ") 建造 " +
                          BuildingEnum.getBuildingByCode(mineCmd.getBuildingType()).getName());
        
        System.out.println("\n执行建筑命令示例：");
        System.out.println("CreateBuildingExecutor executor = new CreateBuildingExecutor();");
        System.out.println("boolean success = executor.execute(farmCmd);");
        System.out.println("// 注意：实际执行需要GameManager已初始化且有有效的角色数据");
    }
    
    /**
     * 主方法用于测试
     */
    public static void main(String[] args) {
        demonstrateBuildingModels();
    }
}