package com.example.mcpproxy.infrastructure.mcp;

/**
 * MCP客户端缓存统计信息
 */
public class ClientCacheStats {

    /**
     * 缓存中的客户端数量
     */
    private int size;

    /**
     * 缓存的最大容量
     */
    private int maxSize;

    /**
     * 缓存命中次数
     */
    private long hitCount;

    /**
     * 缓存未命中次数
     */
    private long missCount;

    /**
     * 缓存命中率
     */
    private double hitRate;

    /**
     * 创建的客户端总数
     */
    private long totalCreated;

    /**
     * 清理的客户端总数
     */
    private long totalEvicted;

    // Constructors
    public ClientCacheStats() {}

    public ClientCacheStats(int size, int maxSize, long hitCount, long missCount,
                           long totalCreated, long totalEvicted) {
        this.size = size;
        this.maxSize = maxSize;
        this.hitCount = hitCount;
        this.missCount = missCount;
        this.totalCreated = totalCreated;
        this.totalEvicted = totalEvicted;
        this.hitRate = calculateHitRate(hitCount, missCount);
    }

    private double calculateHitRate(long hitCount, long missCount) {
        long total = hitCount + missCount;
        return total == 0 ? 0.0 : (double) hitCount / total;
    }

    // Getters and Setters
    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public long getHitCount() {
        return hitCount;
    }

    public void setHitCount(long hitCount) {
        this.hitCount = hitCount;
        this.hitRate = calculateHitRate(hitCount, missCount);
    }

    public long getMissCount() {
        return missCount;
    }

    public void setMissCount(long missCount) {
        this.missCount = missCount;
        this.hitRate = calculateHitRate(hitCount, missCount);
    }

    public double getHitRate() {
        return hitRate;
    }

    public long getTotalCreated() {
        return totalCreated;
    }

    public void setTotalCreated(long totalCreated) {
        this.totalCreated = totalCreated;
    }

    public long getTotalEvicted() {
        return totalEvicted;
    }

    public void setTotalEvicted(long totalEvicted) {
        this.totalEvicted = totalEvicted;
    }

    @Override
    public String toString() {
        return "ClientCacheStats{" +
                "size=" + size +
                ", maxSize=" + maxSize +
                ", hitCount=" + hitCount +
                ", missCount=" + missCount +
                ", hitRate=" + String.format("%.2f", hitRate * 100) + "%" +
                ", totalCreated=" + totalCreated +
                ", totalEvicted=" + totalEvicted +
                '}';
    }
}



