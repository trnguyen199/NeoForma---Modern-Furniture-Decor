package com.noithat.gametest;

import com.noithat.block.ModProperties;
import com.noithat.block.entity.DisplayInventoryBlockEntity.DisplayPedestalBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.FoodPlateBlockEntity;
import com.noithat.block.entity.DisplayInventoryBlockEntity.WeaponRackBlockEntity;
import com.noithat.block.entity.GenericStorageBlockEntity;
import com.noithat.block.entity.LockedShowcaseBlockEntity;
import com.noithat.block.entity.MailboxBlockEntity;
import com.noithat.block.generic.SingleDisplayBlock.SingleDisplayBlockEntity;
import com.noithat.entity.SeatEntity;
import com.noithat.item.PaintbrushItem;
import com.noithat.registry.ModBlocks;
import com.noithat.registry.ModItems;
import com.noithat.screen.FurnitureRecipes;
import com.noithat.util.VoxelShapeUtil;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.GameMode;

import java.util.List;

public class NoiThatGameTest implements FabricGameTest {

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void test102ItemsAndZeroLagBlockEntitySplit(TestContext ctx) {
        List<Block> allBlocks = ModBlocks.getAllBlocks();
        ctx.assertTrue(allBlocks.size() == 101,
                "Expected 101 blocks (+1 paintbrush = 102 items), found " + allBlocks.size());
        ctx.assertTrue(FurnitureRecipes.getAll().size() == 101,
                "Expected 101 Furniture Workbench recipes, found " + FurnitureRecipes.getAll().size());

        int beCount = 0;
        int staticCount = 0;
        BlockPos testPos = new BlockPos(1, 2, 1);
        BlockPos absPos = ctx.getAbsolutePos(testPos);

        for (Block block : allBlocks) {
            ctx.setBlockState(testPos, block.getDefaultState());
            boolean hasBe = ctx.getWorld().getBlockEntity(absPos) != null;
            if (block instanceof BlockEntityProvider) {
                ctx.assertTrue(hasBe, "BlockEntityProvider " + block + " must create a BlockEntity");
                beCount++;
            } else {
                ctx.assertFalse(hasBe, "Static block " + block + " must NOT allocate a BlockEntity");
                staticCount++;
            }
        }
        ctx.assertTrue(beCount == 13, "Expected exactly 13 BlockEntity blocks, got " + beCount);
        ctx.assertTrue(staticCount == 88, "Expected exactly 88 pure-BlockState static blocks, got " + staticCount);
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testVoxelShapeRotationAndAutoConnect(TestContext ctx) {
        VoxelShape north = VoxelShapeUtil.rotateCuboid(0, 0, 12, 16, 16, 16, Direction.NORTH);
        VoxelShape east = VoxelShapeUtil.rotateCuboid(0, 0, 12, 16, 16, 16, Direction.EAST);
        ctx.assertFalse(north.equals(east), "Rotated VoxelShapes for NORTH and EAST must differ");

        // Place 3 North-facing sofas along X axis -> LEFT, MIDDLE, RIGHT
        BlockPos p1 = new BlockPos(1, 2, 2);
        BlockPos p2 = new BlockPos(2, 2, 2);
        BlockPos p3 = new BlockPos(3, 2, 2);
        BlockState northSofa = ModBlocks.SOFA.getDefaultState().with(HorizontalFacingBlock.FACING, Direction.NORTH);
        ctx.setBlockState(p1, northSofa);
        ctx.setBlockState(p2, northSofa);
        ctx.setBlockState(p3, northSofa);

        ctx.getWorld().updateNeighbors(p1, ModBlocks.SOFA);
        ctx.getWorld().updateNeighbors(p2, ModBlocks.SOFA);
        ctx.getWorld().updateNeighbors(p3, ModBlocks.SOFA);

        ctx.assertTrue(ctx.getBlockState(p1).get(ModProperties.SOFA_SHAPE) == ModProperties.SofaShape.LEFT,
                "West-most north sofa should be LEFT");
        ctx.assertTrue(ctx.getBlockState(p2).get(ModProperties.SOFA_SHAPE) == ModProperties.SofaShape.MIDDLE,
                "Center north sofa should be MIDDLE");
        ctx.assertTrue(ctx.getBlockState(p3).get(ModProperties.SOFA_SHAPE) == ModProperties.SofaShape.RIGHT,
                "East-most north sofa should be RIGHT");

        // Place 2 Dining Tables side by side -> LEFT, RIGHT
        BlockPos t1 = new BlockPos(1, 2, 4);
        BlockPos t2 = new BlockPos(2, 2, 4);
        BlockState northTable = ModBlocks.DINING_TABLE.getDefaultState().with(HorizontalFacingBlock.FACING, Direction.NORTH);
        ctx.setBlockState(t1, northTable);
        ctx.setBlockState(t2, northTable);
        ctx.getWorld().updateNeighbors(t1, ModBlocks.DINING_TABLE);
        ctx.getWorld().updateNeighbors(t2, ModBlocks.DINING_TABLE);
        ctx.assertTrue(ctx.getBlockState(t1).get(ModProperties.CONNECT_SHAPE) == ModProperties.ConnectShape.LEFT,
                "Left dining table should connect");
        ctx.assertTrue(ctx.getBlockState(t2).get(ModProperties.CONNECT_SHAPE) == ModProperties.ConnectShape.RIGHT,
                "Right dining table should connect");
        ctx.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testSeatEntityAutoDiscards(TestContext ctx) {
        BlockPos chairPos = new BlockPos(2, 2, 2);
        ctx.setBlockState(chairPos, ModBlocks.OFFICE_CHAIR.getDefaultState());

        PlayerEntity player = ctx.createMockPlayer(GameMode.SURVIVAL);
        BlockPos absPos = ctx.getAbsolutePos(chairPos);
        SeatEntity.sit(ctx.getWorld(), absPos, player, 0.48, 0.0f);

        ctx.assertTrue(player.hasVehicle() && player.getVehicle() instanceof SeatEntity,
                "Player should ride SeatEntity");
        Entity seat = player.getVehicle();

        ctx.setBlockState(chairPos, net.minecraft.block.Blocks.AIR.getDefaultState());
        ctx.waitAndRun(2, () -> {
            ctx.assertTrue(seat.isRemoved(), "SeatEntity must discard when chair block is broken");
            ctx.assertFalse(player.hasVehicle(), "Player must be dismounted");
            ctx.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void testPaintbrushAndExpandedPacks(TestContext ctx) {
        // Test Paintbrush dyeing on Bean Bag & Sofa
        BlockPos sofaPos = new BlockPos(1, 2, 1);
        ctx.setBlockState(sofaPos, ModBlocks.BEAN_BAG.getDefaultState().with(ModProperties.COLOR, DyeColor.LIGHT_BLUE));
        ItemStack brush = new ItemStack(ModItems.PAINTBRUSH);
        PaintbrushItem.setColor(brush, DyeColor.PURPLE);
        PlayerEntity player = ctx.createMockPlayer(GameMode.SURVIVAL);
        player.setStackInHand(Hand.MAIN_HAND, brush);
        BlockPos absSofa = ctx.getAbsolutePos(sofaPos);
        brush.useOnBlock(new ItemUsageContext(player, Hand.MAIN_HAND,
                new BlockHitResult(Vec3d.ofCenter(absSofa), Direction.UP, absSofa, false)));
        ctx.assertTrue(ctx.getBlockState(sofaPos).get(ModProperties.COLOR) == DyeColor.PURPLE,
                "Paintbrush should repaint Bean Bag to PURPLE");

        // Pack 1.1 & Treasury displays
        BlockPos rackPos = new BlockPos(2, 2, 1);
        ctx.setBlockState(rackPos, ModBlocks.WEAPON_RACK.getDefaultState());
        ((WeaponRackBlockEntity) ctx.getBlockEntity(rackPos)).setStack(0, new ItemStack(Items.DIAMOND_SWORD));

        BlockPos shieldPos = new BlockPos(3, 2, 1);
        ctx.setBlockState(shieldPos, ModBlocks.SHIELD_RACK.getDefaultState());
        SingleDisplayBlockEntity shieldBe = (SingleDisplayBlockEntity) ctx.getBlockEntity(shieldPos);
        shieldBe.setStack(0, new ItemStack(Items.SHIELD));
        ctx.assertTrue(shieldBe.getStack(0).isOf(Items.SHIELD), "Shield rack stores shield");

        BlockPos wardrobePos = new BlockPos(4, 2, 1);
        ctx.setBlockState(wardrobePos, ModBlocks.WARDROBE.getDefaultState());
        GenericStorageBlockEntity wardrobe = (GenericStorageBlockEntity) ctx.getBlockEntity(wardrobePos);
        wardrobe.setStack(0, new ItemStack(Items.LEATHER_CHESTPLATE));
        ctx.assertTrue(wardrobe.getStack(0).isOf(Items.LEATHER_CHESTPLATE), "Wardrobe stores armor");

        BlockPos pedPos = new BlockPos(1, 2, 3);
        ctx.setBlockState(pedPos, ModBlocks.DISPLAY_PEDESTAL.getDefaultState());
        ((DisplayPedestalBlockEntity) ctx.getBlockEntity(pedPos)).setStack(0, new ItemStack(Items.NETHER_STAR));

        BlockPos casePos = new BlockPos(2, 2, 3);
        ctx.setBlockState(casePos, ModBlocks.LOCKED_SHOWCASE.getDefaultState().with(ModProperties.LOCKED, true));
        ((LockedShowcaseBlockEntity) ctx.getBlockEntity(casePos)).setOwner(player);

        BlockPos mailPos = new BlockPos(3, 2, 3);
        ctx.setBlockState(mailPos, ModBlocks.MAILBOX.getDefaultState());
        ((MailboxBlockEntity) ctx.getBlockEntity(mailPos)).depositMail(new ItemStack(Items.PAPER, 3));
        ctx.assertTrue(ctx.getBlockState(mailPos).get(ModProperties.HAS_MAIL), "Mailbox sets HAS_MAIL=true");

        BlockPos platePos = new BlockPos(4, 2, 3);
        ctx.setBlockState(platePos, ModBlocks.FOOD_PLATE.getDefaultState());
        ((FoodPlateBlockEntity) ctx.getBlockEntity(platePos)).setStack(0, new ItemStack(Items.COOKED_BEEF));

        ctx.assertTrue(ModBlocks.CRYSTAL_CHANDELIER.getDefaultState().with(ModProperties.LIT, true).getLuminance() == 15,
                "Lit crystal chandelier emits luminance 15");
        ctx.assertTrue(ModBlocks.GAS_STOVE.getDefaultState().with(ModProperties.LIT, true).getLuminance() == 10,
                "Lit gas stove emits luminance 10");

        ctx.complete();
    }
}
