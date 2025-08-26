package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.dto.CharacterInfoDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserInfoTool {

    public record ExploitCurrentCellResourceReq(int count) {

    }



    @Tool
    public CharacterInfoDTO getUserInfo() {
        ICharacter iCharacter = CharacterThreadLocal.get();
        CharacterInfoDTO dto = new CharacterInfoDTO();
        
        // 基本信息
        dto.setId(iCharacter.getId());
        dto.setName(iCharacter.getName());
        dto.setBirthdate(null); // Character类中没有提供birthdate的getter，暂时设为null
        
        // 状态信息
        dto.setBalance(iCharacter.getBalance());
        dto.setHealth(iCharacter.health());
        dto.setFullness(iCharacter.getFullness());
        
        // 位置信息
        dto.setCell(iCharacter.getCell());
        if (iCharacter.getCell() != null) {
            dto.setTerrainType(iCharacter.getCell().getTerrain().getName());
            
            // 当前位置的资源信息
            if (iCharacter.getCell().getResource() != null && iCharacter.getCell().getResourceRemindCount() > 0) {
                dto.setLocationResource(iCharacter.getCell().getResource().getResourceName());
                dto.setLocationResourceCount(iCharacter.getCell().getResourceRemindCount());
            } else {
                dto.setLocationResource(null);
                dto.setLocationResourceCount(0);
            }
        }
        
        // 背包资源信息
        Map<com.zuo.town.core.resource.IResource.IResourceEnum, Integer> resourceMap = new java.util.HashMap<>();
        for (com.zuo.town.core.resource.IResource.IResourceEnum resourceEnum : com.zuo.town.core.resource.IResource.IResourceEnum.values()) {
            int amount = iCharacter.getResourceRemind(resourceEnum);
            resourceMap.put(resourceEnum, amount);
        }
        dto.setResources(resourceMap);
        
        // 当前任务信息
        if (iCharacter.getCurrentTask() != null) {
            dto.setCurrentTaskType(iCharacter.getCurrentTask().getTaskingType());
            if (iCharacter.getCurrentTask().getTaskingType().equals(com.zuo.town.core.character.ITask.MOVING)) {
                dto.setTaskStatus("移动中");
            } else {
                dto.setTaskStatus("执行中");
            }
        } else {
            dto.setCurrentTaskType(null);
            dto.setTaskStatus("空闲，可以接受新任务");
        }
        
        // 最近日志信息
        dto.setRecentLogs(iCharacter.getRecentLogs(10)); // 获取最近10条日志
        
        // 记录日志
        iCharacter.addLog("我查看了一下我的信息");

        return dto;
    }


    @Tool
    public void exploitCurrentCellResource(ExploitCurrentCellResourceReq req){
        ICharacter iCharacter = CharacterThreadLocal.get();


    }



}
