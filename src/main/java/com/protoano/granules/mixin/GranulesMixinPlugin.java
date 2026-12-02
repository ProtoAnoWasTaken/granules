package com.protoano.granules.mixin;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public class GranulesMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".LivingEntityHoneyDrowningMixin")) {
            return !hasNeoForgeBreathingHook(targetClassName);
        }
        if (mixinClassName.endsWith(".PotionStackSizeMixin")) {
            return !hasStackSizeMethod(targetClassName);
        }
        if (mixinClassName.endsWith(".compat.ConnectorPotionStackSizeMixin")) {
            return hasStackSizeMethod(targetClassName);
        }
        if (mixinClassName.contains(".compat.BetterAdvancement")) {
            return FabricLoader.getInstance().isModLoaded("betteradvancements");
        }
        if (mixinClassName.contains(".compat.Effortless")) {
            return FabricLoader.getInstance().isModLoaded("effortlessbuilding");
        }
        if (mixinClassName.contains(".compat.Sophisticated")) {
            return FabricLoader.getInstance().isModLoaded("sophisticatedcore");
        }
        return true;
    }

    private static boolean hasNeoForgeBreathingHook(String targetClassName) {
        try {
            ClassNode targetClass = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            for (var method : targetClass.methods) {
                if (!method.name.equals("baseTick") || !method.desc.equals("()V")) {
                    continue;
                }
                for (var instruction : method.instructions) {
                    if (instruction instanceof MethodInsnNode invocation
                        && invocation.owner.equals("net/neoforged/neoforge/common/CommonHooks")
                        && invocation.name.equals("onLivingBreathe")) {
                        return true;
                    }
                }
            }
            return false;
        } catch (ClassNotFoundException | IOException exception) {
            throw new IllegalStateException("Unable to inspect honey breathing target " + targetClassName, exception);
        }
    }

    private static boolean hasStackSizeMethod(String targetClassName) {
        try {
            ClassNode targetClass = MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            return targetClass.methods.stream().anyMatch(method ->
                method.name.equals("getMaxStackSize") && method.desc.equals("()I"));
        } catch (ClassNotFoundException | IOException exception) {
            throw new IllegalStateException("Unable to inspect potion stack size target " + targetClassName, exception);
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
