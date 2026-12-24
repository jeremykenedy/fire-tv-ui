package com.jeremykenedy.firetv.ui;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public final class TonightOrderTest {
    public static void main(String[] args) {
        List<String> all = Arrays.asList("a", "b", "c", "d");
        TonightOrder queue = new TonightOrder("", new HashSet<>(all));
        if (!queue.visible(all).equals(all)) throw new AssertionError("Legacy list order changed");
        queue.move(all, "d", 0);
        queue = new TonightOrder(queue.stored(), new HashSet<>(all));
        if (!queue.visible(all).equals(Arrays.asList("d", "a", "b", "c")))
            throw new AssertionError("Moving to first must shift the other titles");
        queue.move(Arrays.asList("b", "c", "d"), "d", 2);
        if (!queue.visible(all).equals(Arrays.asList("b", "a", "c", "d")))
            throw new AssertionError("Returning title lost its place");
        queue.remove("b");
        if (!queue.visible(all).equals(Arrays.asList("a", "c", "d", "b")))
            throw new AssertionError("A saved title reused its old position");
        if (!new TonightOrder("b,b,deleted,a", new HashSet<>(all)).stored().equals("b,a"))
            throw new AssertionError("Stale entries survived");
    }
}
