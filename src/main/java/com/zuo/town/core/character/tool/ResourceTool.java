package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.character.impl.ExploitResourceTask;
import com.zuo.town.core.character.tool.records.ResourceTypeResp;
import com.zuo.town.core.character.tool.records.TerrainTypeResp;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.resource.IResource;
import com.zuo.town.core.time.GameTime;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ResourceTool {


    public record ExploitResourceReq(@ToolParam(description = "收集数量") int count) {

    }




    @Tool(description = "通过资源类型获取地图上某种资源的全部位置, 如需获取resourceTypeCode信息可以调取getGameInfo工具")
    public List<MapTool.CellInfoResp> getAllCellByResourceType(int resourceTypeCode) {
        GameMap gameMap = GameManager.getInstance().getGameMap();

        List<MapTool.CellInfoResp> result = new ArrayList<>();

        IResource.IResourceEnum byCode = IResource.IResourceEnum.getByCode(resourceTypeCode);

        if (byCode == null) {
            return result;
        }

        Map<String, IGameCell> cells = gameMap.getCells();


        for (IGameCell cell : cells.values()) {
            if (cell.getResource() == null) {
                continue;
            }

            if (byCode.equals(cell.getResource().getEnum())) {
                MapTool.CellInfoResp cellInfo = new MapTool.CellInfoResp(cell.getX(), cell.getY(),
                        new TerrainTypeResp(cell.getTerrain().getCode(), cell.getTerrain().getName()), new ResourceTypeResp(cell.getResource().getCode(), cell.getResource().getResourceName()), cell.getResourceRemindCount());
                result.add(cellInfo);
            }
        }
        return result;
    }


    @Tool(returnDirect = true, description = "开采当前地块资源")
    public String exploitResource(ExploitResourceReq exploitResourceReq) {
         GameMap gameMap = GameManager.getInstance().getGameMap();

        ICharacter iCharacter = CharacterThreadLocal.get();
        ITask currentTask = iCharacter.getCurrentTask();
        GameTime endTime = null;


        if (currentTask!=null) {
            while (currentTask.hasNextTask()) {
                currentTask = currentTask.getNextTask();
            }
            endTime = currentTask.getEndTime();
        }else {
            endTime = GameManager.getInstance().getGameTime();
        }


        GameTime copy = endTime.copy();


        ExploitResourceTask task = new ExploitResourceTask(exploitResourceReq.count, copy, iCharacter.getId(), iCharacter.getCell(), iCharacter.getCell().getResource().getEnum(), exploitResourceReq.count);
        iCharacter.appendTask(task);
        iCharacter.getCurrentTask();
        return "已经创建了开采任务等待正在开采中....";
    }
}
