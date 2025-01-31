package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.entity.Side;
import lombok.Getter;
import lombok.Setter;

import java.net.InetAddress;

@Getter
@Setter
public class PlayerInfo {
    private String name;
    private Side side;
    private boolean isReady;

    public PlayerInfo(String name) {
        this.name = name;
        this.side = Side.COUNTER_TERRORIST;
        this.isReady = false;
    }

    public boolean isReady() {
        return isReady;
    }
}