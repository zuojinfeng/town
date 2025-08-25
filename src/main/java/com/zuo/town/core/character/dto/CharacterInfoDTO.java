package com.zuo.town.core.character.dto;

import com.zuo.town.core.character.ITask;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.resource.IResource;
import com.zuo.town.core.time.GameTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Queue;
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
}
