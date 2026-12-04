package com.danrus.rpf.compat.rprenames;

import com.danrus.rpf.core.load.ModelManagerHooks;
import com.danrus.rpf.core.load.RpfClientItemInfoLoader;
import com.hiword9.rprenames.api.core.renames_manager.RenamesManager;
import com.hiword9.rprenames.mod.impl.rename.ItemModelRename;
import com.hiword9.rprenames.mod.impl.renames_manager.updatable.parser.item_model.ItemModelParser;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;

/**
 * RPF hands vanilla an empty item-info map and keeps every pack layer itself,
 * so the stock RPRenames parser sees nothing. This parses each RPF layer instead.
 */
public class RpfParser extends ItemModelParser {

    public RpfParser(RenamesManager<? super ItemModelRename> renamesManager) {
        super(renamesManager);
    }

    @Override
    public void parse(ResourceManager resourceManager, ProfilerFiller profiler) {
        // Joins the layers of the reload in progress, like the stock parser joins the vanilla future.
        for (RpfClientItemInfoLoader.LoadedClientInfos layer : ModelManagerHooks.currentItemLayers()) {
            this.updateItemAssets(CompletableFuture.completedFuture(layer.contents()));
            super.parse(resourceManager, profiler);
        }
    }
}
