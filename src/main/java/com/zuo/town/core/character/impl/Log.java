package com.zuo.town.core.character.impl;

import com.zuo.town.core.character.ILog;
import com.zuo.town.core.time.GameTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Log implements ILog {
    GameTime gameTime;
    String logDesc;

    @Override
    public String toString() {
        return String.format("[%d年%d日%d时%d分] %s", 
            gameTime.getYear(),
            gameTime.getDay(), 
            gameTime.getHour(),
            gameTime.getMinute(),
            logDesc);
    }
}
