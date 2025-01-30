package com.kirilin.tomatostrike.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Player {

    private Side side;

    private String nickname;

    private Statistics statistics;

    private double angle;

    private Coordinates coordinates;

    private Coordinates center;

    private int hp;

    public Player(Side side, String nickname, double angle, Coordinates coordinates) {
        this.side = side;
        this.nickname = nickname;
        this.angle = angle;
        this.coordinates = coordinates;
        hp = 100;
    }

    public Bullet shoot() {
        return new Bullet(1, 2, 3);
    }

    public enum Side {COUNTER_TERRORIST, TERRORIST}
}

