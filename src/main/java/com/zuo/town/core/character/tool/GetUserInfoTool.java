package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.dto.CharacterInfoDTO;
import com.zuo.town.core.character.impl.Character;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class GetUserInfoTool {

    @Tool
    public CharacterInfoDTO getUserInfo() {

        ICharacter iCharacter = CharacterThreadLocal.get();

        ConcurrentHashMap<Integer, ICharacter> characterMap = GameManager.getInstance().getCharacterMap();

        CharacterInfoDTO characterInfoDTO = new CharacterInfoDTO();

        characterInfoDTO.setId(iCharacter.getId());
        characterInfoDTO.setName(characterInfoDTO.getName());
        characterInfoDTO.setCell(characterInfoDTO.getCell());
        characterInfoDTO.setBalance(characterInfoDTO.getBalance());
        characterInfoDTO.setFullness(characterInfoDTO.getFullness());
        characterInfoDTO.setHealth(characterInfoDTO.getFullness());
        characterInfoDTO.setBirthdate(characterInfoDTO.getBirthdate());
        characterInfoDTO.setResources(characterInfoDTO.getResources());
        return characterInfoDTO;
    }
}
