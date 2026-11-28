package fr.sds.uhc;

import fr.sds.uhc.roles.Role;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class GamePlayer {

    private final UUID uuid;
    private final String name;
    private Role role;
    private boolean alive = true;
    private boolean revealed;
    private int kills;
    private long nextPowerAt;
    private long silencedUntil;
    private Location deathLocation;
    private ItemStack[] deathContents;
    private ItemStack[] deathArmor;
    private double deathMaxHealth = 20;
    private int deathLevel;

    public GamePlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.name = player.getName();
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
    }

    public int getKills() {
        return kills;
    }

    public void addKill() {
        kills++;
    }

    public long getNextPowerAt() {
        return nextPowerAt;
    }

    public void setNextPowerAt(long nextPowerAt) {
        this.nextPowerAt = nextPowerAt;
    }

    public long getSilencedUntil() {
        return silencedUntil;
    }

    public void setSilencedUntil(long silencedUntil) {
        this.silencedUntil = silencedUntil;
    }

    public Location getDeathLocation() {
        return deathLocation;
    }

    public void setDeathLocation(Location deathLocation) {
        this.deathLocation = deathLocation;
    }

    /** Copie l'inventaire, l'armure, la vie max et le niveau au moment de la mort (pour /sds revive). */
    public void snapshot(Player p) {
        deathContents = copy(p.getInventory().getContents());
        deathArmor = copy(p.getInventory().getArmorContents());
        deathMaxHealth = p.getMaxHealth();
        deathLevel = p.getLevel();
    }

    private static ItemStack[] copy(ItemStack[] src) {
        ItemStack[] out = new ItemStack[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = src[i] == null ? null : src[i].clone();
        }
        return out;
    }

    public ItemStack[] getDeathContents() {
        return deathContents;
    }

    public ItemStack[] getDeathArmor() {
        return deathArmor;
    }

    public double getDeathMaxHealth() {
        return deathMaxHealth;
    }

    public int getDeathLevel() {
        return deathLevel;
    }
}
