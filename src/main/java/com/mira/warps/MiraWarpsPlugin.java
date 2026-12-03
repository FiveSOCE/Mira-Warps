package com.mira.warps;

import com.mira.warps.gui.WarpGuiListener;
import com.mira.warps.gui.WarpGuiService;
import com.mira.warps.listener.WarpCommandBridgeListener;
import com.mira.warps.listener.SpawnFeatureListener;
import net.ess3.api.IEssentials;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class MiraWarpsPlugin extends JavaPlugin {
    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacyAmpersand();
    private static final String CHAT_PREFIX = "&5&lValkyria &8&l>> &r";

    @Override
    public void onEnable() {
        saveDefaultConfig();

        Plugin essentialsPlugin = getServer().getPluginManager().getPlugin("Essentials");
        if (!(essentialsPlugin instanceof IEssentials essentials)) {
            getLogger().severe("EssentialsX 2.22.0+ is required. Disabling ValkyriaWarps.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        WarpGuiService gui = new WarpGuiService(this, essentials);

        getServer().getPluginManager().registerEvents(new WarpGuiListener(gui), this);
        getServer().getPluginManager().registerEvents(new WarpCommandBridgeListener(gui), this);
        getServer().getPluginManager().registerEvents(new SpawnFeatureListener(this, essentials), this);

        PluginCommand command = getCommand("valkyriawarps");
        if (command != null) {
            command.setExecutor((sender, cmd, label, args) -> {
                if (!(sender instanceof org.bukkit.entity.Player player)) {
                    sender.sendMessage(LEGACY.deserialize(
                            CHAT_PREFIX + "&cValkyriaWarps can only be opened by a player."));
                    return true;
                }
                gui.open(player);
                return true;
            });
        }

        getLogger().info("ValkyriaWarps v" + getPluginMeta().getVersion()
                + " enabled with " + gui.warpNames().size()
                + " Essentials warp(s). Successful teleports are visualized by MiraCosmetics when installed.");
    }

    public void validateSeasonReset(String target,String season)throws Exception{
        if(!"PLAYER_WARPS".equals(target)||season==null||!season.matches("[A-Za-z0-9_-]{1,48}")||!org.bukkit.Bukkit.isPrimaryThread()||!getServer().getOnlinePlayers().isEmpty())throw new IllegalStateException("Invalid seasonal reset");
        var ess=(IEssentials)getServer().getPluginManager().getPlugin("Essentials");
        if(ess==null||!((Plugin)ess).isEnabled())throw new IllegalStateException("Essentials unavailable");
        if(!getConfig().getBoolean("seasonal-reset.confirm-warp-classification",false))throw new IllegalStateException("Explicitly classify player-created warps in config first");
        ess.getWarps().getClass().getMethod("removeWarp",String.class);
        for(String w:getConfig().getStringList("seasonal-reset.player-warps")){
            if(w.equalsIgnoreCase("spawn")||w.equalsIgnoreCase("resetvault")||getConfig().getStringList("seasonal-reset.protected-warps").stream().anyMatch(x->x.equalsIgnoreCase(w)))throw new IllegalStateException("Protected warp: "+w);
        }
    }
    public void resetSeasonData(String target,String season)throws Exception{
        validateSeasonReset(target,season);
        var ess=(IEssentials)getServer().getPluginManager().getPlugin("Essentials");
        var warps=ess.getWarps();
        for(String w:getConfig().getStringList("seasonal-reset.player-warps")){
            if(warps.getList().stream().anyMatch(x->x.equalsIgnoreCase(w)))warps.getClass().getMethod("removeWarp",String.class).invoke(warps,w);
            if(warps.getList().stream().anyMatch(x->x.equalsIgnoreCase(w)))throw new IllegalStateException("Warp remains: "+w);
        }
    }
}
