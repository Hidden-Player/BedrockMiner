package bedrockminer.bm.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Miner {

    private Task currentTask;
    private final LocalPlayer player;
    private final ClientPacketListener netHandler;
    private final MultiPlayerGameMode interactionManager;
    private boolean alreadyRunning;
    private BlockPos bedrockBlock;
    private BlockPos supportBlock;
    private BlockPos torchPos;
    private BlockPos cleanupPistonPos;
    private PistonPlacement pistonPlacement;
    private Item pistonType;
    private Item pickaxeType;
    private int failedCounter = 0;
    private int cleanupDelay = 0;

    private final List<Item> allowedTools = List.of(
            Items.NETHERITE_PICKAXE,
            Items.DIAMOND_PICKAXE,
            Items.GOLDEN_PICKAXE
    );
    private final List<Item> allowedSupportBlocks = List.of(Items.SLIME_BLOCK, Items.NETHERRACK);
    private final List<Block> allowedBlocksToMine = new ArrayList<>(List.of(Blocks.BEDROCK));
    private final Holder<Enchantment> effRegEntry;

    public Miner(LocalPlayer player) {
        this.player = player;
        this.netHandler = player.connection;
        this.interactionManager = Minecraft.getInstance().gameMode;
        this.alreadyRunning = false;
        this.currentTask = Task.NOTHING;
        Registry<Enchantment> enchantmentRegistry =
                player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        this.effRegEntry = enchantmentRegistry.getOrThrow(Enchantments.EFFICIENCY);
    }

    public LocalPlayer getPlayer() {
        return this.player;
    }

    //-------------------- Miner State Machine -------------------------
    public void tick() {
        switch (currentTask) {
            case INIT -> {
                if (failedCounter > 0) {
                    player.sendOverlayMessage(Component.literal("Couldn't find valid piston location"));
                    this.reset();
                    break;
                }
                if (pistonPlacement != null && pistonPlacement.dir() != null) {
                    torchPos = findRedstoneTorchPlace(pistonPlacement.pos(), pistonPlacement.dir());
                }
                if (pistonPlacement != null && pistonPlacement.dir() != null && torchPos != null) {
                    // Pre-send look rotation 1 tick early so server LivingEntity.tick() syncs yHeadRot for horizontal faces
                    sendLookDirection(pistonPlacement.dir().getOpposite());
                    this.currentTask = Task.PLACEPISTON;
                    break;
                }
                failedCounter++;
            }
            case PLACEPISTON -> {
                if (pistonPlacement == null || torchPos == null) {
                    this.reset();
                    break;
                }
                sendLookDirection(pistonPlacement.dir().getOpposite());
                placePistonAtTarget(pistonPlacement.pos());
                this.currentTask = Task.REDSTONETORCH;
            }
            case REDSTONETORCH -> {
                if (supportBlock != null) {
                    if (!selectItem(false, allowedSupportBlocks)) {
                        player.sendOverlayMessage(Component.literal("§4Need slime block or netherrack for torch support"));
                        this.reset();
                        break;
                    }
                    placeBlockAgainstNeighbor(supportBlock);
                }
                if (torchPos != null) {
                    if (!selectItem(false, Items.REDSTONE_TORCH)) {
                        player.sendOverlayMessage(Component.literal("§4No redstone torch found in inventory"));
                        this.reset();
                        break;
                    }
                    // Click top face of the block directly beneath torchPos
                    BlockPos basePos = torchPos.below();
                    interactionManager.useItemOn(
                            player,
                            InteractionHand.MAIN_HAND,
                            new BlockHitResult(Vec3.atCenterOf(basePos), Direction.UP, basePos, false)
                    );
                    this.failedCounter = 0;
                    // Pre-send replacement look direction so server yHeadRot is synced before mineBedrock()
                    sendLookDirection(getDirFromBedrockToPiston(pistonPlacement.pos()));
                    this.currentTask = Task.SWITCHTOPICK;
                } else {
                    this.reset();
                }
            }
            case SWITCHTOPICK -> {
                if (pistonPlacement != null) {
                    sendLookDirection(getDirFromBedrockToPiston(pistonPlacement.pos()));
                }
                if (selectItem(true, pickaxeType)) {
                    this.currentTask = Task.MINEPISTON;
                } else {
                    player.sendOverlayMessage(Component.literal("§5Pickaxe has not been found!"));
                    this.reset();
                }
            }
            case MINEPISTON -> {
                if (failedCounter > 15 || this.pistonPlacement == null) {
                    player.sendOverlayMessage(Component.literal("§4Piston did not extend in time, try again"));
                    this.reset();
                    break;
                }
                BlockPos pPos = this.pistonPlacement.pos();
                // Keep server yHeadRot synced while waiting for extension
                sendLookDirection(getDirFromBedrockToPiston(pPos));
                BlockPos headPos = pPos.relative(this.pistonPlacement.dir());
                BlockState pistonState = player.level().getBlockState(pPos);
                BlockState headState = player.level().getBlockState(headPos);

                // Wait until the piston is extended and the piston head has finished moving
                if (pistonState.getBlock() == Blocks.MOVING_PISTON
                        || headState.getBlock() == Blocks.MOVING_PISTON) {
                    failedCounter++;
                    break;
                }
                if (pistonState.hasProperty(BlockStateProperties.EXTENDED)
                        && pistonState.getValue(BlockStateProperties.EXTENDED)) {
                    mineBedrock();
                    this.cleanupPistonPos = pPos;
                    this.cleanupDelay = 2;
                    this.currentTask = Task.CLEANUP;
                } else {
                    failedCounter++;
                }
            }
            case CLEANUP -> {
                if (cleanupDelay > 0) {
                    cleanupDelay--;
                    break;
                }
                selectItem(true, pickaxeType);
                if (cleanupPistonPos != null && !player.level().getBlockState(cleanupPistonPos).isAir()) {
                    breakBlock(cleanupPistonPos);
                }
                if (supportBlock != null && !player.level().getBlockState(supportBlock).isAir()) {
                    breakBlock(supportBlock);
                }
                this.reset();
            }
            case NOTHING -> {
                this.alreadyRunning = false;
                this.failedCounter = 0;
                this.bedrockBlock = null;
                this.supportBlock = null;
            }
        }
    }

    public void start(BlockPos bp, Direction offsetDir) {
        this.reset();
        this.currentTask = Task.INIT;
        this.bedrockBlock = bp;
        this.alreadyRunning = true;
        this.failedCounter = 0;

        BlockPos targetPistonPos = bp.relative(offsetDir);
        Direction extendDir = player.level().getBlockState(targetPistonPos.relative(Direction.UP)).isAir()
                ? Direction.UP
                : canPistonExtend(targetPistonPos);

        if (extendDir == null
                || !player.level().getBlockState(targetPistonPos).canBeReplaced()
                || targetPistonPos.equals(player.blockPosition())
                || targetPistonPos.equals(player.blockPosition().above())
                || player.level().isOutsideBuildHeight(targetPistonPos)) {
            this.pistonPlacement = null;
        } else {
            this.pistonPlacement = new PistonPlacement(targetPistonPos, extendDir);
        }

        if (!checkPickaxe()) {
            player.sendOverlayMessage(Component.literal("§5No Pickaxe with Efficiency V in inventory found!"));
            this.reset();
            return;
        }
        if (countItem(Items.REDSTONE_TORCH) < 1) {
            player.sendOverlayMessage(Component.literal("§4No redstone torch found in inventory!"));
            this.reset();
            return;
        }
        if (countItem(Items.PISTON) >= 2) {
            this.pistonType = Items.PISTON;
            this.currentTask = Task.INIT;
            return;
        }
        if (countItem(Items.STICKY_PISTON) >= 2) {
            this.pistonType = Items.STICKY_PISTON;
            this.currentTask = Task.INIT;
            return;
        }
        player.sendOverlayMessage(Component.literal("§4Need at least 2 pistons (or sticky pistons) in inventory!"));
        this.reset();
    }

    public boolean isRunning() {
        return this.alreadyRunning;
    }

    public void reset() {
        this.alreadyRunning = false;
        this.bedrockBlock = null;
        this.supportBlock = null;
        this.torchPos = null;
        this.cleanupPistonPos = null;
        this.pistonPlacement = null;
        this.pistonType = null;
        this.failedCounter = 0;
        this.cleanupDelay = 0;
        this.currentTask = Task.NOTHING;
    }

    //-------------------- Inventory Actions -----------------------------------
    private int countItem(Item item) {
        Inventory inv = player.getInventory();
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private boolean checkPickaxe() {
        Inventory inv = player.getInventory();
        int pickSlot = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack tempStack = inv.getItem(i);
            if (!tempStack.isEmpty()
                    && allowedTools.contains(tempStack.getItem())
                    && EnchantmentHelper.getItemEnchantmentLevel(effRegEntry, tempStack) >= 5) {
                pickSlot = i;
                break;
            }
        }
        if (pickSlot == -1) {
            return false;
        }
        pickaxeType = inv.getItem(pickSlot).getItem();
        return true;
    }

    private boolean selectItem(boolean requireEfficiency, List<Item> items) {
        for (Item item : items) {
            if (selectItem(requireEfficiency, item)) {
                return true;
            }
        }
        return false;
    }

    private boolean selectItem(boolean requireEfficiency, Item item) {
        if (item == null) {
            return false;
        }
        Inventory inv = player.getInventory();
        int slot = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                if (!requireEfficiency || EnchantmentHelper.getItemEnchantmentLevel(effRegEntry, stack) >= 5) {
                    slot = i;
                    break;
                }
            }
        }
        if (slot < 0) {
            return false;
        }
        if (slot < 9) {
            setSelectedHotbarSlot(slot);
        } else {
            // Pick a hotbar slot that doesn't hold our Efficiency V pickaxe if possible
            int hotbarSlot = pickSwapHotbarSlot();
            interactionManager.handleContainerInput(
                    player.inventoryMenu.containerId,
                    slot,
                    hotbarSlot,
                    ContainerInput.SWAP,
                    player
            );
            setSelectedHotbarSlot(hotbarSlot);
        }
        return true;
    }

    private int pickSwapHotbarSlot() {
        Inventory inv = player.getInventory();
        // Prefer empty hotbar slot first
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).isEmpty()) {
                return i;
            }
        }
        // Otherwise pick a hotbar slot that is NOT our Efficiency V pickaxe
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getItem(i);
            if (!(allowedTools.contains(s.getItem()) && EnchantmentHelper.getItemEnchantmentLevel(effRegEntry, s) >= 5)) {
                return i;
            }
        }
        return inv.getSelectedSlot();
    }

    private void setSelectedHotbarSlot(int slot) {
        player.getInventory().setSelectedSlot(slot);
        netHandler.send(new ServerboundSetCarriedItemPacket(slot));
    }

    //-------------------- Placement Checks ------------------------------------
    private Direction canPistonExtend(BlockPos pistonBody) {
        for (Direction d : Direction.values()) {
            if (d.equals(Direction.UP)) {
                continue;
            }
            if (player.level().getBlockState(pistonBody.relative(d)).canBeReplaced()) {
                return d;
            }
        }
        return null;
    }

    private BlockPos findRedstoneTorchPlace(BlockPos pistonBody, Direction facing) {
        this.supportBlock = null;
        for (Direction d : Direction.values()) {
            if (d.equals(facing) || d.equals(Direction.UP) || pistonBody.relative(d).equals(bedrockBlock)) {
                continue;
            }
            BlockPos probePos = pistonBody.relative(d);
            BlockState probeState = player.level().getBlockState(probePos);
            if (probeState.isAir()) {
                BlockPos belowPos = probePos.below();
                if (Block.canSupportCenter(player.level(), belowPos, Direction.UP)) {
                    return probePos;
                } else if (player.level().getBlockState(belowPos).isAir()
                        && !belowPos.equals(player.blockPosition().above())
                        && !belowPos.equals(player.blockPosition())
                        && !player.level().isOutsideBuildHeight(belowPos)
                        && !player.level().isOutsideBuildHeight(probePos)) {
                    supportBlock = belowPos;
                    return probePos;
                }
            }
        }
        return null;
    }

    //-------------------- World Interactions ----------------------------------
    private void mineBedrock() {
        BlockPos pPos = this.pistonPlacement.pos();

        // 1. Ensure Efficiency V pickaxe is held on server
        selectItem(true, pickaxeType);
        // 2. Break torch -> triggers server block-event queuing retraction for pPos at tick end
        breakBlock(this.torchPos);
        // 3. Instantly break extended piston at pPos before tick end
        breakBlock(pPos);
        // 4. Immediately rotate player so replacement piston faces INTO bedrockBlock
        sendLookDirection(getDirFromBedrockToPiston(pPos));
        // 5. Place replacement piston at pPos facing INTO bedrockBlock (do NOT break it until next ticks!)
        placePistonAtTarget(pPos);
        // 6. Switch back to pickaxe ready for cleanup
        selectItem(true, pickaxeType);

        this.pistonPlacement = null;
        this.torchPos = null;
    }

    private Direction getDirFromBedrockToPiston(BlockPos pistonPos) {
        BlockPos delta = pistonPos.subtract(new Vec3i(bedrockBlock.getX(), bedrockBlock.getY(), bedrockBlock.getZ()));
        return Direction.getNearest(delta.getX(), delta.getY(), delta.getZ(), Direction.UP);
    }

    private void placePistonAtTarget(BlockPos pistonPos) {
        if (pistonPos == null || bedrockBlock == null) {
            return;
        }
        selectItem(false, pistonType);
        BlockPos delta = pistonPos.subtract(new Vec3i(bedrockBlock.getX(), bedrockBlock.getY(), bedrockBlock.getZ()));
        Direction faceOnBedrock = Direction.getNearest(delta.getX(), delta.getY(), delta.getZ(), Direction.UP);
        // Click bedrockBlock on the face adjacent to pistonPos so placement lands cleanly at pistonPos
        interactionManager.useItemOn(
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(bedrockBlock), faceOnBedrock, bedrockBlock, false)
        );
    }

    private void placeBlockAgainstNeighbor(BlockPos targetPos) {
        for (Direction d : Direction.values()) {
            BlockPos neighbor = targetPos.relative(d);
            if (!player.level().getBlockState(neighbor).canBeReplaced()) {
                interactionManager.useItemOn(
                        player,
                        InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(neighbor), d.getOpposite(), neighbor, false)
                );
                return;
            }
        }
        interactionManager.useItemOn(
                player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(targetPos), Direction.UP, targetPos, true)
        );
    }

    private void sendLookDirection(Direction lookDir) {
        netHandler.send(new ServerboundMovePlayerPacket.Rot(
                dirToYaw(lookDir),
                dirToPitch(lookDir),
                player.onGround(),
                player.horizontalCollision
        ));
    }

    private void breakBlock(BlockPos blockPos) {
        if (blockPos == null) {
            return;
        }
        netHandler.send(new ServerboundPlayerActionPacket(
                ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,
                blockPos,
                player.getDirection()
        ));
        netHandler.send(new ServerboundPlayerActionPacket(
                ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK,
                blockPos,
                player.getDirection()
        ));
    }

    //-------------------- Util ------------------------------------------------
    public List<Block> getTargetBlocks() {
        return allowedBlocksToMine;
    }

    public void addTargetBlock(Block b) {
        if (!allowedBlocksToMine.contains(b)) {
            allowedBlocksToMine.add(b);
        }
    }

    public void removeTargetBlock(Block b) {
        allowedBlocksToMine.remove(b);
    }

    private float dirToYaw(Direction d) {
        return switch (d) {
            case NORTH -> 180.0f;
            case EAST -> 270.0f;
            case SOUTH -> 0.0f;
            case WEST -> 90.0f;
            default -> player.getYRot();
        };
    }

    private float dirToPitch(Direction d) {
        return switch (d) {
            case UP -> -90.0f;
            case DOWN -> 90.0f;
            default -> 0.0f;
        };
    }

    private record PistonPlacement(BlockPos pos, Direction dir) {
    }

    private enum Task {
        INIT,
        PLACEPISTON,
        REDSTONETORCH,
        SWITCHTOPICK,
        MINEPISTON,
        CLEANUP,
        NOTHING
    }
}
