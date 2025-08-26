package com.zuo.town.core.character.dto;

import com.zuo.town.core.character.ILog;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import com.zuo.town.core.time.GameTime;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class CharacterInfoDTO {
    private Integer id;
    private String name; // 角色名称
    private GameTime birthdate; // 出生日期
    private BigDecimal balance; // 金钱
    private BigDecimal health; // 健康值 0-100
    private BigDecimal fullness; // 饱腹度 0-100
    private IGameCell cell; // 当前位置
    private Map<IResource.IResourceEnum, Integer> resources; // 私有资源
    private Integer currentTaskType; // 当前任务类型
    private String taskStatus; // 任务状态描述
    private String terrainType; // 地形类型
    private String locationResource; // 位置资源信息
    private Integer locationResourceCount; // 位置资源数量
    private List<ILog> recentLogs; // 最近的日志记录

    @Override
    public String toString() {
        StringBuilder info = new StringBuilder();
        
        // 基本信息
        info.append("=== 角色信息 ===").append("\n");
        info.append("角色名称: ").append(name).append("\n");
        info.append("角色ID: ").append(id).append("\n");
        
        // 状态信息
        info.append("\n=== 状态信息 ===").append("\n");
        info.append("健康值: ").append(health != null ? health.toString() : "0").append("/100.0").append("\n");
        info.append("饱腹度: ").append(fullness != null ? fullness.toString() : "0").append("/100.0").append("\n");
        info.append("金钱: ").append(balance != null ? balance.toString() : "0.00").append("\n");
        
        // 当前任务状态
        info.append("\n=== 任务状态 ===").append("\n");
        if (currentTaskType != null) {
            info.append("当前任务: ").append(getTaskTypeName(currentTaskType)).append("\n");
            info.append("任务状态: ").append(taskStatus != null ? taskStatus : "执行中").append("\n");
        } else {
            info.append("当前任务: 无").append("\n");
            info.append("状态: 空闲，可以接受新任务").append("\n");
        }
        
        // 位置信息
        info.append("\n=== 位置信息 ===").append("\n");
        if (cell != null) {
            info.append("当前位置: (").append(cell.getX()).append(", ").append(cell.getY()).append(")").append("\n");
            info.append("地形类型: ").append(terrainType != null ? terrainType : cell.getTerrain().getName()).append("\n");
            
            // 当前位置的资源信息
            if (locationResource != null && locationResourceCount != null && locationResourceCount > 0) {
                info.append("位置资源: ").append(locationResource)
                    .append(" (剩余: ").append(locationResourceCount).append(")").append("\n");
            } else {
                info.append("位置资源: 无").append("\n");
            }
        } else {
            info.append("当前位置: 未知").append("\n");
        }
        
        // 背包资源信息
        info.append("\n=== 背包资源 ===").append("\n");
        if (resources != null && !resources.isEmpty()) {
            boolean hasResources = false;
            for (Map.Entry<IResource.IResourceEnum, Integer> entry : resources.entrySet()) {
                if (entry.getValue() > 0) {
                    info.append(entry.getKey().getName()).append(": ").append(entry.getValue()).append("\n");
                    hasResources = true;
                }
            }
            if (!hasResources) {
                info.append("背包为空").append("\n");
            }
        } else {
            info.append("背包为空").append("\n");
        }
        
        // 最近日志信息
        info.append("\n=== 最近日志 ===").append("\n");
        if (recentLogs != null && !recentLogs.isEmpty()) {
            int logCount = Math.min(recentLogs.size(), 5); // 最多显示5条日志
            for (int i = recentLogs.size() - logCount; i < recentLogs.size(); i++) {
                ILog log = recentLogs.get(i);
                info.append(log.toString()).append("\n");
            }
        } else {
            info.append("暂无日志记录").append("\n");
        }
        
        return info.toString();
    }
    
    /**
     * 获取任务类型名称
     */
    private String getTaskTypeName(Integer taskType) {
        if (taskType == null) {
            return "未知";
        }

        int MOVING = ITask.MOVING;
        int BUILD_BUILDING = ITask.BUILD_BUILDING;
        int BUILDING_WORKING = ITask.BUILDING_WORKING;
        int EXPLOIT_RESOURCE= ITask.EXPLOIT_RESOURCE;

        if (taskType == BUILD_BUILDING) {
            return "建造建筑";
        }else

        if (taskType == BUILDING_WORKING) {
            return "使用建筑物";
        }else

        if (taskType == EXPLOIT_RESOURCE) {
            return "采集资源";
        }else {
            return "未知任务(" + taskType + ")";
        }
    }
}
