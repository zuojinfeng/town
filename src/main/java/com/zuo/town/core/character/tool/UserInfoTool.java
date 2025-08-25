package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.dto.CharacterInfoDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserInfoTool {

    public record ExploitCurrentCellResourceReq(int count) {

    }



    @Tool
    public CharacterInfoDTO getUserInfo() {

        ICharacter iCharacter = CharacterThreadLocal.get();
        ConcurrentHashMap<Integer, ICharacter> characterMap = GameManager.getInstance().getCharacterMap();
        CharacterInfoDTO characterInfoDTO = new CharacterInfoDTO();
        characterInfoDTO.setId(iCharacter.getId());
        characterInfoDTO.setName(iCharacter.getName());
        characterInfoDTO.setCell(iCharacter.getCell());
        characterInfoDTO.setBalance(iCharacter.getBalance());
        characterInfoDTO.setFullness(iCharacter.getFullness());
        characterInfoDTO.setHealth(iCharacter.getFullness());
        return characterInfoDTO;
    }


    @Tool
    public void exploitCurrentCellResource(ExploitCurrentCellResourceReq req){
        ICharacter iCharacter = CharacterThreadLocal.get();


    }



}
