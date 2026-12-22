package com.github.minecraftschurlimods.bibliocraft.content.printingtable;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

public record PrintingTableInputPacket(BlockPos pos, Optional<PrintingTableMode> mode, Optional<Integer> experience) {

    public PrintingTableInputPacket(BlockPos pos, PrintingTableMode mode)
    {
        this(pos, Optional.of(mode), Optional.empty());
    }

    public PrintingTableInputPacket(BlockPos pos, int experience)
    {
        this(pos, Optional.empty(), Optional.of(experience));
    }

    public void encode(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeBoolean(mode.isPresent());
        if (mode.isPresent())
        {
            PrintingTableMode.write(buf, mode.get());
        }
        buf.writeBoolean(experience.isPresent());
        if (experience.isPresent())
        {
            buf.writeInt(experience.get());
        }
    }

    public static PrintingTableInputPacket decode(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        Optional<PrintingTableMode> mode = buf.readBoolean() ? Optional.of(PrintingTableMode.read(buf)) : Optional.empty();
        Optional<Integer> experience = buf.readBoolean() ? Optional.of(buf.readInt()) : Optional.empty();
        return new PrintingTableInputPacket(pos, mode, experience);
    }

    public static void handle(PrintingTableInputPacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getSender() == null)
                return;
            Player player = ctx.get().getSender();
            BlockEntity be = player.level().getBlockEntity(msg.pos());
            if (!(be instanceof PrintingTableBlockEntity blockEntity))
                return;
            msg.mode().ifPresent(blockEntity::setMode);
            if (msg.experience().isPresent() && (player.isCreative() || player.totalExperience >= msg.experience().get()))
            {
                blockEntity.addExperience(msg.experience().get());
                player.giveExperiencePoints(-msg.experience().get());
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
