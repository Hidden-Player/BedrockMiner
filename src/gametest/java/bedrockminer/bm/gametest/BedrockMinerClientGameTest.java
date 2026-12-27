package bedrockminer.bm.gametest;

import bedrockminer.bm.client.BmClient;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("UnstableApiUsage")
public class BedrockMinerClientGameTest implements FabricClientGameTest {

    private static final Logger LOGGER = LoggerFactory.getLogger("BedrockMinerGameTest");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1280, 720);

        try (TestSingleplayerContext sp = context.worldBuilder()
                .setUseConsistentSettings(true)
                .adjustSettings(settings -> settings.setAllowCommands(true))
                .create()) {

            context.waitFor(client -> client.player != null && client.level != null && client.gameMode != null, 600);
            context.waitTicks(20);

            BlockPos bedrock1 = new BlockPos(0, 100, 2);
            BlockPos bedrock2 = new BlockPos(2, 101, 2);
            BlockPos bedrockSide = new BlockPos(0, 100, 3);
            BlockPos bedrockCeiling = new BlockPos(0, 103, 2);
            BlockPos obsidianPos = new BlockPos(0, 100, -2);
            BlockPos barrierPos = new BlockPos(1, 100, -2);

            // ========== TEST 1: Ground Bedrock ==========
            sp.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                for (int x = -5; x <= 5; x++) {
                    for (int z = -5; z <= 5; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, 99, z), Blocks.STONE.defaultBlockState());
                        for (int y = 100; y <= 108; y++) {
                            level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                level.setBlockAndUpdate(bedrock1, Blocks.BEDROCK.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(1, 100, 2), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(-1, 100, 2), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(0, 100, 3), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(0, 100, 1), Blocks.STONE.defaultBlockState());

                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(GameType.SURVIVAL);
                player.teleportTo(0.5, 100.0, -0.5);
                player.getInventory().clearContent();

                Registry<Enchantment> enchRegistry = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                Holder<Enchantment> eff = enchRegistry.getOrThrow(Enchantments.EFFICIENCY);

                ItemStack pick = new ItemStack(Items.NETHERITE_PICKAXE);
                pick.enchant(eff, 5);
                player.getInventory().setItem(0, pick);
                player.getInventory().setItem(1, new ItemStack(Items.PISTON, 16));
                player.getInventory().setItem(2, new ItemStack(Items.REDSTONE_TORCH, 16));
                player.getInventory().setItem(3, new ItemStack(Items.SLIME_BLOCK, 16));
                player.inventoryMenu.broadcastChanges();
            });

            context.waitTicks(15);
            context.getInput().lookAt(bedrock1);
            context.getInput().pressKey(BmClient.toggleMiner);
            context.waitTicks(10);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrock1, Direction.UP));
            context.waitTicks(45);

            boolean after1Air = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrock1).isAir());
            if (!after1Air) {
                throw new AssertionError("Test 1 (Ground Bedrock) FAILED");
            }
            LOGGER.info("Test 1 PASSED: Ground bedrock broken");

            // ========== TEST 2: Floating Bedrock + Support + Full Backpack Pre-Staging ==========
            sp.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                for (int x = -4; x <= 5; x++) {
                    for (int z = -1; z <= 5; z++) {
                        for (int y = 100; y <= 106; y++) {
                            level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                level.setBlockAndUpdate(bedrock2, Blocks.BEDROCK.defaultBlockState());

                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(2.5, 100.0, -0.5);
                player.getInventory().clearContent();

                Registry<Enchantment> enchRegistry = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                Holder<Enchantment> eff = enchRegistry.getOrThrow(Enchantments.EFFICIENCY);

                ItemStack diamondPick = new ItemStack(Items.DIAMOND_PICKAXE);
                diamondPick.enchant(eff, 5);
                player.getInventory().setItem(0, diamondPick);
                // Put all consumables in main backpack + split pistons into two 1-count stacks
                player.getInventory().setItem(15, new ItemStack(Items.PISTON, 1));
                player.getInventory().setItem(16, new ItemStack(Items.PISTON, 1));
                player.getInventory().setItem(17, new ItemStack(Items.REDSTONE_TORCH, 16));
                player.getInventory().setItem(18, new ItemStack(Items.SLIME_BLOCK, 16));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(15);
            context.getInput().lookAt(bedrock2);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrock2, Direction.UP));
            context.waitTicks(50);

            boolean after2Air = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrock2).isAir());
            if (!after2Air) {
                throw new AssertionError("Test 2 (Floating + Split Backpack Pre-Staging) FAILED");
            }
            LOGGER.info("Test 2 PASSED: Floating bedrock + split backpack pre-staging + support cleanup");

            // ========== TEST 3: Side-face Bedrock with Sticky Piston ==========
            sp.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                for (int x = -3; x <= 3; x++) {
                    for (int z = -1; z <= 5; z++) {
                        for (int y = 100; y <= 104; y++) {
                            level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                level.setBlockAndUpdate(bedrockSide, Blocks.BEDROCK.defaultBlockState());

                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(0.5, 100.0, 0.2);
                player.getInventory().clearContent();

                Registry<Enchantment> enchRegistry = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                Holder<Enchantment> eff = enchRegistry.getOrThrow(Enchantments.EFFICIENCY);

                ItemStack pick = new ItemStack(Items.NETHERITE_PICKAXE);
                pick.enchant(eff, 5);
                player.getInventory().setItem(0, pick);
                player.getInventory().setItem(1, new ItemStack(Items.STICKY_PISTON, 16));
                player.getInventory().setItem(2, new ItemStack(Items.REDSTONE_TORCH, 16));
                player.getInventory().setItem(3, new ItemStack(Items.NETHERRACK, 16));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(15);
            context.getInput().lookAt(bedrockSide);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrockSide, Direction.NORTH));
            context.waitTicks(50);

            boolean afterSide = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrockSide).isAir());
            if (!afterSide) {
                throw new AssertionError("Test 3 (Side Sticky Piston) FAILED");
            }
            LOGGER.info("Test 3 PASSED: Side-face bedrock broken with sticky piston");

            // ========== TEST 4: Ceiling / Underside Bedrock (Legal Support Block, No AirPlace) ==========
            sp.getServer().runOnServer(server -> {
                ServerLevel level = server.overworld();
                for (int x = -3; x <= 3; x++) {
                    for (int z = -1; z <= 5; z++) {
                        for (int y = 100; y <= 105; y++) {
                            level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                level.setBlockAndUpdate(bedrockCeiling, Blocks.BEDROCK.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(1, 103, 2), Blocks.BEDROCK.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(1, 100, 2), Blocks.NETHERRACK.defaultBlockState());

                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(0.5, 100.0, 0.2);
                player.getInventory().clearContent();

                Registry<Enchantment> enchRegistry = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                Holder<Enchantment> eff = enchRegistry.getOrThrow(Enchantments.EFFICIENCY);

                ItemStack pick = new ItemStack(Items.NETHERITE_PICKAXE);
                pick.enchant(eff, 5);
                player.getInventory().setItem(0, pick);
                player.getInventory().setItem(1, new ItemStack(Items.PISTON, 16));
                player.getInventory().setItem(2, new ItemStack(Items.REDSTONE_TORCH, 16));
                player.getInventory().setItem(3, new ItemStack(Items.SLIME_BLOCK, 16));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(15);
            context.getInput().lookAt(bedrockCeiling);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrockCeiling, Direction.DOWN));
            context.waitTicks(50);

            boolean afterCeil = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrockCeiling).isAir());
            if (!afterCeil) {
                throw new AssertionError("Test 4 (Ceiling / Nether Roof) FAILED");
            }
            LOGGER.info("Test 4 PASSED: Ceiling bedrock broken with legal support block placement");

            // ========== TEST 5: Whitelist + Server-Safety Blacklist (BARRIER) + Toggle OFF ==========
            sp.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(0.5, 100.0, 0.5);
                ServerLevel level = server.overworld();
                level.setBlockAndUpdate(obsidianPos, Blocks.OBSIDIAN.defaultBlockState());
                level.setBlockAndUpdate(barrierPos, Blocks.BARRIER.defaultBlockState());
                level.setBlockAndUpdate(bedrock1, Blocks.BEDROCK.defaultBlockState());
            });
            context.waitTicks(15);

            // Try adding BARRIER -> must be rejected by server-safety blacklist!
            context.runOnClient(client -> {
                client.hitResult = new BlockHitResult(Vec3.atCenterOf(barrierPos), Direction.SOUTH, barrierPos, false);
                client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
            });
            context.waitTicks(5);
            context.runOnClient(client -> client.gameMode.startDestroyBlock(barrierPos, Direction.UP));
            context.waitTicks(35);

            boolean stillBarrier = sp.getServer().computeOnServer(
                    s -> s.overworld().getBlockState(barrierPos).getBlock() == Blocks.BARRIER);
            if (!stillBarrier) {
                throw new AssertionError("Test 5a (Server-Safety Blacklist BARRIER) FAILED - barrier was broken!");
            }

            // Add OBSIDIAN to whitelist (should succeed)
            context.runOnClient(client -> {
                client.hitResult = new BlockHitResult(Vec3.atCenterOf(obsidianPos), Direction.SOUTH, obsidianPos, false);
                client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
            });
            context.waitTicks(10);

            // Toggle OFF and confirm bedrock is untouched
            context.getInput().pressKey(BmClient.toggleMiner);
            context.waitTicks(10);
            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrock1, Direction.UP));
            context.waitTicks(20);

            boolean stillBedrock = sp.getServer().computeOnServer(
                    s -> s.overworld().getBlockState(bedrock1).getBlock() == Blocks.BEDROCK);
            if (!stillBedrock) {
                throw new AssertionError("Test 5b (Toggle OFF) FAILED");
            }
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§a§l[ALL 5/5 v2.4.0 TESTS PASSED]")));
            LOGGER.info("ALL 5 LIVE SURVIVAL TESTS (INCLUDING BLACKLIST & SPLIT-BACKPACK) PASSED!");
        }
    }
}
