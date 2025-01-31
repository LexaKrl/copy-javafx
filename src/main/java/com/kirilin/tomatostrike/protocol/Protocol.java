package com.kirilin.tomatostrike.protocol;

import lombok.Getter;

@Getter
public class Protocol {

    public static final String POSITION = "POSITION:%s:%s:%s:%s"; /* player:x:y:angle */
    public static final String SHOOT = "SHOOT:%s"; /* fact of the shooting */
    public static final String DEATH = "DEATH:%s"; /* fact of the death */
    public static final String HP = "HP:%s:%s";
    public static final String RESTART_ROUND = "RESTART_ROUND";
    public static final String START = "START";

    public static final String CONNECT = "CONNECT:%s";
    public static final String DISCONNECT = "DISCONNECT:%s";

    public static final String CHOOSE_SIDE = "CHOOSE_SIDE:%s:%s";
    public static final String READY = "READY:%s";
    public static final String UNREADY = "UNREADY:%s";

    public static final String CREATE_ROOM = "CREATE_ROOM";
    public static final String SERVER_CONNECT = "CONNECT";
    public static final String SERVER_DISCONNECT = "DISCONNECT";
    public static final String SERVER_CHECK_PLAYERS = "CHECK_PLAYERS";
}
