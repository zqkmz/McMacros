package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mcmacros.macro.client.api.library.impl.FWorld;
import com.mcmacros.macro.client.tick.TPSData;

import java.util.LinkedList;
import java.util.List;

@Mixin(ClientPacketListener.class)
@DocletIgnore
public class MixinClientPlayNetworkHandler {

    @Unique
    long mcmacros$lastServerTimeRecvTime = 0;

    @Unique
    long mcmacros$lastServerTimeRecvTick = 0;

    @Unique
    List<TPSData> mcmacros$tpsData1M = new LinkedList<>();
    @Unique
    List<TPSData> mcmacros$tpsData5M = new LinkedList<>();
    @Unique
    List<TPSData> mcmacros$tpsData15M = new LinkedList<>();

    @Unique
    private final Object mcmacros$timeSync = new Object();

    @Inject(at = @At("HEAD"), method = "handleSetTime")
    public void onServerTime(ClientboundSetTimePacket packet, CallbackInfo info) {
        synchronized (mcmacros$timeSync) {
            final long tick = packet.gameTime();
            final long time = System.currentTimeMillis();
            if (tick != mcmacros$lastServerTimeRecvTick) {
                double mspt = (double) (time - mcmacros$lastServerTimeRecvTime) / (double) (tick - mcmacros$lastServerTimeRecvTick);
                // if just joined
                if (mcmacros$lastServerTimeRecvTick == 0) {
                    mcmacros$lastServerTimeRecvTime = time;
                    mcmacros$lastServerTimeRecvTick = tick;
                    return;
                }
                // if recorded more than 1000 ticks in a second, reset mspt to value for 25 tps
                // this is probably bed sleeping...
                if (mspt < 1) {
                    mspt = 40;
                }

                mcmacros$lastServerTimeRecvTime = time;
                mcmacros$lastServerTimeRecvTick = tick;

                FWorld.serverInstantTPS = 1000 / mspt;
                mcmacros$tpsData1M.add(new TPSData(time, FWorld.serverInstantTPS));
                if (time - mcmacros$tpsData1M.get(0).recvTime > 60000) {
                    mcmacros$tpsData1M.remove(0);
                }
                FWorld.server1MAverageTPS = mcmacros$tpsData1M.stream().reduce(0D, (res, data) -> res + data.tps, Double::sum) / (double) mcmacros$tpsData1M.size();
                if (mcmacros$tpsData5M.isEmpty() || time - mcmacros$tpsData5M.get(mcmacros$tpsData5M.size() - 1).recvTime > 60000) {
                    mcmacros$tpsData5M.add(new TPSData(time, FWorld.server1MAverageTPS));
                }
                if (time - mcmacros$tpsData5M.get(0).recvTime > 60000 * 5) {
                    mcmacros$tpsData5M.remove(0);
                }
                FWorld.server5MAverageTPS = mcmacros$tpsData5M.stream().reduce(0D, (res, data) -> res + data.tps, Double::sum) / (double) mcmacros$tpsData5M.size();
                if (mcmacros$tpsData15M.isEmpty() || time - mcmacros$tpsData15M.get(mcmacros$tpsData15M.size() - 1).recvTime > 60000 * 5) {
                    mcmacros$tpsData15M.add(new TPSData(time, FWorld.server5MAverageTPS));
                }
                if (time - mcmacros$tpsData15M.get(0).recvTime > 60000 * 15) {
                    mcmacros$tpsData15M.remove(0);
                }
                FWorld.server15MAverageTPS = mcmacros$tpsData15M.stream().reduce(0D, (res, data) -> res + data.tps, Double::sum) / (double) mcmacros$tpsData15M.size();
            }
        }
    }

    @Inject(at = @At("TAIL"), method = "handleLogin")
    public void onGameJoin(ClientboundLoginPacket packet, CallbackInfo info) {
        synchronized (mcmacros$timeSync) {
            mcmacros$lastServerTimeRecvTime = 0;
            mcmacros$lastServerTimeRecvTick = 0;

            mcmacros$tpsData1M.clear();
            mcmacros$tpsData5M.clear();
            mcmacros$tpsData15M.clear();
        }
    }

}
