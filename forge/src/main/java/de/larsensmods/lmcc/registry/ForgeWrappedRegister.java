package de.larsensmods.lmcc.registry;

import de.larsensmods.lmcc.LMCCConstants;
import de.larsensmods.lmcc.api.registry.DeferredSupplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

import java.util.function.Supplier;

public class ForgeWrappedRegister<T> implements IWrappedRegister<T> {

    private final String modID;
    private final DeferredRegister<T> register;
    private final Registry<T> registry;
    private final IForgeRegistry<T> forgeRegistry;

    public ForgeWrappedRegister(String modID, ResourceKey<Registry<T>> registryKey) {
        this.modID = modID;

        LMCCConstants.LOG.info("Creating wrapped register for {}", registryKey);

        IForgeRegistry<T> forgeReg = RegistryManager.ACTIVE.getRegistry(registryKey);
        if(forgeReg == null){
            LMCCConstants.LOG.info("No forge registry found, using vanilla registry for {}", registryKey);
            this.register = DeferredRegister.create(registryKey, modID);
            this.registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(registryKey.location());
            this.forgeRegistry = null;
        }else {
            LMCCConstants.LOG.info("Forge registry found, using forge registry for {}", registryKey);
            this.register = DeferredRegister.create(forgeReg, modID);
            this.registry = null;
            this.forgeRegistry = forgeReg;
        }
    }

    @Override
    public <O extends T> DeferredSupplier<O> register(String name, Supplier<? extends O> supplier) {
        return new ForgeSupplier<>(this.register.register(name, supplier), this.registry, this.forgeRegistry, this.register.getRegistryKey(), new ResourceLocation(modID, name));
    }

    @Override
    public void register() {
        this.register.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
