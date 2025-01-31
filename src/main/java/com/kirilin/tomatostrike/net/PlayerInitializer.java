package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.entity.Player;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class PlayerInitializer {

    private PlayerInfo mainPlayerInfo;
    private List<PlayerInfo> players;
    private GameClient gameClient;

    public List<Player> initializePlayers() {
        List<Player> definedPlayers = new ArrayList<>();

        for (PlayerInfo playerInfo : players) {
            definedPlayers.add(new Player(playerInfo.getSide(), playerInfo.getName()));
        }
        return definedPlayers;
    }

    public Player initializeMainPlayer() {
        return new Player(mainPlayerInfo.getSide(), mainPlayerInfo.getName());
    }

    public GameClient initializeGameClient() {
        return gameClient;
    }
}
