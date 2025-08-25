package com.zuo.town.core.character.tool;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.GameObject;
import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.character.dto.CharacterInfoDTO;
import com.zuo.town.core.character.impl.Character;
import com.zuo.town.core.character.impl.Task;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.time.GameTime;
import lombok.Data;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Component
public class MoveTool {

    /**
     * 计算移动到某个位置需要的时间
     *
     * @param x
     * @param y
     */
    public record MoveReq(int x, int y) {

    }

    public record MoveCalResp(
            @ToolParam(description = "是否可行")
            boolean moveAble,
            @ToolParam(description = "距离")
            double distance,
            @ToolParam(description = "时间")
            int needTime) {
    }


    @Tool(description = "计算前往某个地区需要时间")
    public MoveCalResp moveTime(MoveReq req) {

        int x = req.x;
        int y = req.y;
        IGameCell gameCell = GameManager.getInstance().getGameMap().getGameCell(x, y);

        boolean moveAble = gameCell.moveAble();

        ICharacter character = CharacterThreadLocal.get();
        int currX = character.getCell().getX();
        int currY = character.getCell().getY();

        double distance = Math.sqrt(Math.pow(x - currX, 2) + Math.pow(y - currY, 2)) * 10;

        double v = 2;


        return new MoveCalResp(moveAble, distance, (int)(distance / v));
    }


    @Tool(returnDirect = true)
    public void move(MoveReq moveReq) {

        GameTime gameTime = GameManager.getInstance().getGameTime().copy();
        MoveCalResp moveCalResp = moveTime(moveReq);

        ICharacter iCharacter = CharacterThreadLocal.get();

        Task task = new Task((int) moveCalResp.needTime, gameTime, iCharacter, new Function<ICharacter, String>() {

            @Override
            public String apply(ICharacter character) {
                GameMap gameMap = GameManager.getInstance().getGameMap();
                iCharacter.moveTo(moveReq.x, moveReq.y);
                return String.format(" %s已经移动到 (%s,%s)", iCharacter.getName(), moveReq.x, moveReq.y);
            }
        });

        iCharacter.appendTask(task);


    }


}
