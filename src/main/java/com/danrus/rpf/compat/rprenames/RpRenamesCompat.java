package com.danrus.rpf.compat.rprenames;

import com.danrus.rpf.Rpf;
import com.danrus.rpf.compat.RpfCompatInitializer;
import com.hiword9.rprenames.api.ext.renames_manager.parser.Parser;
import com.hiword9.rprenames.mod.RPRenames;
import com.hiword9.rprenames.mod.Settings;
import java.util.List;

public class RpRenamesCompat implements RpfCompatInitializer {

    public void init() {
        // RPRenames reads its config dir in static init; set it before touching RPRenames.
        Settings.setConfigDir(Rpf.getConfigPath());

        // Swap RPRenames' item model parser in place, so its own reload clears and re-parses
        // with RPF layers in one pass instead of racing a parse injected from model baking.
        List<Parser> parsers = RPRenames.updatableRenamesManager.parsers();
        RpfParser parser = new RpfParser(RPRenames.updatableRenamesManager);
        int index = parsers.indexOf(RPRenames.itemModelParser);
        if (index >= 0) {
            parsers.set(index, parser);
        } else {
            parsers.add(parser);
        }
    }
}
