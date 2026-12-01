package zone.moddev.mc.skysterrainsmootherbop;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import zone.moddev.mc.skysterrainsmoother.content.CoarseDirtSlab;

/** Keeps old BOP terrain pieces recoverable and adds the remaining rock mappings. */
@Mod(SkysTerrainSmootherBop.ID)
public final class SkysTerrainSmootherBop {
    public static final String ID = "skysterrainsmootherbop";
    public static final String VERSION = "0.1.4.2603002";

    public SkysTerrainSmootherBop(IEventBus modBus) {
        modBus.addListener(this::setup);
        modBus.addListener(RegistryEvents::register);
        modBus.addListener(RegistryEvents::creativeTab);
    }

    private void setup(FMLCommonSetupEvent event) {
        NativeTerrain.register();
    }

    public static final class RegistryEvents {
        private RegistryEvents() {
        }

        public static void register(RegisterEvent event) {
            event.register(Registries.BLOCK, registry -> {
                // The content catalogue is ready by the time NeoForge opens its registries.
                LegacySoils.register();
                for (LegacySoils.Palette palette : LegacySoils.PALETTES.values()) {
                    if (palette.id.equals(CoarseDirtSlab.BLOCK_ID)) {
                        palette.holder = CoarseDirtSlab.registeredBlock();
                        continue;
                    }
                    palette.holder = new LegacySoilBlock(palette);
                    registry.register(Identifier.parse(palette.id), palette.holder);
                }
            });

            event.register(Registries.ITEM, registry -> {
                for (LegacySoils.Palette palette : LegacySoils.PALETTES.values()) {
                    if (!palette.id.equals(CoarseDirtSlab.BLOCK_ID)) {
                        registry.register(Identifier.parse(palette.id), new BlockItem(palette.holder,
                                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(palette.id)))));
                    }
                }
            });
            BopSandContent.register(event);
        }

        public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
            BopSandContent.creativeTab(event);
        }
    }
}
