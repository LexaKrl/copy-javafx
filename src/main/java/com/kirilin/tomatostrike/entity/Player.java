package com.kirilin.tomatostrike.entity;

import javafx.scene.image.ImageView;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
public class Player {

    private Side side;

    private String nickname;

    private Statistics statistics;

    private ImageView view;

    private int hp;

    private boolean alive;

    public Player(Side side, String nickname) {
        this.side = side;
        this.nickname = nickname;
        hp = 100;
        this.alive = true;

        defineSide();
    }

    private void defineSide() {
        switch (side) {
            case COUNTER_TERRORIST -> {
                view = new ImageView(Objects.requireNonNull(Player.class.getResource("/img/application/CT.png")).toString());
                view.setFitHeight(171);
                view.setFitWidth(243);
            }
            case TERRORIST -> {
                view = new ImageView(Objects.requireNonNull(Player.class.getResource("/img/application/T.png")).toString());
                view.setFitHeight(164);
                view.setFitWidth(243);
            }
        }
        view.setId(nickname + "View");
        System.out.println(view.getFitWidth() + " " + view.getFitHeight());
        System.out.println(view.getId());
    }
}

