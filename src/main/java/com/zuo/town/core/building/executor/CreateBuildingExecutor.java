package com.zuo.town.core.building.executor;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.building.cmd.CreateBuildingCmd;
import com.zuo.town.core.character.ICharacter;
import org.springframework.stereotype.Component;

@Component
public class CreateBuildingExecutor {

    public void execute(CreateBuildingCmd cmd) {
        GameManager instance = GameManager.getInstance();
        ICharacter iCharacter = instance.getCharacterMap().get(cmd.getCreateCharacterId());

        if (iCharacter == null) {
            throw new IllegalArgumentException("角色不存在");
        }

        int buildingType = cmd.getBuildingType();

    }
}
