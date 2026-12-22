package com.github.minecraftschurlimods.bibliocraft.util;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/**
 * Helper interface that automatically implements
 * {@link StringRepresentable#getSerializedName()} using {@link Enum#name()}.
 */
public interface StringRepresentableEnum extends StringRepresentable
{
    String name();

    @Override
    default String getSerializedName()
    {
        return name().toLowerCase(Locale.ROOT);
    }
}
