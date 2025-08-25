package com.zuo.town.core.character.impl;

import com.zuo.town.core.GameManager;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ITask;
import com.zuo.town.core.map.IGameCell;
import com.zuo.town.core.map.impl.GameMap;
import com.zuo.town.core.time.GameTime;

public class MovingTask  extends AbstractTask{

    private Integer characterId;
    private IGameCell startCell;
    private IGameCell targetCell;

    public MovingTask(int allTime, GameTime startTime, Integer characterId, IGameCell startCell, IGameCell targetCell) {
        super(allTime, startTime);
        this.characterId = characterId;
        this.startCell = startCell;
        this.targetCell = targetCell;

    }


    @Override
    public Integer getTaskingType() {
        return ITask.MOVING;
    }

    @Override
    public String call() {
        ICharacter iCharacter = GameManager.getInstance().getCharacterMap().get(characterId);
        iCharacter.moveTo(targetCell.getX(), targetCell.getY());
        GameMap gameMap = GameManager.getInstance().getGameMap();
        iCharacter.addLog(String.format("已经移动到 (%s,%s)",  targetCell.getX(), targetCell.getY()));
        return String.format(" %s已经移动到 (%s,%s)", iCharacter.getName(), targetCell.getX(), targetCell.getY());
    }

    public IGameCell getStartCell() {
        return startCell;
    }

    public IGameCell getTargetCell() {
        return targetCell;
    }
}
