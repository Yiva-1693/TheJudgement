package com.yiva.thejudgement.network;

import com.yiva.thejudgement.api.JudgementAPI;
import com.yiva.thejudgement.TheJudgement;
import com.yiva.thejudgement.network.packet.BeamControlC2SPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {

    private static final String PROTOCOL_VERSION = "2";
    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(TheJudgement.MOD_ID, "main"),
                    () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals,
                    PROTOCOL_VERSION::equals
            );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.registerMessage(
                packetId++,
                BeamControlC2SPacket.class,
                BeamControlC2SPacket::encode,
                BeamControlC2SPacket::decode,
                BeamControlC2SPacket::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                packetId++, JudgementAPI.Sync.class,
                JudgementAPI.Sync::encode, JudgementAPI.Sync::decode, JudgementAPI.Sync::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT)
        );
        TheJudgement.LOGGER.info("Network messages registered!");
    }

    public static void sendToServer(BeamControlC2SPacket packet) {
        CHANNEL.sendToServer(packet);
    }
}
