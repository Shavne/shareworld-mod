package shareworld.session;

public record Session(String code, String worldFolder, String worldName, int maxPlayers, long ownerPid) {
}
