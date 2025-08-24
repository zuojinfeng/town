package com.zuo.town.core;

import com.zuo.town.core.time.GameTime;

public interface GameObject {

    void update(GameTime gameTime);



    default void addToGameListener() {
    }

}
