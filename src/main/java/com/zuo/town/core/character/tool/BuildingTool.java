package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.impl.BuildBuildingTask;
import com.zuo.town.core.character.impl.BuildingWorkTask;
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

            @ToolParam(description = "建筑名字") String name,
            @ToolParam(description = "建筑花费")Map<ResourceTypeResp, Integer> coast,
            @ToolParam(description = "建筑效果")String effectDescription,
            @ToolParam(description = "地形限制") TerrainTypeResp terrainTypeResp) {

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("【").append(name).append("】");
            sb.append("(编码:").append(code).append(")\n");
            sb.append("建造花费: ");
            if (coast != null && !coast.isEmpty()) {
                List<String> costItems = new ArrayList<>();
                for (Map.Entry<ResourceTypeResp, Integer> entry : coast.entrySet()) {
                    costItems.add(entry.getKey().name() + "×" + entry.getValue());
                }
                sb.append(String.join(", ", costItems));
            } else {
                sb.append("无花费");
            }
            
            sb.append("\n效果: ").append(effectDescription != null ? effectDescription : "无特殊效果");
            
            if (terrainTypeResp != null) {
                sb.append("\n地形要求: ").append(terrainTypeResp.name());
            }
            
            return sb.toString();
        }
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
                value.getCode(),
                    value.getName(),
                coastMap,
                    value.getDesc(),
                terrainTypeResp
            );
            
            buildingList.add(buildTypeResp);
        }

        // 完善日志记录，显示建筑列表详情
        ICharacter iCharacter = CharacterThreadLocal.get();
        if (iCharacter != null) {
            StringBuilder logBuilder = new StringBuilder();
            logBuilder.append("我查看了建造列表，共有").append(buildingList.size()).append("种建筑可以建造:\n");
            
            for (BuildTypeResp building : buildingList) {
                logBuilder.append("- ").append(building.toString().replace("\n", " | ")).append("\n");
            }
            
            iCharacter.addLog(logBuilder.toString().trim());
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
        ConcurrentHashMap<Integer, IBuilding> buildingMap = gameManager.getBuildingMap();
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
                gameManager.getBuildingMap().put(iBuilding.getId(), iBuilding);
                
                // 创建建造任务
                BuildBuildingTask buildingTask = new BuildBuildingTask(
                    20, // 20分钟建造时间
                    gameManager.getGameTime().copy(),
                        iBuilding.getId(),
                    iCharacter.getId(),
                    buildingEnum,
                    (com.zuo.town.core.map.impl.GameCell) iCharacter.getCell()
                );
                
                iCharacter.appendTask(buildingTask);
                iCharacter.addLog(String.format("成功开始建造 %s 预计结束时间是%s", buildingName, buildingTask.getEndTime().getGameFormatTime()));
            }
        } catch (Exception e) {
            iCharacter.addLog("建造失败：" + e.getMessage());
            System.err.println("建造失败: " + e.getMessage());
        }
    }


    public record BuildingInfo(
            @ToolParam(description = "建筑ID") Integer buildingId,
            @ToolParam(description = "建筑名称") String buildingName,
            @ToolParam(description = "建筑类型编码") Integer buildingTypeCode,
            @ToolParam(description = "建筑状态") String buildingState,
            @ToolParam(description = "建筑位置X") Integer posX,
            @ToolParam(description = "建筑位置Y") Integer posY,
            @ToolParam(description = "建造开始时间") String startBuildTime,
            @ToolParam(description = "建造结束时间") String endBuildTime
    ) {
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("【").append(buildingName).append("】");
            sb.append("(ID:").append(buildingId).append(")\n");
            sb.append("位置: (").append(posX).append(",").append(posY).append(")\n");
            sb.append("状态: ").append(buildingState).append("\n");
            if (startBuildTime != null) {
                sb.append("建造时间: ").append(startBuildTime);
                if (endBuildTime != null) {
                    sb.append(" - ").append(endBuildTime);
                }
            }
            return sb.toString();
        }
    }


    // 获取当前角色的建筑信息
    @Tool(description = "获取我拥有的所有建筑信息")
    public List<BuildingInfo> myBuildingInfo() {
        List<BuildingInfo> myBuildings = new ArrayList<>();
        
        ConcurrentHashMap<Integer, IBuilding> buildingMap = GameManager.getInstance().getBuildingMap();
        ICharacter iCharacter = CharacterThreadLocal.get();
        
        if (iCharacter == null) {
            System.err.println("无法获取当前角色");
            return myBuildings;
        }
        
        Integer characterId = iCharacter.getId();
        
        // 遍历所有建筑，找到属于当前角色的建筑
        for (IBuilding building : buildingMap.values()) {
            if (building.getMaster() != null && building.getMaster().getId().equals(characterId)) {
                // 获取建筑状态描述
                String stateDescription = getBuildingStateDescription(building.getState());
                
                // 获取建筑名称
                String buildingName = building.getBuildingType() != null ? 
                    building.getBuildingType().getName() : "未知建筑";
                
                // 获取时间信息
                String startTimeStr = building.getStartBuildTime() != null ? 
                    building.getStartBuildTime().getGameFormatTime() : null;
                String endTimeStr = building.getEndBuildTime() != null ? 
                    building.getEndBuildTime().getGameFormatTime() : null;
                
                BuildingInfo buildingInfo = new BuildingInfo(
                    building.getId(),
                    buildingName,
                    building.getBuildingType() != null ? building.getBuildingType().getCode() : -1,
                    stateDescription,
                    building.getGameCell() != null ? building.getGameCell().getX() : -1,
                    building.getGameCell() != null ? building.getGameCell().getY() : -1,
                    startTimeStr,
                    endTimeStr
                );
                
                myBuildings.add(buildingInfo);
            }
        }
        
        // 记录日志
        if (myBuildings.isEmpty()) {
            iCharacter.addLog("我查看了我的建筑列表，没有找到任何属于我的建筑");
        } else {
            StringBuilder logBuilder = new StringBuilder();
            logBuilder.append("我查看了我的建筑列表，共有").append(myBuildings.size()).append("个建筑:\n");
            
            for (BuildingInfo building : myBuildings) {
                logBuilder.append("- ").append(building.toString().replace("\n", " | ")).append("\n");
            }
            
            iCharacter.addLog(logBuilder.toString().trim());
        }
        
        return myBuildings;
    }
    
    /**
     * 获取建筑状态描述
     */
    private String getBuildingStateDescription(Integer state) {
        if (state == null) return "未知状态";
        
        switch (state) {
            case 1: return "建造中";
            case 2: return "开放中";
            case 3: return "使用中";
            default: return "未知状态(" + state + ")";
        }
    }

    // 使用当前位置的建筑
    @Tool(description = "使用指定的建筑进行工作", returnDirect = true)
    public void useBuilding(int buildingId) {
        GameManager gameManager = GameManager.getInstance();
        IBuilding building = gameManager.getBuildingMap().get(buildingId);
        ICharacter iCharacter = CharacterThreadLocal.get();
        
        if (iCharacter == null) {
            System.err.println("无法获取当前角色");
            return;
        }
        
        if (building == null) {
            iCharacter.addLog(String.format("使用建筑失败：找不到ID为%d的建筑", buildingId));
            return;
        }
        
        // 检查角色是否在建筑位置
        int characterX = iCharacter.getCell().getX();
        int characterY = iCharacter.getCell().getY();
        int buildingX = building.getGameCell().getX();
        int buildingY = building.getGameCell().getY();
        
        if (characterX != buildingX || characterY != buildingY) {
            iCharacter.addLog(String.format("使用建筑失败：你在(%d,%d)，但建筑在(%d,%d)，位置不匹配", 
                characterX, characterY, buildingX, buildingY));
            return;
        }
        
        // 检查建筑状态
        if (building.getState() == 1) { // 建造中
            iCharacter.addLog(String.format("使用建筑失败：建筑%s仍在建造中，无法使用", 
                building.getBuildingType().getName()));
            return;
        }
        
        // 根据建筑类型确定工作类型
        String workType = determineWorkType(building.getBuildingType());
        int workTime = determineWorkTime(building.getBuildingType());
        
        // 创建建筑工作任务
        BuildingWorkTask workTask = new BuildingWorkTask(
            workTime, // 工作时间（分钟）
            gameManager.getGameTime().copy(), // 开始时间
            iCharacter.getId(), // 角色ID
            building.getId(), // 建筑ID
            workType // 工作类型
        );
        
        // 添加任务到角色的任务队列
        iCharacter.appendTask(workTask);
        
        // 更新建筑状态为使用中
        building.work();
        
        // 记录日志
        iCharacter.addLog(String.format("开始在建筑%s中进行%s工作，预计耗时%d分钟", 
            building.getBuildingType().getName(), workType, workTime));
    }
    
    /**
     * 根据建筑类型确定工作类型
     */
    private String determineWorkType(BuildingEnum buildingType) {
        switch (buildingType) {
            case HOUSE:
                return "休息";
            case FARM:
                return "农业生产";
            case MINE:
                return "采矿";

            default:
                return "通用工作";
        }
    }
    
    /**
     * 根据建筑类型确定工作时间（分钟）
     */
    private int determineWorkTime(BuildingEnum buildingType) {
        switch (buildingType) {
            case HOUSE:
                return 10; // 休息10分钟
            case FARM:
                return 30; // 农业生产顢30分钟
            case MINE:
                return 25; // 采矿25分钟
            default:
                return 15; // 默认15分钟
        }
    }

}
