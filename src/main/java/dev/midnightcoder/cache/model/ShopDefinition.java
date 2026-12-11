package dev.midnightcoder.cache.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * A shop and what it keeps in stock. The NPC with {@link #getNpcId()} runs it.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
public class ShopDefinition implements Serializable {
    private static final Pattern STOCK_FORMAT = Pattern.compile("^(\\d+:\\d+)(,\\d+:\\d+)*$");

    public record StockEntry(int itemId, int amount) implements Serializable {
    }

    private final int id;

    private String name = "New shop";
    private int npcId = -1;
    /** A general store buys any tradeable item; other shops only buy what they stock. */
    private boolean generalStore;
    /** Stored as {@code itemId:amount,itemId:amount} so it stays a single editable column. */
    private String stock = "";

    public ShopDefinition(int id) {
        this.id = id;
    }

    public static boolean isValidStock(String stock) {
        return stock != null && (stock.isBlank() || STOCK_FORMAT.matcher(stock.strip()).matches());
    }

    public List<StockEntry> parseStock() {
        if (!isValidStock(stock)) {
            throw new IllegalStateException("Shop %d has malformed stock: '%s'".formatted(id, stock));
        }
        var entries = new ArrayList<StockEntry>();
        if (stock.isBlank()) {
            return entries;
        }
        for (var entry : stock.strip().split(",")) {
            var parts = entry.split(":");
            entries.add(new StockEntry(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
        }
        return List.copyOf(entries);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNpcId() {
        return npcId;
    }

    public void setNpcId(int npcId) {
        this.npcId = npcId;
    }

    public boolean isGeneralStore() {
        return generalStore;
    }

    public void setGeneralStore(boolean generalStore) {
        this.generalStore = generalStore;
    }

    public String getStock() {
        return stock;
    }

    public void setStock(String stock) {
        this.stock = stock == null ? "" : stock;
    }
}
