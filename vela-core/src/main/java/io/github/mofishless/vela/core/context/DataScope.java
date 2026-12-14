package io.github.mofishless.vela.core.context;

import java.util.Set;

public record DataScope(
        boolean all,
        boolean includeSelf,
        Set<String> orgNoEquals,
        Set<String> orgNoPrefixes
) {

    public DataScope {
        orgNoEquals = orgNoEquals == null ? Set.of() : Set.copyOf(orgNoEquals);
        orgNoPrefixes = orgNoPrefixes == null ? Set.of() : Set.copyOf(orgNoPrefixes);
    }

    public static DataScope ofAll() {
        return new DataScope(true, false, Set.of(), Set.of());
    }

    public static DataScope none() {
        return new DataScope(false, false, Set.of(), Set.of());
    }

    public static DataScope selfOnly() {
        return new DataScope(false, true, Set.of(), Set.of());
    }

    public boolean hasAnyCondition() {
        return includeSelf || !orgNoEquals.isEmpty() || !orgNoPrefixes.isEmpty();
    }
}
