package com.github.theredbrain.npchousing.config;

import com.github.theredbrain.npchousing.NPCHousing;
import me.fzzyhmstrs.fzzy_config.annotations.Comment;
import me.fzzyhmstrs.fzzy_config.config.Config;

public class ServerConfig extends Config {

    public ServerConfig() {
        super(NPCHousing.identifier("server"));
    }

    @Comment("Globally enables/disables debug logging. When set to false, no debug logs are send.")
    public boolean enable_debug_logging = false;

    @Comment("Debug log is shown in the server console.")
    public boolean enable_debug_console_logging = true;
    @Comment("Debug messages are send in game.")
    public boolean enable_debug_messages = true;

    @Comment("Enables debug messages for the boss controller block and all corresponding mechanics.")
    public boolean enable_boss_controller_debugging = true;

    @Comment("Enables debug messages for the lootable vault block and all corresponding mechanics.")
    public boolean enable_lootable_vault_debugging = true;

    @Comment("Enables debug messages for the jigsaw placer block and all corresponding mechanics.")
    public boolean enable_jigsaw_placer_debugging = true;

    @Comment("Enables debug messages for the teleporter block and all corresponding mechanics.")
    public boolean enable_teleporter_debugging = true;

    @Comment("Enables debug messages for the various registries.")
    public boolean enable_registry_debugging = true;

}
