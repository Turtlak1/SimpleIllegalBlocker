package com.sib.punishment;
public final class MuteCommand implements PunishmentCommand {
    @Override public void execute(String player, int hours, String word) {}
    @Override public String getType() { return "mute"; }
}
