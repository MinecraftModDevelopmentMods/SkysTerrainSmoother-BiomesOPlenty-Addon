package zone.moddev.mc.skysterrainsmootherbop;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import zone.moddev.mc.skysterrainsmoother.content.CoarseDirtSlab;

/** Keeps old BOP terrain pieces recoverable and adds the remaining rock mappings. */
@Mod(SkysTerrainSmootherBop.ID)
public final class SkysTerrainSmootherBop {
    public static final String ID = "skysterrainsmootherbop";
    public static final String VERSION = "0.1.3.121012";

    public SkysTerrainSmootherBop(IEventBus modBus) {
        modBus.addListener(this::setup);
    }

    private void setup(FMLCommonSetupEvent event) {
        // Common setup runs in parallel; the core must open its catalogue before we contribute.
        event.enqueueWork(NativeTerrain::register);
    }

    @EventBusSubscriber(modid = ID, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registries {
        private Registries() {
        }

        @SubscribeEvent
        public static void register(RegisterEvent event) {
            event.register(net.minecraft.core.registries.Registries.BLOCK, registry -> {
                // The content catalogue is ready by the time NeoForge opens its registries.
                LegacySoils.register();
                for (LegacySoils.Palette palette : LegacySoils.PALETTES.values()) {
                    if (palette.id.equals(CoarseDirtSlab.BLOCK_ID)) {
                        palette.holder = CoarseDirtSlab.registeredBlock();
                        continue;
                    }
                    palette.holder = new LegacySoilBlock(palette);
                    registry.register(ResourceLocation.parse(palette.id), palette.holder);
                }
            });

            event.register(net.minecraft.core.registries.Registries.ITEM, registry -> {
                for (LegacySoils.Palette palette : LegacySoils.PALETTES.values()) {
                    if (!palette.id.equals(CoarseDirtSlab.BLOCK_ID)) {
                        registry.register(ResourceLocation.parse(palette.id),
                                new BlockItem(palette.holder, new Item.Properties()));
                    }
                }
            });
        }
    }
}
