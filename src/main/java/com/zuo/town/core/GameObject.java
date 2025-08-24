package com.zuo.town.core;

public interface GameObject {

    void update(GameTime gameTime);



    default void addToGameListener() {
    }

}
