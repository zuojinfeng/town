package com.zuo.town.core.character.cmd;


import com.zuo.town.core.time.GameTime;

import java.math.BigDecimal;

/**
 * 使用Builder模式
 */
public class CreateCharacterCmd {
    private String name;
    private GameTime birthdate;
    private BigDecimal balance;
    private int x; // X坐标
    private int y; // Y坐标

    private CreateCharacterCmd(Builder builder) {
        this.name = builder.name;
        this.birthdate = builder.birthdate;
        this.balance = builder.balance;
        this.x = builder.x;
        this.y = builder.y;
    }

    public String getName() {
        return name;
    }

    public GameTime getBirthdate() {
        return birthdate;
    }

    public BigDecimal getBalance() {
        return balance;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private GameTime birthdate;
        private BigDecimal balance;
        private int x;
        private int y;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder birthdate(GameTime birthdate) {
            this.birthdate = birthdate;
            return this;
        }

        public Builder balance(BigDecimal balance) {
            this.balance = balance;
            return this;
        }

        public Builder x(int x) {
            this.x = x;
            return this;
        }

        public Builder y(int y) {
            this.y = y;
            return this;
        }



        public CreateCharacterCmd build() {
            return new CreateCharacterCmd(this);
        }
    }
}
