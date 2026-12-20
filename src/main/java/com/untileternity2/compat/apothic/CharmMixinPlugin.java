package com.untileternity2.compat.apothic;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class CharmMixinPlugin implements IMixinConfigPlugin {
    private static final String ATTRIBUTES_LIB = "attributeslib";
    private static final String SUPPORTED_VERSION = "1.3.7";
    private static final String APOTHIC_TARGET = "dev.shadowsoffire.attributeslib.impl.AttributeEvents";

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!APOTHIC_TARGET.equals(targetClassName)) {
            return true;
        }

        LoadingModList loading = LoadingModList.get();
        ModFileInfo mod = loading == null ? null : loading.getModFileById(ATTRIBUTES_LIB);
        return mod != null && mod.getMods().stream().anyMatch(info -> ATTRIBUTES_LIB.equals(info.getModId())
                && SUPPORTED_VERSION.equals(info.getVersion().toString()));
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> ownTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo info) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo info) {
    }
}
