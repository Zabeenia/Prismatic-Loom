package zabeenia.prismaticcarpets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PrismaticCarpetData(
        String carpet,
        String pattern,
        String border,
        boolean layersSwapped,
        int patternRotation
) {
    public PrismaticCarpetData(String carpet, String pattern, String border, boolean layersSwapped) {
        this(carpet, pattern, border, layersSwapped, 0);
    }

    public PrismaticCarpetData {
        patternRotation = normalizeRotation(pattern, patternRotation);
    }

    // Clockwise quarter turns relative to the facing. Empty patterns must stack identically.
    static int normalizeRotation(String pattern, int turns) {
        return pattern.isEmpty() || turns < 0 || turns > 3 ? 0 : turns;
    }

    public static final Codec<PrismaticCarpetData> CODEC =
            RecordCodecBuilder.create(builder ->
                    builder.group(
                            Codec.STRING.fieldOf("carpet")
                                    .forGetter(PrismaticCarpetData::carpet),
                            Codec.STRING.optionalFieldOf("pattern", "")
                                    .forGetter(PrismaticCarpetData::pattern),
                            Codec.STRING.optionalFieldOf("border", "")
                                    .forGetter(PrismaticCarpetData::border),
                            Codec.BOOL.optionalFieldOf("layers_swapped", false)
                                    .forGetter(PrismaticCarpetData::layersSwapped),
                            Codec.intRange(0, 3).optionalFieldOf("pattern_rotation", 0)
                                    .forGetter(PrismaticCarpetData::patternRotation)
                    ).apply(builder, PrismaticCarpetData::new)
            );

    public static final StreamCodec<FriendlyByteBuf, PrismaticCarpetData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    PrismaticCarpetData::carpet,
                    ByteBufCodecs.STRING_UTF8,
                    PrismaticCarpetData::pattern,
                    ByteBufCodecs.STRING_UTF8,
                    PrismaticCarpetData::border,
                    ByteBufCodecs.BOOL,
                    PrismaticCarpetData::layersSwapped,
                    ByteBufCodecs.VAR_INT,
                    PrismaticCarpetData::patternRotation,
                    PrismaticCarpetData::new
            );
}
