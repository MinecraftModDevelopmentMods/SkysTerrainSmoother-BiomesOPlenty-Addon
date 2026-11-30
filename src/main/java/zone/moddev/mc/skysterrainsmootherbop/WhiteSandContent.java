package zone.moddev.mc.skysterrainsmootherbop;

import java.util.Collections;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import zone.moddev.mc.skysbuildingpieces.api.BuildingPiecesApi;
import zone.moddev.mc.skysbuildingpieces.api.BuildingPiecesApi.TerrainShape;
import zone.moddev.mc.skysterrainsmoother.api.MaterialGroup;
import zone.moddev.mc.skysterrainsmoother.api.TerrainMaterial;
import zone.moddev.mc.skysterrainsmoother.api.TerrainSmoothingApi;
import zone.moddev.mc.skysterrainsmoother.content.FallingSlabBlock;
import zone.moddev.mc.skysterrainsmoother.content.SandSlabItem;

/** The native sandstone slab and a white sand slab cover BoP's beaches and dunes. */
@Mod.EventBusSubscriber(modid = SkysTerrainSmootherBop.ID)
public final class WhiteSandContent {
    private static final ResourceLocation WHITE_SAND = new ResourceLocation("biomesoplenty", "white_sand");
    private static final ResourceLocation SANDSTONE = new ResourceLocation("biomesoplenty", "white_sandstone");
    private static Slab slab;

    private WhiteSandContent() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void blocks(RegistryEvent.Register<Block> event) {
        slab = new Slab();
        event.getRegistry().register(slab);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new SandSlabItem(slab) {
            @Override
            public String getItemStackDisplayName(ItemStack stack) {
                String material = new ItemStack(slab.fullState(slab.getDefaultState()).getBlock()).getDisplayName();
                return I18n.translateToLocalFormatted("pieces.skysterrainsmootherbop.slab", material);
            }
        }.setRegistryName(slab.getRegistryName()));
    }

    @SubscribeEvent
    public static void recipes(RegistryEvent.Register<IRecipe> event) {
        Block sand = slab.fullState(slab.getDefaultState()).getBlock();
        Ingredient full = Ingredient.fromStacks(new ItemStack(sand));
        Ingredient half = Ingredient.fromStacks(new ItemStack(slab));
        event.getRegistry().register(new ShapedRecipes("skysterrainsmootherbop/white_sand_slab", 3, 1,
                NonNullList.from(Ingredient.EMPTY, full, full, full), new ItemStack(slab, 6))
                .setRegistryName(SkysTerrainSmootherBop.ID, "white_sand_slab"));
        event.getRegistry().register(new ShapedRecipes("skysterrainsmootherbop/white_sand", 2, 1,
                NonNullList.from(Ingredient.EMPTY, half, half), new ItemStack(sand))
                .setRegistryName(SkysTerrainSmootherBop.ID, "white_sand_from_slabs"));
    }

    static void registerTerrain() {
        IBlockState lower = slab.getDefaultState().withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
        TerrainSmoothingApi.registerMaterial(new TerrainMaterial(WHITE_SAND, Collections.singleton(slab.fullState(lower)),
                lower, null, null, false, null, MaterialGroup.SAND_AND_GRAVEL));
        IBlockState source = Block.REGISTRY.getObject(SANDSTONE).getDefaultState();
        IBlockState sandstoneSlab = BuildingPiecesApi.bottomPiece(SANDSTONE.toString(), TerrainShape.SLAB, EnumFacing.NORTH);
        IBlockState[] steps = new IBlockState[4];
        IBlockState[] corners = new IBlockState[4];
        EnumFacing[] directions = { EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST };
        for (int direction = 0; direction < directions.length; direction++) {
            steps[direction] = BuildingPiecesApi.bottomPiece(SANDSTONE.toString(), TerrainShape.STEP, directions[direction]);
            corners[direction] = BuildingPiecesApi.bottomPiece(SANDSTONE.toString(), TerrainShape.CORNER, directions[direction]);
        }
        TerrainSmoothingApi.registerMaterial(new TerrainMaterial(SANDSTONE, Collections.singleton(source),
                sandstoneSlab, steps, corners, false, null, MaterialGroup.STONE));
    }

    @Mod.EventBusSubscriber(modid = SkysTerrainSmootherBop.ID, value = Side.CLIENT)
    public static final class Models {
        @SubscribeEvent
        public static void register(ModelRegistryEvent event) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(slab), 0,
                    new ModelResourceLocation(slab.getRegistryName(), "inventory"));
        }
    }

    private static final class Slab extends FallingSlabBlock {
        private Slab() {
            super(SkysTerrainSmootherBop.ID, "white_sand_slab", .5f, SoundType.SAND);
            setDefaultState(blockState.getBaseState().withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM));
        }

        @Override
        public IBlockState fullState(IBlockState state) {
            return Block.REGISTRY.getObject(WHITE_SAND).getDefaultState();
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, BlockSlab.HALF);
        }

        @Override
        public IBlockState getStateFromMeta(int metadata) {
            return getDefaultState().withProperty(BlockSlab.HALF,
                    (metadata & 1) == 0 ? BlockSlab.EnumBlockHalf.TOP : BlockSlab.EnumBlockHalf.BOTTOM);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            return state.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP ? 0 : 1;
        }

        @Override
        public int damageDropped(IBlockState state) {
            return 0;
        }
    }
}
