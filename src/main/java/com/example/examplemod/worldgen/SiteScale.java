package com.example.examplemod.worldgen;

/** Local blueprint coordinates only. World coordinates, chunk sizes and placement spacing never scale. */
enum SiteScale {
    ORIGINAL(160), KAIYUAN(272), QINGJING(256), GUANDI(272), CAOAN(228);

    private final int sourceWidth;
    SiteScale(int sourceWidth) { this.sourceWidth = sourceWidth; }

    int length(int blocks) { return (int)Math.round(blocks * 160.0 / sourceWidth); }
    int cell(int original) { return (int)Math.floor((original + 0.5) * 160 / sourceWidth); }
    int sourceCell(int compact) { return (int)Math.floor((compact + 0.5) * sourceWidth / 160); }
    String tiles(String name) { return (this == ORIGINAL ? "" : "compact/") + name + "/"; }
}
