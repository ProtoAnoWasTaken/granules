package com.protoano.granules.client;

public interface ArmorCamouflageState {
    float granules$armorOpacity();

    void granules$armorOpacity(float opacity);

    static float opacity(Object state) {
        if (state instanceof ArmorCamouflageState camouflage) {
            return camouflage.granules$armorOpacity();
        }
        return 1;
    }

    static int tint(int color, Object state) {
        int alpha = Math.round((color >>> 24) * opacity(state));
        return (alpha << 24) | (color & 0xFFFFFF);
    }
}
