package dev.tastypommeslul.hardcorefix;

import com.google.gson.annotations.SerializedName;

public class HardcoreFixConfig {
    @SerializedName("death_ban_message")
    public String deathBanMessage = "You died in hardcore and were banned!";

    @SerializedName("hardcore_action")
    public HardcoreAction hardcoreAction = HardcoreAction.SPECTATOR;

    public enum HardcoreAction { SPECTATOR, BAN }
}
