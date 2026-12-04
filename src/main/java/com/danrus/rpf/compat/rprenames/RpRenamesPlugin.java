package com.danrus.rpf.compat.rprenames;

import com.danrus.rpf.compat.RpfCompatPlugin;

public class RpRenamesPlugin extends RpfCompatPlugin {
    @Override
    protected String modId() {
        return "rprenames";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // The mod-loaded predicate is only set in the client entrypoint, after mixins are decided,
        // so check for the target class directly.
        return RpRenamesPlugin.class.getClassLoader()
                .getResource(targetClassName.replace('.', '/') + ".class") != null;
    }
}
