package com.yiva.thejudgement.network;

import com.yiva.thejudgement.api.JudgementAPI.Sync;
import com.yiva.thejudgement.network.packet.BeamControlC2SPacket;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class ModMessages {
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2")
            .playToServer(BeamControlC2SPacket.TYPE,StreamCodec.ofMember(BeamControlC2SPacket::encode,BeamControlC2SPacket::decode),
                    (packet,ctx)->packet.handle((ServerPlayer)ctx.player()))
            .playToClient(Sync.TYPE,StreamCodec.ofMember(Sync::encode,Sync::decode),(packet,ctx)->packet.handle());
    }
    public static void sendToServer(BeamControlC2SPacket packet) {
        PacketDistributor.sendToServer(packet);
    }
}
