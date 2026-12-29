package com.yiva.thejudgement.entity;

final class RefundPolicy {
    static boolean qualifies(boolean playersOnly, boolean player, boolean hurt, boolean direct, boolean firing) {
        return playersOnly ? player && hurt : direct && firing;
    }
}
