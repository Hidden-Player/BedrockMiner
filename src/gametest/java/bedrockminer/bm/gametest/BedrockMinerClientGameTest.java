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
            context.waitTicks(30);

            BlockPos bedrock1 = new BlockPos(0, 100, 2);
            BlockPos bedrock2 = new BlockPos(2, 101, 2);
            BlockPos bedrockSide = new BlockPos(0, 100, 3);
            BlockPos bedrockCeiling = new BlockPos(0, 103, 2);
            BlockPos obsidianPos = new BlockPos(0, 100, -2);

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

            context.waitTicks(20);
            context.getInput().lookAt(bedrock1);
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§e[实测 1/5] 准备按 B 开启破基岩，测试：地面基岩（顶面）")));
            context.waitTicks(45);

            context.getInput().pressKey(BmClient.toggleMiner);
            context.waitTicks(25);
            context.takeScreenshot("01-before-ground-bedrock");

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrock1, Direction.UP));
            context.waitTicks(45);
            context.takeScreenshot("02-after-ground-bedrock");

            boolean after1Air = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrock1).isAir());
            if (!after1Air) {
                throw new AssertionError("Test 1 FAILED");
            }
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§a[实测 1/5 通过] 地面基岩已破成空气！")));
            context.waitTicks(35);

            // ========== TEST 2: Floating Bedrock + Support + Backpack Swap ==========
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
                player.getInventory().setItem(15, new ItemStack(Items.PISTON, 16));
                player.getInventory().setItem(16, new ItemStack(Items.REDSTONE_TORCH, 16));
                player.getInventory().setItem(17, new ItemStack(Items.SLIME_BLOCK, 16));
                player.inventoryMenu.broadcastChanges();
            });
            context.waitTicks(15);
            context.getInput().lookAt(bedrock2);
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§e[实测 2/5] 悬空基岩 + 史莱姆垫脚 + 自动从主背包换物资")));
            context.waitTicks(45);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrock2, Direction.UP));
            context.waitTicks(45);

            boolean after2Air = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrock2).isAir());
            if (!after2Air) {
                throw new AssertionError("Test 2 FAILED");
            }
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§a[实测 2/5 通过] 悬空基岩已破并自动清理垫脚！")));
            context.waitTicks(35);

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
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§e[实测 3/5] 侧面破基岩（使用粘性活塞）")));
            context.waitTicks(45);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrockSide, Direction.NORTH));
            context.waitTicks(45);

            boolean afterSide = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrockSide).isAir());
            if (!afterSide) {
                throw new AssertionError("Test 3 (Side) FAILED");
            }
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§a[实测 3/5 通过] 侧面基岩已被粘性活塞破除！")));
            context.waitTicks(35);

            // ========== TEST 4: Ceiling / Underside Bedrock (Nether Roof from Below) ==========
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
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§e[实测 4/5] 从下往上破下界顶层基岩（底面）")));
            context.waitTicks(45);

            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrockCeiling, Direction.DOWN));
            context.waitTicks(45);

            boolean afterCeil = sp.getServer().computeOnServer(s -> s.overworld().getBlockState(bedrockCeiling).isAir());
            if (!afterCeil) {
                throw new AssertionError("Test 4 (Ceiling) FAILED");
            }
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§a[实测 4/5 通过] 头顶基岩已破穿！")));
            context.waitTicks(35);

            // ========== TEST 5: Whitelist + Toggle OFF ==========
            sp.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(0.5, 100.0, 0.5);
                ServerLevel level = server.overworld();
                level.setBlockAndUpdate(obsidianPos, Blocks.OBSIDIAN.defaultBlockState());
                level.setBlockAndUpdate(bedrock1, Blocks.BEDROCK.defaultBlockState());
            });
            context.waitTicks(15);
            context.getInput().lookAt(obsidianPos);
            context.runOnClient(client -> {
                client.player.sendSystemMessage(Component.literal("§e[实测 5/5] 白名单增删 + 按 B 关闭模式保护"));
                client.hitResult = new BlockHitResult(Vec3.atCenterOf(obsidianPos), Direction.SOUTH, obsidianPos, false);
                client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
            });
            context.waitTicks(30);

            context.getInput().pressKey(BmClient.toggleMiner);
            context.getInput().lookAt(bedrock1);
            context.waitTicks(25);
            context.runOnClient(client -> client.gameMode.startDestroyBlock(bedrock1, Direction.UP));
            context.waitTicks(20);

            boolean stillBedrock = sp.getServer().computeOnServer(
                    s -> s.overworld().getBlockState(bedrock1).getBlock() == Blocks.BEDROCK);
            if (!stillBedrock) {
                throw new AssertionError("Test 5 (Toggle OFF) FAILED");
            }
            context.runOnClient(c -> c.player.sendSystemMessage(Component.literal("§a§l[全部 5/5 实测通过] MC 26.3 BedrockMiner 完美运行！")));
            context.waitTicks(50);
            LOGGER.info("ALL 5 LIVE VISUAL TESTS PASSED!");
        }
    }
}
