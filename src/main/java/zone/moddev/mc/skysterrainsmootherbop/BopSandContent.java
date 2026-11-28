package zone.moddev.mc.skysterrainsmootherbop;

import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSources;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import zone.moddev.mc.skysterrainsmoother.api.MaterialGroup;
import zone.moddev.mc.skysterrainsmoother.api.TerrainMaterial;
import zone.moddev.mc.skysterrainsmoother.api.TerrainSmoothingApi;
import zone.moddev.mc.skysterrainsmoother.content.SandSlabBlock;
import zone.moddev.mc.skysterrainsmoother.content.SandSlabItem;

/** Sand slabs fall and rejoin just like the matching full sand block. */
public final class BopSandContent {
    private static final Identifier MOSSY_SLAB = Identifier.fromNamespaceAndPath(SkysTerrainSmootherBop.ID,
            "mossy_black_sand_slab");
    private static final List<String> SANDS = List.of("white_sand", "orange_sand", "black_sand", "mossy_black_sand");
    private static final Map<Identifier, SandSlabBlock> SLABS = new LinkedHashMap<>();
    private static final Map<Identifier, Item> ITEMS = new LinkedHashMap<>();

    private BopSandContent() {
    }

    public static void register(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.BLOCKS, registry -> {
            for (String name : SANDS) {
                Identifier source = Identifier.fromNamespaceAndPath("biomesoplenty", name);
                Block sand = ForgeRegistries.BLOCKS.getValue(source);
                if (sand == null || sand == Blocks.AIR) {
                    throw new IllegalStateException("Missing BoP sand: " + source);
                }
                Identifier id = Identifier.fromNamespaceAndPath(SkysTerrainSmootherBop.ID, name + "_slab");
                SandSlabBlock slab = new SandSlabBlock(sand, id);
                registry.register(id, slab);
                SLABS.put(id, slab);
            }
        });
        event.register(ForgeRegistries.Keys.ITEMS, registry -> SLABS.forEach((id, slab) -> {
            Item item = new SandSlabItem(slab, id);
            registry.register(id, item);
            ITEMS.put(id, item);
        }));
    }

    public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.BUILDING_BLOCKS.equals(event.getTabKey())) {
            ITEMS.values().forEach(event::accept);
        }
    }

    static void registerTerrain() {
        for (SandSlabBlock slab : SLABS.values()) {
            var full = slab.fullState();
            TerrainSmoothingApi.registerMaterial(new TerrainMaterial(ForgeRegistries.BLOCKS.getKey(full.getBlock()),
                    Set.of(full), slab.defaultBlockState(), null, null, false, null, MaterialGroup.SAND_AND_GRAVEL));
        }
    }

    @Mod.EventBusSubscriber(modid = SkysTerrainSmootherBop.ID, value = Dist.CLIENT)
    public static final class Colours {
        private Colours() {
        }

        @SubscribeEvent
        public static void registerBlocks(RegisterColorHandlersEvent.Block event) {
            event.register(List.of(BlockTintSources.grassBlock()), SLABS.get(MOSSY_SLAB));
        }
    }
}
