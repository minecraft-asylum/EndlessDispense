package probe;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Item;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds each case in a flat world next to the spawn, runs it, writes ittest-result.txt (one PASS or FAIL line
 * per check) and stops the server. Every case that relies on a hopper or an explosion has a plain block beside
 * it that must change, so a check cannot pass because nothing happened.
 */
public final class Probe extends JavaPlugin {

    private final NamespacedKey supplyKey = new NamespacedKey("endlessdispense", "infinite_supply");
    private final List<String> results = new ArrayList<>();
    private World world;
    private int baseY;

    private Block feedEndless, feedHopper, feedPlain;
    private Block drainEndless, drainHopper, drainPlainHopper;
    private Block dirtDropper, dirtChest, swordDropper, swordChest;
    private Block swordDispenser;
    private Block boomEndless, boomPlain;

    @Override
    public void onEnable() {
        getServer().getScheduler().runTaskLater(this, this::setUp, 40L);
    }

    private void setUp() {
        world = Bukkit.getWorlds().get(0);
        baseY = world.getHighestBlockYAt(0, 0) + 3;
        for (int cx = -1; cx <= 3; cx++) for (int cz = -1; cz <= 1; cz++) world.getChunkAt(cx, cz).addPluginChunkTicket(this);

        // A hopper above an endless dispenser would feed it
        feedEndless = endless(place(0, 0, 0, Material.DISPENSER, BlockFace.NORTH, new ItemStack(Material.ARROW, 64)));
        feedHopper = place(0, 0, 1, Material.HOPPER, BlockFace.DOWN, new ItemStack(Material.DIAMOND, 5));
        feedPlain = place(4, 0, 0, Material.DISPENSER, BlockFace.NORTH, new ItemStack(Material.ARROW, 64));
        place(4, 0, 1, Material.HOPPER, BlockFace.DOWN, new ItemStack(Material.DIAMOND, 5));

        // A hopper below an endless dispenser would drain it
        drainEndless = endless(place(8, 0, 1, Material.DISPENSER, BlockFace.NORTH, new ItemStack(Material.COBBLESTONE, 64)));
        drainHopper = place(8, 0, 0, Material.HOPPER, BlockFace.EAST, null);
        place(12, 0, 1, Material.DISPENSER, BlockFace.NORTH, new ItemStack(Material.COBBLESTONE, 64));
        drainPlainHopper = place(12, 0, 0, Material.HOPPER, BlockFace.EAST, null);

        // Endless droppers pushing into a chest: before 26.4 that fires no BlockPreDispenseEvent
        dirtDropper = endless(place(16, 0, 0, Material.DROPPER, BlockFace.SOUTH, new ItemStack(Material.DIRT, 64)));
        dirtChest = place(16, 1, 0, Material.CHEST, null, null);
        swordDropper = endless(place(20, 0, 0, Material.DROPPER, BlockFace.SOUTH, new ItemStack(Material.IRON_SWORD)));
        swordChest = place(20, 1, 0, Material.CHEST, null, null);

        // An unstackable item dispensed into the world
        swordDispenser = endless(place(24, 0, 0, Material.DISPENSER, BlockFace.SOUTH, new ItemStack(Material.IRON_SWORD)));

        boomEndless = endless(place(28, 0, 0, Material.DISPENSER, BlockFace.NORTH, null));
        boomPlain = place(30, 0, 0, Material.DISPENSER, BlockFace.NORTH, null);

        for (int i = 0; i < 3; i++) {
            getServer().getScheduler().runTaskLater(this, () -> {
                pulse(16);
                pulse(20);
                pulse(24);
            }, 10L + i * 20L);
        }
        getServer().getScheduler().runTaskLater(this, () -> {
            TNTPrimed tnt = world.spawn(at(29, 0, 0).getLocation().add(0.5, 0, 0.5), TNTPrimed.class);
            tnt.setFuseTicks(1);
        }, 20L);
        getServer().getScheduler().runTaskLater(this, this::check, 120L);
    }

    private void check() {
        results.add("INFO server " + Bukkit.getVersion());
        expect("hopper cannot feed an endless dispenser", count(feedEndless, Material.DIAMOND) == 0 && count(feedHopper, Material.DIAMOND) == 5,
                "endless has %d diamonds, hopper %d", count(feedEndless, Material.DIAMOND), count(feedHopper, Material.DIAMOND));
        expect("control: hopper feeds a plain dispenser", count(feedPlain, Material.DIAMOND) == 5,
                "plain has %d diamonds", count(feedPlain, Material.DIAMOND));
        expect("hopper cannot drain an endless dispenser", count(drainEndless, Material.COBBLESTONE) == 64 && count(drainHopper, Material.COBBLESTONE) == 0,
                "endless has %d cobblestone, hopper %d", count(drainEndless, Material.COBBLESTONE), count(drainHopper, Material.COBBLESTONE));
        expect("control: hopper drains a plain dispenser", count(drainPlainHopper, Material.COBBLESTONE) > 0,
                "hopper has %d cobblestone", count(drainPlainHopper, Material.COBBLESTONE));
        expect("endless dropper fills a chest and stays full", count(dirtChest, Material.DIRT) == 3 && count(dirtDropper, Material.DIRT) == 64,
                "chest has %d dirt, dropper %d", count(dirtChest, Material.DIRT), count(dirtDropper, Material.DIRT));
        expect("endless dropper keeps an unstackable item", count(swordChest, Material.IRON_SWORD) == 3 && count(swordDropper, Material.IRON_SWORD) == 1,
                "chest has %d swords, dropper %d", count(swordChest, Material.IRON_SWORD), count(swordDropper, Material.IRON_SWORD));
        long dispensed = world.getNearbyEntities(at(24, 1, 0).getLocation(), 16, 16, 16).stream()
                .filter(e -> e instanceof Item item && item.getItemStack().getType() == Material.IRON_SWORD).count();
        expect("endless dispenser keeps an unstackable item", count(swordDispenser, Material.IRON_SWORD) == 1 && dispensed == 3,
                "dispenser has %d swords, %d dispensed", count(swordDispenser, Material.IRON_SWORD), dispensed);
        expect("explosion leaves an endless dispenser", boomEndless.getType() == Material.DISPENSER, "it is %s", boomEndless.getType());
        expect("control: explosion destroys a plain dispenser", boomPlain.getType() == Material.AIR, "it is %s", boomPlain.getType());
        File config = new File(getDataFolder().getParentFile(), "EndlessDispense/config.yml");
        String written;
        try {
            written = config.exists() ? Files.readString(config.toPath()) : "";
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        expect("fresh config.yml has update-check and no migrate_legacy", written.contains("update-check: true") && !written.contains("migrate_legacy"),
                "config.yml reads: %s", written.isEmpty() ? "(missing)" : written.replace('\n', ' '));

        try {
            Files.write(new File("ittest-result.txt").toPath(), results);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Bukkit.shutdown();
    }

    private void expect(String name, boolean passed, String detail, Object... args) {
        results.add(passed ? "PASS " + name : "FAIL " + name + ": " + String.format(detail, args));
    }

    private Block at(int x, int z, int dy) {
        return world.getBlockAt(x, baseY + dy, z);
    }

    private Block place(int x, int z, int dy, Material type, BlockFace facing, ItemStack content) {
        Block block = at(x, z, dy);
        block.setType(type, false);
        if (facing != null && block.getBlockData() instanceof Directional directional) {
            directional.setFacing(facing);
            block.setBlockData(directional, false);
        }
        if (content != null) inventory(block).setItem(0, content);
        return block;
    }

    private Block endless(Block block) {
        TileState state = (TileState) block.getState();
        state.getPersistentDataContainer().set(supplyKey, PersistentDataType.BYTE, (byte) 1);
        state.update(true, false);
        return block;
    }

    /** Powers the block north of x for a moment. */
    private void pulse(int x) {
        Block power = at(x, -1, 0);
        power.setType(Material.REDSTONE_BLOCK);
        getServer().getScheduler().runTaskLater(this, () -> power.setType(Material.AIR), 6L);
    }

    private Inventory inventory(Block block) {
        return ((InventoryHolder) block.getState()).getInventory();
    }

    private int count(Block block, Material type) {
        int n = 0;
        for (ItemStack item : inventory(block).getContents()) if (item != null && item.getType() == type) n += item.getAmount();
        return n;
    }
}
