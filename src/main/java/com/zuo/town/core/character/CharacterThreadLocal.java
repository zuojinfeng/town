package com.zuo.town.core.character;

import com.zuo.town.core.character.impl.Character;

public class CharacterThreadLocal {

    private static final  ThreadLocal<ICharacter> characterThreadLocal = new ThreadLocal<>();


    public static ICharacter get() {
        return characterThreadLocal.get();
    }

    public static void set(ICharacter value) {
        characterThreadLocal.set(value);
    }

    public static void remove() {
        characterThreadLocal.remove();
    }
}
