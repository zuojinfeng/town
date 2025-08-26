package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.BuildingEnum;
import com.zuo.town.core.building.IBuilding;
import com.zuo.town.core.building.IBuildingModel;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.impl.BuildingWorkTask;
import com.zuo.town.core.character.tool.records.ResourceTypeResp;
import com.zuo.town.core.character.tool.records.TerrainTypeResp;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        for (BuildingEnum value : BuildingEnum.values()) {
            Integer code = value.getCode();
            String name = value.getName();
            IBuildingModel modelByBuildingEnum = BuildingEnum.getModelByBuildingEnum(value);

            Map<IResource.IResourceEnum, Integer> createCoast = modelByBuildingEnum.getCreateCoast();



            Set<IResource.IResourceEnum> iResourceEnums = createCoast.keySet();
            for (IResource.IResourceEnum iResourceEnum : iResourceEnums) {

            }
        }
    }


    @Tool(description = "在当前位置建造某个建筑", returnDirect = true)
    public void  build(BuildReq req) {
        ICharacter iCharacter = CharacterThreadLocal.get();

        GameManager gameManager = GameManager.getInstance();
        ConcurrentHashMap<String, IBuilding> buildingMap =
                GameManager.getInstance().getBuildingMap();

        Collection<IBuilding> values = buildingMap.values();
        IBuildingModel modelByBuildingEnum = BuildingEnum.getModelByBuildingEnum(req.code);

        Map<IResource.IResourceEnum, Integer> createCoast = modelByBuildingEnum.getCreateCoast();

        iCharacter.addLog("尝试在 xx 建造 xx 需要花费 xx");


        synchronized (lock) {
            for (IBuilding value : values) {
                IGameCell gameCell = value.getGameCell();
                if (gameCell.equals(iCharacter.getCell())) {
                    iCharacter.addLog("我尝试建造 %s, 失败了，因为这个地区已经有建筑了");
                    return;
                }
            }

            Boolean coasted = iCharacter.coastResource(createCoast);
            iCharacter.addLog("我尝试建造 %s, 失败了，因为资源不足");

            if (coasted) {
                IBuilding iBuilding = modelByBuildingEnum.createInstance(iCharacter);
                gameManager.getBuildingMap().put(iBuilding.getId(), iBuilding);
                iCharacter.appendTask(new BuildingWorkTask(20, gameManager.getGameTime().copy(), iCharacter.getId(), ));
            }

        }




    }

}
