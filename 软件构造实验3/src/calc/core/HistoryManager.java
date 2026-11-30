package calc.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 计算历史管理器。
 *
 * <p>最新记录放在列表首位，最多保留 50 条；达到上限后自动淘汰最旧的一条。
 * 该管理类不依赖界面，测试可以直接检查列表顺序、容量和清空行为。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class HistoryManager {

    /** 历史记录上限。 */
    public static final int MAX_ENTRIES = 50;

    private final int capacity;
    private final List<HistoryEntry> entries = new ArrayList<>();

    /**
     * 使用默认上限 50 创建历史管理器。
     */
    public HistoryManager() {
        this(MAX_ENTRIES);
    }

    /**
     * 创建指定容量的历史管理器。
     *
     * @param capacity 最大记录数，必须大于 0
     */
    public HistoryManager(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("历史容量必须大于 0");
        }
        this.capacity = capacity;
    }

    /**
     * 添加一条历史记录，新记录位于列表首位。
     *
     * @param expression 不含等号的表达式
     * @param result     计算结果
     */
    public void add(String expression, BigDecimal result) {
        entries.add(0, new HistoryEntry(expression, result));
        while (entries.size() > capacity) {
            entries.remove(entries.size() - 1);
        }
    }

    /**
     * 返回当前历史快照，调用者不能修改内部列表。
     *
     * @return 从新到旧排列的记录
     */
    public List<HistoryEntry> getEntries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    /**
     * 返回当前记录数。
     *
     * @return 记录数
     */
    public int size() {
        return entries.size();
    }

    /**
     * 判断是否没有历史记录。
     *
     * @return 空返回 true
     */
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /**
     * 清空全部历史记录。
     */
    public void clear() {
        entries.clear();
    }

    /**
     * 返回允许保存的最大条数。
     *
     * @return 容量
     */
    public int getCapacity() {
        return capacity;
    }
}
