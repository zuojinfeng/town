package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.impl.BuildBuildingTask;
import com.zuo.town.core.character.tool.records.ResourceTypeResp;
import com.zuo.town.core.character.tool.records.TerrainTypeResp;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.TerrainEnum;
import com.zuo.town.core.resource.IResource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BuildingTool {

    public static Object lock = new Object();


    public record BuildTypeResp(
            @ToolParam(description = "建筑编码") int code,
            @ToolParam(description = "建筑花费")Map<ResourceTypeResp, Integer> coast,
            @ToolParam(description = "建筑效果")String effectDescription,
            @ToolParam(description = "地形限制") TerrainTypeResp terrainTypeResp) {
    }

    public record BuildReq(
            @ToolParam(description = "建筑编码") int code
    ){

    }

    @Tool(description = "获取建造建筑信息")
    public List<BuildTypeResp> getBuilding() {
        List<BuildTypeResp> buildingList = new ArrayList<>();
        
        for (BuildingEnum value : BuildingEnum.values()) {
            Integer code = value.getCode();
            String name = value.getName();
            IBuildingModel modelByBuildingEnum = BuildingEnum.getModelByBuildingEnum(value);

            Map<IResource.IResourceEnum, Integer> createCoast = modelByBuildingEnum.getCreateCoast();
            
            // 转换资源花费为响应格式
            Map<ResourceTypeResp, Integer> coastMap = new HashMap<>();
            for (Map.Entry<IResource.IResourceEnum, Integer> entry : createCoast.entrySet()) {
                IResource.IResourceEnum resourceEnum = entry.getKey();
                ResourceTypeResp resourceTypeResp = new ResourceTypeResp(
                    resourceEnum.getCode(),
                    resourceEnum.getName()
                );
                coastMap.put(resourceTypeResp, entry.getValue());
            }
            
            // 获取地形限制信息（简化处理）
            String effectDescription = "生产" + name + "的特殊效果";
            
            // 创建地形限制信息（这里简化处理）
            TerrainEnum terrain = modelByBuildingEnum.getTerrain();
            TerrainTypeResp terrainTypeResp = new TerrainTypeResp(terrain.getCode(), terrain.getName());
            
            BuildTypeResp buildTypeResp = new BuildTypeResp(
                code,
                coastMap,
                effectDescription,
                terrainTypeResp
            );
            
            buildingList.add(buildTypeResp);
        }
        
        return buildingList;
    }


    @Tool(description = "在当前位置建造某个建筑", returnDirect = true)
    public void build(BuildReq req) {
        ICharacter iCharacter = CharacterThreadLocal.get();
        if (iCharacter == null) {
            System.err.println("无法获取当前角色");
            return;
        }

        GameManager gameManager = GameManager.getInstance();
        ConcurrentHashMap<String, IBuilding> buildingMap = gameManager.getBuildingMap();
        Collection<IBuilding> values = buildingMap.values();
        
        try {
            IBuildingModel modelByBuildingEnum = BuildingEnum.getModelByBuildingEnum(req.code);
            Map<IResource.IResourceEnum, Integer> createCoast = modelByBuildingEnum.getCreateCoast();
            
            // 获取建筑名称
            BuildingEnum buildingEnum = BuildingEnum.getBuildingByCode(req.code);
            String buildingName = buildingEnum.getName();
            
            // 记录尝试建造日志
            StringBuilder costDesc = new StringBuilder();
            for (Map.Entry<IResource.IResourceEnum, Integer> entry : createCoast.entrySet()) {
                costDesc.append(entry.getKey().getName()).append(":").append(entry.getValue()).append(" ");
            }
            iCharacter.addLog(String.format("尝试在 (%d,%d) 建造 %s 需要花费 %s", 
                iCharacter.getCell().getX(), iCharacter.getCell().getY(), buildingName, costDesc.toString().trim()));

            synchronized (lock) {
                // 检查当前位置是否已有建筑
                for (IBuilding value : values) {
                    IGameCell gameCell = value.getGameCell();
                    if (gameCell.equals(iCharacter.getCell())) {
                        iCharacter.addLog(String.format("建造 %s, 失败了，因为这个地区已经有建筑了", buildingName));
                        return;
                    }
                }
                
                // 检查地形是否合适
                if (!modelByBuildingEnum.buildingAble(iCharacter.getCell().getX(), iCharacter.getCell().getY())) {
                    iCharacter.addLog(String.format("建造 %s, 失败了，因为地形不合适", buildingName));
                    return;
                }

                // 检查并消耗资源
                Boolean coasted = iCharacter.coastResource(createCoast);
                if (!coasted) {
                    iCharacter.addLog(String.format("建造 %s, 失败了，因为资源不足", buildingName));
                    return;
                }

                // 创建建筑实例
                IBuilding iBuilding = modelByBuildingEnum.createInstance(iCharacter);
                gameManager.getBuildingMap().put(iBuilding.getId().toString(), iBuilding);
                
                // 创建建造任务
                BuildBuildingTask buildingTask = new BuildBuildingTask(
                    20, // 20分钟建造时间
                    gameManager.getGameTime().copy(), 
                    iCharacter.getId(),
                    buildingEnum,
                    (com.zuo.town.core.map.impl.GameCell) iCharacter.getCell()
                );
                
                iCharacter.appendTask(buildingTask);
                iCharacter.addLog(String.format("成功开始建造 %s，预计需薘20分钟", buildingName));
            }
        } catch (Exception e) {
            iCharacter.addLog("建造失败：" + e.getMessage());
            System.err.println("建造失败: " + e.getMessage());
        }
    }

}
