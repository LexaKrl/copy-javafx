package com.kirilin.tomatostrike.protocol;

import lombok.Getter;

@Getter
public class Protocol {

    public static final String ANGLE = "ANGLE:%s:%s";
    public static final String POSITION = "POSITION:%s:%s:%s";
    public static final String SHOOT = "SHOOT:";
    public static final String DEATH = "DEATH";
    public static final String RESTART_ROUND = "RESTART_ROUND";
    public static final String START = "START";
    public static final String END = "END";

    public static final String CONNECT = "CONNECT";
    public static final String DISCONNECT = "DISCONNECT";

}
