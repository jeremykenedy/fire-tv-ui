package com.jeremykenedy.firetv.ui;

public final class HomeContentSlot {
    public final String key;
    public final int column;
    public final int card;

    HomeContentSlot(String key, int column, int card) {
        this.key = key; this.column = column; this.card = card;
    }
}
