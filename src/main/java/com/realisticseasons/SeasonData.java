package com.realisticseasons;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Saved in the overworld data folder, so the season survives restarts. */
public class SeasonData extends SavedData {
    private int season;
    private long ticks;
    private float snowDepth;

    public SeasonData() {}

    private SeasonData(int season, long ticks, float snowDepth) {
        this.season = season;
        this.ticks = ticks;
        this.snowDepth = snowDepth;
    }

    private static final Codec<SeasonData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("season", 0).forGetter((SeasonData d) -> d.season),
            Codec.LONG.optionalFieldOf("ticks", 0L).forGetter((SeasonData d) -> d.ticks),
            Codec.FLOAT.optionalFieldOf("snow_depth", 0.0F).forGetter((SeasonData d) -> d.snowDepth)
    ).apply(i, SeasonData::new));

    private static final SavedDataType<SeasonData> TYPE =
            new SavedDataType<>("realisticseasons", SeasonData::new, CODEC, null);

    public static SeasonData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public Season season() { return Season.byOrdinal(season); }
    public long ticks() { return ticks; }
    public int day() { return (int) Math.min(SeasonConfig.seasonDays(), ticks / Season.DAY_TICKS + 1); }
    public long ticksLeft() { return Math.max(0, SeasonConfig.seasonDays() * Season.DAY_TICKS - ticks); }
    public float snowDepth() { return snowDepth; }

    public void setSeason(Season value) {
        season = value.ordinal();
        ticks = 0;
        setDirty();
    }

    public void addTicks(long amount) {
        ticks += amount;
        setDirty();
    }

    public void setSnowDepth(float value) {
        float clamped = Math.max(0.0F, Math.min(6.0F, value));
        if (clamped != snowDepth) {
            snowDepth = clamped;
            setDirty();
        }
    }
}
