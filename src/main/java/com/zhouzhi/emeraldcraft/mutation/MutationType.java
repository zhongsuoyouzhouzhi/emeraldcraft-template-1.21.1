package com.zhouzhi.emeraldcraft.mutation;

public enum MutationType {
    STORM("mutation.emeraldcraft.storm"),
    AVALANCHE("mutation.emeraldcraft.avalanche"),
    MELTDOWN("mutation.emeraldcraft.meltdown"),
    INUNDATE("mutation.emeraldcraft.inundate"),
    BURIAL("mutation.emeraldcraft.burial");

    private final String translationKey;

    MutationType(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return this.translationKey;
    }
}
