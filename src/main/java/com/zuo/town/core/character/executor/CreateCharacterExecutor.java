package com.zuo.town.core.character.executor;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.cmd.CreateCharacterCmd;
import com.zuo.town.core.character.impl.Character;
import com.zuo.town.core.map.IGameCell;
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
        
        // 验证位置信息
        GameManager gameManager = GameManager.getInstance();
        if (!gameManager.getGameMap().isValidCoordinate(cmd.getX(), cmd.getY())) {
            throw new IllegalArgumentException("无效的坐标位置: (" + cmd.getX() + "," + cmd.getY() + ")");
        }
        
        // 创建角色实例
        Character character = new Character(cmd.getName(), cmd.getBirthdate(), cmd.getBalance());
        
        // 设置角色位置
        IGameCell targetCell = gameManager.getGameMap().getGameCell(cmd.getX(), cmd.getY());
        if (targetCell != null) {
            character.setCell(targetCell);
        }
        
        // 添加到游戏管理器
        gameManager.addCharacter(character);
        
        return character;
    }
}
