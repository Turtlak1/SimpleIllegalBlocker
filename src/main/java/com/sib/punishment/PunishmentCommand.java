package com.sib.punishment;
public sealed interface PunishmentCommand permits BanCommand, TempbanCommand, MuteCommand, KickCommand, CustomCommand {
    void execute(String player, int hours, String word);
    String getType();
}
