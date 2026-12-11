package com.noithat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BedPart;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

public final class FurnitureBlocks {
    private FurnitureBlocks() {}

    static final VoxelShape FULL_LOW = Block.box(0.5, 0, 0.5, 15.5, 14, 15.5);
    static final VoxelShape SEAT_SHAPE = Block.box(1, 0, 1, 15, 10, 15);
    static final VoxelShape BED_SHAPE = Block.box(0, 0, 0, 16, 9, 16);

    static ActionResultType tryDye(ItemStack stack, BlockState state, World level, BlockPos pos, PlayerEntity player) {
        if (stack.getItem() instanceof DyeItem && state.hasProperty(ModProperties.COLOR)) {
            DyeColor c = ((DyeItem) stack.getItem()).getDyeColor();
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(ModProperties.COLOR, c), 3);
                level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundCategory.BLOCKS, 0.7f, 1.1f);
                if (!player.isCreative()) stack.shrink(1);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }
        return ActionResultType.PASS;
    }

    public static class BasicFacingBlock extends HorizontalBlock {
        protected final boolean sittable;
        protected final double seatY;
        public BasicFacingBlock(Properties p, boolean sittable, double seatY) {
            super(p);
            this.sittable = sittable;
            this.seatY = seatY;
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) { return this.defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) { return sittable ? SEAT_SHAPE : FULL_LOW; }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (sittable) return SeatEntity.sit(l, p, pl, seatY, s.getValue(FACING).toYRot());
            return ActionResultType.PASS;
        }
    }

    public static class DyeableFacingBlock extends BasicFacingBlock {
        public DyeableFacingBlock(Properties p, DyeColor def, boolean sittable, double seatY) {
            super(p, sittable, seatY);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.COLOR, def));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.COLOR); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            return super.use(s, l, p, pl, h, hit);
        }
    }

    public static class ToggleLightFacingBlock extends BasicFacingBlock {
        public ToggleLightFacingBlock(Properties p) {
            super(p, false, 0.45);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.LIT, true));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.LIT); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (!l.isClientSide) {
                boolean next = !s.getValue(ModProperties.LIT);
                l.setBlock(p, s.setValue(ModProperties.LIT, next), 3);
                l.playSound(null, p, SoundEvents.LEVER_CLICK, SoundCategory.BLOCKS, 0.5f, next ? 0.6f : 0.5f);
            }
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class DyeableLightFacingBlock extends DyeableFacingBlock {
        public DyeableLightFacingBlock(Properties p, DyeColor def) {
            super(p, def, false, 0.45);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.LIT, true));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.LIT); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            if (!l.isClientSide) {
                boolean next = !s.getValue(ModProperties.LIT);
                l.setBlock(p, s.setValue(ModProperties.LIT, next), 3);
                l.playSound(null, p, SoundEvents.LEVER_CLICK, SoundCategory.BLOCKS, 0.5f, next ? 0.6f : 0.5f);
            }
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class BedsideLampBlock extends Block {
        public BedsideLampBlock(Properties p) {
            super(p);
            this.registerDefaultState(this.stateDefinition.any().setValue(ModProperties.COLOR, DyeColor.YELLOW).setValue(ModProperties.LIT, true));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { b.add(ModProperties.COLOR, ModProperties.LIT); }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) { return Block.box(4, 0, 4, 12, 14, 12); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            if (!l.isClientSide) {
                l.setBlock(p, s.setValue(ModProperties.LIT, !s.getValue(ModProperties.LIT)), 3);
                l.playSound(null, p, SoundEvents.LEVER_CLICK, SoundCategory.BLOCKS, 0.5f, 0.6f);
            }
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class OpenableFacingBlock extends BasicFacingBlock {
        private final boolean hasStorage;
        public OpenableFacingBlock(Properties p, boolean hasStorage) {
            super(p, false, 0.45);
            this.hasStorage = hasStorage;
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.OPEN, false));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.OPEN); }
        @Override public boolean hasTileEntity(BlockState state) { return hasStorage; }
        @Override public TileEntity createTileEntity(BlockState state, IBlockReader world) { return hasStorage ? new StorageTileEntity() : null; }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (hasStorage && !pl.isShiftKeyDown()) {
                if (!l.isClientSide) {
                    TileEntity te = l.getBlockEntity(p);
                    if (te instanceof StorageTileEntity) pl.openMenu((StorageTileEntity) te);
                }
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            if (!l.isClientSide) {
                boolean next = !s.getValue(ModProperties.OPEN);
                l.setBlock(p, s.setValue(ModProperties.OPEN, next), 3);
                l.playSound(null, p, next ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE, SoundCategory.BLOCKS, 0.6f, 1.0f);
            }
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
        @Override public void onRemove(BlockState s, World l, BlockPos p, BlockState ns, boolean mv) {
            if (!s.is(ns.getBlock()) && hasStorage) {
                TileEntity te = l.getBlockEntity(p);
                if (te instanceof StorageTileEntity) InventoryHelper.dropContents(l, p, (StorageTileEntity) te);
            }
            super.onRemove(s, l, p, ns, mv);
        }
    }

    public static class DyeableOpenFacingBlock extends DyeableFacingBlock {
        public DyeableOpenFacingBlock(Properties p, DyeColor def) {
            super(p, def, false, 0.45);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.OPEN, false));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.OPEN); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            if (!l.isClientSide) l.setBlock(p, s.setValue(ModProperties.OPEN, !s.getValue(ModProperties.OPEN)), 3);
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class WaterFacingBlock extends BasicFacingBlock {
        public WaterFacingBlock(Properties p, boolean defFilled) {
            super(p, false, 0.45);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.WATER_FILLED, defFilled));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.WATER_FILLED); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ItemStack st = pl.getItemInHand(h);
            boolean f = s.getValue(ModProperties.WATER_FILLED);
            if (st.getItem() == Items.BUCKET && f) {
                if (!l.isClientSide) {
                    pl.setItemInHand(h, DrinkHelper.createFilledResult(st, pl, new ItemStack(Items.WATER_BUCKET)));
                    l.setBlock(p, s.setValue(ModProperties.WATER_FILLED, false), 3);
                    l.playSound(null, p, SoundEvents.BUCKET_FILL, SoundCategory.BLOCKS, 0.8f, 1.0f);
                }
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            if (st.getItem() == Items.WATER_BUCKET && !f) {
                if (!l.isClientSide) {
                    if (!pl.isCreative()) pl.setItemInHand(h, DrinkHelper.createFilledResult(st, pl, new ItemStack(Items.BUCKET)));
                    l.setBlock(p, s.setValue(ModProperties.WATER_FILLED, true), 3);
                    l.playSound(null, p, SoundEvents.BUCKET_EMPTY, SoundCategory.BLOCKS, 0.8f, 1.0f);
                }
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            if (st.getItem() == Items.GLASS_BOTTLE && f) {
                if (!l.isClientSide) {
                    pl.setItemInHand(h, DrinkHelper.createFilledResult(st, pl, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER)));
                    l.playSound(null, p, SoundEvents.BOTTLE_FILL, SoundCategory.BLOCKS, 0.8f, 1.1f);
                }
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            if (!l.isClientSide) {
                l.setBlock(p, s.setValue(ModProperties.WATER_FILLED, !f), 3);
                l.playSound(null, p, SoundEvents.WATER_AMBIENT, SoundCategory.BLOCKS, 0.6f, 1.1f);
            }
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class ConnectFacingBlock extends BasicFacingBlock {
        public ConnectFacingBlock(Properties p, boolean sittable, double seatY) {
            super(p, sittable, seatY);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.CONNECT_SHAPE, ModProperties.ConnectShape.SINGLE));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.CONNECT_SHAPE); }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            Direction f = c.getHorizontalDirection().getOpposite();
            return this.defaultBlockState().setValue(FACING, f).setValue(ModProperties.CONNECT_SHAPE, compute(c.getLevel(), c.getClickedPos(), f));
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            if (d.getAxis().isHorizontal()) return s.setValue(ModProperties.CONNECT_SHAPE, compute(l, p, s.getValue(FACING)));
            return super.updateShape(s, d, n, l, p, np);
        }
        protected ModProperties.ConnectShape compute(IBlockReader l, BlockPos p, Direction f) {
            BlockState a = l.getBlockState(p.relative(f.getCounterClockWise()));
            BlockState b = l.getBlockState(p.relative(f.getClockWise()));
            boolean left = a.is(this) && a.getValue(FACING) == f;
            boolean right = b.is(this) && b.getValue(FACING) == f;
            if (left && right) return ModProperties.ConnectShape.MIDDLE;
            if (left) return ModProperties.ConnectShape.RIGHT;
            if (right) return ModProperties.ConnectShape.LEFT;
            return ModProperties.ConnectShape.SINGLE;
        }
    }

    public static class DyeableConnectBenchBlock extends ConnectFacingBlock {
        public DyeableConnectBenchBlock(Properties p, DyeColor def) {
            super(p, true, 0.50);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.COLOR, def));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.COLOR); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            return super.use(s, l, p, pl, h, hit);
        }
    }

    public static class SofaBlock extends DyeableFacingBlock {
        public SofaBlock(Properties p) {
            super(p, DyeColor.RED, true, 0.44);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.SOFA_SHAPE, ModProperties.SofaShape.SINGLE));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.SOFA_SHAPE); }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            Direction f = c.getHorizontalDirection().getOpposite();
            return this.defaultBlockState().setValue(FACING, f).setValue(ModProperties.SOFA_SHAPE, compute(c.getLevel(), c.getClickedPos(), f));
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            if (d.getAxis().isHorizontal()) return s.setValue(ModProperties.SOFA_SHAPE, compute(l, p, s.getValue(FACING)));
            return super.updateShape(s, d, n, l, p, np);
        }
        private ModProperties.SofaShape compute(IBlockReader l, BlockPos p, Direction f) {
            BlockState a = l.getBlockState(p.relative(f.getCounterClockWise()));
            BlockState b = l.getBlockState(p.relative(f.getClockWise()));
            boolean left = a.is(this) && a.getValue(FACING) == f;
            boolean right = b.is(this) && b.getValue(FACING) == f;
            if (left && right) return ModProperties.SofaShape.MIDDLE;
            if (left) return ModProperties.SofaShape.RIGHT;
            if (right) return ModProperties.SofaShape.LEFT;
            return ModProperties.SofaShape.SINGLE;
        }
    }

    public static class CurtainBlock extends DyeableOpenFacingBlock {
        public CurtainBlock(Properties p) {
            super(p, DyeColor.RED);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.CURTAIN_SIDE, ModProperties.CurtainSide.SINGLE));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.CURTAIN_SIDE); }
    }

    public static class BookshelfBlock extends BasicFacingBlock {
        public BookshelfBlock(Properties p) {
            super(p, false, 0.45);
            this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.BOOKS, 4));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.BOOKS); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (!l.isClientSide) l.setBlock(p, s.setValue(ModProperties.BOOKS, (s.getValue(ModProperties.BOOKS) + 1) % 5), 3);
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class LockedShowcaseBlock extends BasicFacingBlock {
        public LockedShowcaseBlock(Properties p) { super(p, false, 0.45); this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.LOCKED, false)); }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.LOCKED); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (!l.isClientSide) l.setBlock(p, s.setValue(ModProperties.LOCKED, !s.getValue(ModProperties.LOCKED)), 3);
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class MailboxBlock extends BasicFacingBlock {
        public MailboxBlock(Properties p) { super(p, false, 0.45); this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.HAS_MAIL, false)); }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.HAS_MAIL); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (!l.isClientSide) l.setBlock(p, s.setValue(ModProperties.HAS_MAIL, !s.getValue(ModProperties.HAS_MAIL)), 3);
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class WeaponRackBlock extends BasicFacingBlock {
        public WeaponRackBlock(Properties p) { super(p, false, 0.45); this.registerDefaultState(this.defaultBlockState().setValue(ModProperties.RACK_ORIENTATION, ModProperties.RackOrientation.HORIZONTAL)); }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ModProperties.RACK_ORIENTATION); }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (!l.isClientSide) {
                ModProperties.RackOrientation next = s.getValue(ModProperties.RACK_ORIENTATION) == ModProperties.RackOrientation.HORIZONTAL
                        ? ModProperties.RackOrientation.VERTICAL : ModProperties.RackOrientation.HORIZONTAL;
                l.setBlock(p, s.setValue(ModProperties.RACK_ORIENTATION, next), 3);
            }
            return ActionResultType.sidedSuccess(l.isClientSide);
        }
    }

    public static class PatioUmbrellaBlock extends Block {
        public PatioUmbrellaBlock(Properties p) {
            super(p);
            this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER).setValue(ModProperties.COLOR, DyeColor.RED));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { b.add(BlockStateProperties.DOUBLE_BLOCK_HALF, ModProperties.COLOR); }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            BlockPos up = c.getClickedPos().above();
            if (!c.getLevel().getBlockState(up).canBeReplaced(c)) return null;
            return this.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        }
        @Override public void setPlacedBy(World l, BlockPos p, BlockState s, LivingEntity pl, ItemStack st) {
            if (!l.isClientSide) l.setBlock(p.above(), s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 3);
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            DoubleBlockHalf h = s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);
            if (h == DoubleBlockHalf.LOWER && d == Direction.UP && !n.is(this)) return Blocks.AIR.defaultBlockState();
            if (h == DoubleBlockHalf.UPPER && d == Direction.DOWN && !n.is(this)) return Blocks.AIR.defaultBlockState();
            return super.updateShape(s, d, n, l, p, np);
        }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) {
            return s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? Block.box(6.5, 0, 6.5, 9.5, 16, 9.5) : Block.box(0, 0, 0, 16, 14, 16);
        }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d.consumesAction() && !l.isClientSide) {
                BlockState u = l.getBlockState(p);
                BlockPos o = u.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? p.above() : p.below();
                BlockState os = l.getBlockState(o);
                if (os.is(this)) l.setBlock(o, os.setValue(ModProperties.COLOR, u.getValue(ModProperties.COLOR)), 3);
            }
            return d;
        }
    }

    public static class WideFurnitureBlock extends HorizontalBlock {
        private final boolean dyeable;
        private final boolean sittable;
        private final double seatY;
        public WideFurnitureBlock(Properties p, boolean dyeable, DyeColor def, boolean sittable, double seatY) {
            super(p);
            this.dyeable = dyeable;
            this.sittable = sittable;
            this.seatY = seatY;
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(ModProperties.SIDE_PART, ModProperties.SidePart.LEFT).setValue(ModProperties.COLOR, def));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { b.add(FACING, ModProperties.SIDE_PART, ModProperties.COLOR); }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            Direction f = c.getHorizontalDirection().getOpposite();
            BlockPos rp = c.getClickedPos().relative(f.getClockWise());
            if (!c.getLevel().getBlockState(rp).canBeReplaced(c)) return null;
            return this.defaultBlockState().setValue(FACING, f).setValue(ModProperties.SIDE_PART, ModProperties.SidePart.LEFT);
        }
        @Override public void setPlacedBy(World l, BlockPos p, BlockState s, LivingEntity pl, ItemStack st) {
            if (!l.isClientSide) l.setBlock(p.relative(s.getValue(FACING).getClockWise()), s.setValue(ModProperties.SIDE_PART, ModProperties.SidePart.RIGHT), 3);
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            Direction f = s.getValue(FACING);
            ModProperties.SidePart sp = s.getValue(ModProperties.SIDE_PART);
            Direction pd = sp == ModProperties.SidePart.LEFT ? f.getClockWise() : f.getCounterClockWise();
            if (d == pd && (!n.is(this) || n.getValue(ModProperties.SIDE_PART) == sp)) return Blocks.AIR.defaultBlockState();
            return super.updateShape(s, d, n, l, p, np);
        }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) { return FULL_LOW; }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            if (dyeable) {
                ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
                if (d != ActionResultType.PASS) {
                    if (d.consumesAction() && !l.isClientSide) {
                        BlockState u = l.getBlockState(p);
                        Direction f = u.getValue(FACING);
                        ModProperties.SidePart sp = u.getValue(ModProperties.SIDE_PART);
                        BlockPos pp = p.relative(sp == ModProperties.SidePart.LEFT ? f.getClockWise() : f.getCounterClockWise());
                        BlockState ps = l.getBlockState(pp);
                        if (ps.is(this)) l.setBlock(pp, ps.setValue(ModProperties.COLOR, u.getValue(ModProperties.COLOR)), 3);
                    }
                    return d;
                }
            }
            if (sittable) return SeatEntity.sit(l, p, pl, seatY, s.getValue(FACING).toYRot());
            return ActionResultType.PASS;
        }
    }

    public static class TwoBlockBathtubBlock extends HorizontalBlock {
        public TwoBlockBathtubBlock(Properties p) {
            super(p);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(ModProperties.SIDE_PART, ModProperties.SidePart.LEFT).setValue(ModProperties.WATER_FILLED, true));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) { b.add(FACING, ModProperties.SIDE_PART, ModProperties.WATER_FILLED); }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            Direction f = c.getHorizontalDirection().getOpposite();
            BlockPos rp = c.getClickedPos().relative(f.getClockWise());
            if (!c.getLevel().getBlockState(rp).canBeReplaced(c)) return null;
            return this.defaultBlockState().setValue(FACING, f).setValue(ModProperties.SIDE_PART, ModProperties.SidePart.LEFT).setValue(ModProperties.WATER_FILLED, true);
        }
        @Override public void setPlacedBy(World l, BlockPos p, BlockState s, LivingEntity pl, ItemStack st) {
            if (!l.isClientSide) l.setBlock(p.relative(s.getValue(FACING).getClockWise()), s.setValue(ModProperties.SIDE_PART, ModProperties.SidePart.RIGHT), 3);
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            Direction f = s.getValue(FACING);
            ModProperties.SidePart sp = s.getValue(ModProperties.SIDE_PART);
            Direction pd = sp == ModProperties.SidePart.LEFT ? f.getClockWise() : f.getCounterClockWise();
            if (d == pd && (!n.is(this) || n.getValue(ModProperties.SIDE_PART) == sp)) return Blocks.AIR.defaultBlockState();
            return super.updateShape(s, d, n, l, p, np);
        }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) { return Block.box(0, 0, 1.5, 16, 12, 14.5); }
        private void setBoth(World l, BlockPos p, BlockState s, boolean filled) {
            l.setBlock(p, s.setValue(ModProperties.WATER_FILLED, filled), 3);
            Direction f = s.getValue(FACING);
            ModProperties.SidePart sp = s.getValue(ModProperties.SIDE_PART);
            BlockPos pp = p.relative(sp == ModProperties.SidePart.LEFT ? f.getClockWise() : f.getCounterClockWise());
            BlockState ps = l.getBlockState(pp);
            if (ps.is(this)) l.setBlock(pp, ps.setValue(ModProperties.WATER_FILLED, filled), 3);
        }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ItemStack st = pl.getItemInHand(h);
            boolean f = s.getValue(ModProperties.WATER_FILLED);
            if (st.getItem() == Items.BUCKET && f) {
                if (!l.isClientSide) { pl.setItemInHand(h, DrinkHelper.createFilledResult(st, pl, new ItemStack(Items.WATER_BUCKET))); setBoth(l, p, s, false); }
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            if (st.getItem() == Items.WATER_BUCKET && !f) {
                if (!l.isClientSide) { if (!pl.isCreative()) pl.setItemInHand(h, DrinkHelper.createFilledResult(st, pl, new ItemStack(Items.BUCKET))); setBoth(l, p, s, true); }
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            if (pl.isShiftKeyDown()) {
                if (!l.isClientSide) setBoth(l, p, s, !f);
                return ActionResultType.sidedSuccess(l.isClientSide);
            }
            return SeatEntity.sit(l, p, pl, 0.28, s.getValue(FACING).toYRot());
        }
    }

    public static class CanopyBedBlock extends HorizontalBlock {
        public CanopyBedBlock(Properties p) {
            super(p);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(BlockStateProperties.BED_PART, BedPart.FOOT)
                    .setValue(ModProperties.CONNECT_SHAPE, ModProperties.ConnectShape.SINGLE)
                    .setValue(ModProperties.COLOR, DyeColor.WHITE));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) {
            b.add(FACING, BlockStateProperties.BED_PART, ModProperties.CONNECT_SHAPE, ModProperties.COLOR);
        }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            Direction f = c.getHorizontalDirection().getOpposite();
            BlockPos hp = c.getClickedPos().relative(f.getOpposite());
            if (!c.getLevel().getBlockState(hp).canBeReplaced(c)) return null;
            return this.defaultBlockState().setValue(FACING, f).setValue(BlockStateProperties.BED_PART, BedPart.FOOT)
                    .setValue(ModProperties.CONNECT_SHAPE, compute(c.getLevel(), c.getClickedPos(), f, BedPart.FOOT));
        }
        @Override public void setPlacedBy(World l, BlockPos p, BlockState s, LivingEntity pl, ItemStack st) {
            if (!l.isClientSide) {
                Direction f = s.getValue(FACING);
                BlockPos hp = p.relative(f.getOpposite());
                l.setBlock(hp, s.setValue(BlockStateProperties.BED_PART, BedPart.HEAD).setValue(ModProperties.CONNECT_SHAPE, compute(l, hp, f, BedPart.HEAD)), 3);
                l.setBlock(p, s.setValue(ModProperties.CONNECT_SHAPE, compute(l, p, f, BedPart.FOOT)), 3);
            }
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            Direction f = s.getValue(FACING);
            BedPart bp = s.getValue(BlockStateProperties.BED_PART);
            Direction pd = bp == BedPart.FOOT ? f.getOpposite() : f;
            if (d == pd && (!n.is(this) || n.getValue(BlockStateProperties.BED_PART) == bp)) return Blocks.AIR.defaultBlockState();
            if (d.getAxis().isHorizontal()) return s.setValue(ModProperties.CONNECT_SHAPE, compute(l, p, f, bp));
            return super.updateShape(s, d, n, l, p, np);
        }
        private ModProperties.ConnectShape compute(IBlockReader l, BlockPos p, Direction f, BedPart bp) {
            BlockState a = l.getBlockState(p.relative(f.getCounterClockWise()));
            BlockState b = l.getBlockState(p.relative(f.getClockWise()));
            boolean left = a.is(this) && a.getValue(FACING) == f && a.getValue(BlockStateProperties.BED_PART) == bp;
            boolean right = b.is(this) && b.getValue(FACING) == f && b.getValue(BlockStateProperties.BED_PART) == bp;
            if (left && right) return ModProperties.ConnectShape.MIDDLE;
            if (left) return ModProperties.ConnectShape.RIGHT;
            if (right) return ModProperties.ConnectShape.LEFT;
            return ModProperties.ConnectShape.SINGLE;
        }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) { return BED_SHAPE; }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            return SeatEntity.sit(l, p, pl, 0.54, s.getValue(FACING).toYRot());
        }
    }

    public static class GardenSwingBlock extends HorizontalBlock {
        public GardenSwingBlock(Properties p) {
            super(p);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                    .setValue(ModProperties.CONNECT_SHAPE, ModProperties.ConnectShape.SINGLE)
                    .setValue(ModProperties.COLOR, DyeColor.GREEN));
        }
        @Override protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> b) {
            b.add(FACING, BlockStateProperties.DOUBLE_BLOCK_HALF, ModProperties.CONNECT_SHAPE, ModProperties.COLOR);
        }
        @Override public BlockState getStateForPlacement(BlockItemUseContext c) {
            BlockPos up = c.getClickedPos().above();
            if (!c.getLevel().getBlockState(up).canBeReplaced(c)) return null;
            Direction f = c.getHorizontalDirection().getOpposite();
            return this.defaultBlockState().setValue(FACING, f)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                    .setValue(ModProperties.CONNECT_SHAPE, compute(c.getLevel(), c.getClickedPos(), f, DoubleBlockHalf.LOWER));
        }
        @Override public void setPlacedBy(World l, BlockPos p, BlockState s, LivingEntity pl, ItemStack st) {
            if (!l.isClientSide) {
                Direction f = s.getValue(FACING);
                ModProperties.ConnectShape sh = compute(l, p, f, DoubleBlockHalf.LOWER);
                l.setBlock(p, s.setValue(ModProperties.CONNECT_SHAPE, sh), 3);
                l.setBlock(p.above(), s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER).setValue(ModProperties.CONNECT_SHAPE, sh), 3);
            }
        }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, IWorld l, BlockPos p, BlockPos np) {
            DoubleBlockHalf h = s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);
            if (h == DoubleBlockHalf.LOWER && d == Direction.UP && !n.is(this)) return Blocks.AIR.defaultBlockState();
            if (h == DoubleBlockHalf.UPPER && d == Direction.DOWN && !n.is(this)) return Blocks.AIR.defaultBlockState();
            if (d.getAxis().isHorizontal()) return s.setValue(ModProperties.CONNECT_SHAPE, compute(l, p, s.getValue(FACING), h));
            return super.updateShape(s, d, n, l, p, np);
        }
        private ModProperties.ConnectShape compute(IBlockReader l, BlockPos p, Direction f, DoubleBlockHalf h) {
            BlockState a = l.getBlockState(p.relative(f.getCounterClockWise()));
            BlockState b = l.getBlockState(p.relative(f.getClockWise()));
            boolean left = a.is(this) && a.getValue(FACING) == f && a.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == h;
            boolean right = b.is(this) && b.getValue(FACING) == f && b.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == h;
            if (left && right) return ModProperties.ConnectShape.MIDDLE;
            if (left) return ModProperties.ConnectShape.RIGHT;
            if (right) return ModProperties.ConnectShape.LEFT;
            return ModProperties.ConnectShape.SINGLE;
        }
        @Override public VoxelShape getShape(BlockState s, IBlockReader w, BlockPos p, ISelectionContext ctx) {
            return s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? Block.box(0, 14, 6, 16, 16, 10) : Block.box(0, 5, 4, 16, 10, 12);
        }
        @Override public ActionResultType use(BlockState s, World l, BlockPos p, PlayerEntity pl, Hand h, BlockRayTraceResult hit) {
            ActionResultType d = tryDye(pl.getItemInHand(h), s, l, p, pl);
            if (d != ActionResultType.PASS) return d;
            if (s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) return ActionResultType.PASS;
            return SeatEntity.sit(l, p, pl, 0.44, s.getValue(FACING).toYRot());
        }
    }
}
