package me.m56738.easyarmorstands.addon.plotsquared.v6;

import com.plotsquared.bukkit.util.BukkitUtil;
import com.plotsquared.core.PlotAPI;
import com.plotsquared.core.plot.Plot;
import com.plotsquared.core.plot.PlotArea;
import me.m56738.easyarmorstands.addon.api.MessageFormatter;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.paper.api.region.RegionPrivilegeChecker;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class PlotSquaredPrivilegeChecker implements RegionPrivilegeChecker {
    private static final String BYPASS_PERMISSION = "easyarmorstands.plotsquared.bypass";
    private final PlotAPI api;
    private final MessageFormatter messageFormatter;

    public PlotSquaredPrivilegeChecker(MessageFormatter messageFormatter) {
        this.api = new PlotAPI();
        this.messageFormatter = messageFormatter;
    }

    @Override
    public boolean isAllowed(Player player, Location location) {
        com.plotsquared.core.location.Location plotLocation = BukkitUtil.adapt(location);
        PlotArea area = api.getPlotSquared().getPlotAreaManager().getPlotArea(plotLocation);
        if (area == null) {
            // Not in a plot area
            return true;
        }
        Plot plot = area.getPlot(plotLocation);
        if (plot == null) {
            // In a plot area, but not in a plot
            return false;
        }
        // In a plot
        return plot.isAdded(BukkitUtil.adapt(player).getUUID());
    }

    @Override
    public boolean canBypass(Player player) {
        return player.hasPermission(BYPASS_PERMISSION);
    }

    @Override
    public void sendCreateError(Player player, PropertyContainer properties) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.plotsquared.deny-create")));
    }

    @Override
    public void sendDestroyError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.plotsquared.deny-destroy")));
    }

    @Override
    public void sendEditError(Player player, Element element) {
        player.sendMessage(messageFormatter.error(Component.translatable("easyarmorstands.error.plotsquared.deny-select")));
    }
}
