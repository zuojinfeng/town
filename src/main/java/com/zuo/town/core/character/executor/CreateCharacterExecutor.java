package com.zuo.town.core.character.executor;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.cmd.CreateCharacterCmd;
import com.zuo.town.core.character.impl.Character;
import org.springframework.stereotype.Service;

@Service
public class CreateCharacterExecutor {
    public ICharacter execute(CreateCharacterCmd cmd) {
        // 验证参数
        if (cmd == null) {
            throw new IllegalArgumentException("创建角色命令不能为空");
        }
        
        if (cmd.getName() == null || cmd.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("角色名称不能为空");
        }
        
        // 创建角色实例
        Character character = new Character(cmd.getName(), cmd.getBirthdate(), cmd.getBalance());
        GameManager.getInstance().addCharacter(character);
        return character;
    }
}
