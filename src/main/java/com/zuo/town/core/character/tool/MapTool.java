package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.tool.records.Location;
import com.zuo.town.core.character.tool.records.ResourceTypeResp;
import com.zuo.town.core.character.tool.records.TerrainTypeResp;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.TerrainEnum;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.resource.IResource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@Component
public class MapTool {

    public record GameMapInfoResp(

            @ToolParam(description = "地图大小") GameSizeResp gameSizeResp,

            @ToolParam(description = "资源类型列表") List<ResourceTypeResp> resourceTypeRespList,

            @ToolParam(description = "地形类型列表") List<TerrainTypeResp> terrainList) {

    }



    public record GameSizeResp(int x, int y) {

    }

    public record CellInfoResp(int x, int y, TerrainTypeResp terrainEnum,
                               ResourceTypeResp resource, int remindResourceCount) {

    }


    @Tool(description = "获取游戏信息，包含地图资源类型，地形类型，地图大小等信息")
    public GameMapInfoResp getGameInfo() {
        GameSizeResp mapSize = getMapSize();
        List<ResourceTypeResp> resourceTypeRespList = new ArrayList<>();
        for (IResource.IResourceEnum value : IResource.IResourceEnum.values()) {
            ResourceTypeResp resourceTypeResp = new ResourceTypeResp(value.getCode(), value.getName());
            resourceTypeRespList.add(resourceTypeResp);
        }

        List<TerrainTypeResp> terrainTypeRespList = new ArrayList<>();

        for (TerrainEnum value : TerrainEnum.values()) {
            TerrainTypeResp terrainTypeResp = new TerrainTypeResp(value.getCode(), value.getName());
            terrainTypeRespList.add(terrainTypeResp);
        }
        return new GameMapInfoResp(mapSize, resourceTypeRespList, terrainTypeRespList);
    }

    @Tool(description = "通过资源类型获取地图上某种资源的全部位置")
    public List<CellInfoResp> getAllCellByResourceType(int resourceTypeCode) {
        GameMap gameMap = GameManager.getInstance().getGameMap();

        List<CellInfoResp> result = new ArrayList<>();

        IResource.IResourceEnum byCode = IResource.IResourceEnum.getByCode(resourceTypeCode);

        if (byCode == null) {
            return result;
        }

        Map<String, IGameCell> cells = gameMap.getCells();


        for (IGameCell cell : cells.values()) {
            if (byCode.equals(cell.getResource().getEnum())) {
                CellInfoResp cellInfo = new CellInfoResp(cell.getX(), cell.getY(),
                        new TerrainTypeResp(cell.getTerrain().getCode(), cell.getTerrain().getName()), new ResourceTypeResp(cell.getResource().getCode(), cell.getResource().getResourceName()), cell.getResourceRemindCount());
                result.add(cellInfo);
            }
        }
        return result;
    }



    public GameSizeResp getMapSize() {
        GameMap gameMap = GameManager.getInstance().getGameMap();
        int width = gameMap.getWidth();
        int height = gameMap.getHeight();
        return new GameSizeResp(width, height);
    }



    @Tool
    public CellInfoResp getCellInfo(Location location) {
        IGameCell cell = GameManager.getInstance().getGameMap().getGameCell(location.x(), location.y());
        return new CellInfoResp(location.x(), location.y(),new TerrainTypeResp(cell.getTerrain().getCode(), cell.getTerrain().getName()), new ResourceTypeResp(cell.getResource().getCode(), cell.getResource().getResourceName()), cell.getResourceRemindCount());
    }
}
