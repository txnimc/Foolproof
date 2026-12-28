package toni.foolproof.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Adds the FTB Quests mixins when FTB Quests is installed (they are not listed in the mixin json). Runs before the
 * game's classes may be loaded: nothing here may touch a Minecraft class or one of ours that does.
 */
public final class FoolproofMixinPlugin implements IMixinConfigPlugin {
    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        if (getClass().getClassLoader().getResource("dev/ftb/mods/ftbquests/client/ClientQuestFile.class") != null) {
            mixins.add("ftb.QuestsOpenMixin");
            mixins.add("ftb.OtherButtonsPanelBottomMixin");
        }
        return mixins;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
