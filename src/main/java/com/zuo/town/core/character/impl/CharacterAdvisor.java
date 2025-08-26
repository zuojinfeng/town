package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.ICharacter;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

public class CharacterAdvisor implements CallAdvisor {

    private Integer characterId;


    public CharacterAdvisor(Integer characterId) {
        this. characterId = characterId;
    }


    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        ICharacter iCharacter = GameManager.getInstance().getCharacterMap().get(characterId);



        return callAdvisorChain.nextCall(chatClientRequest);
    }

    @Override
    public String getName() {
        return "chatAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
