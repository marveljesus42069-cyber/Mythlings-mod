package dev.mythlings.client;

import dev.mythlings.core.AnimStyle;
import dev.mythlings.core.CaptureSeq;
import dev.mythlings.core.RidePhase;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MythlingRenderState extends LivingEntityRenderState {
    public boolean shiny;
    public String variant = "";   // species id, or the form id while transformed
    public AnimStyle animStyle;   // ability animation playing, or null
    public float animT;           // 0..1 progress through it
    public float hurt;            // 1 right after being hit, fading to 0
    public float vy;              // vertical speed, for jump/fall poses
    public boolean airborne;
    public boolean inWater;       // swimming pose
    public CaptureSeq capture;    // capture animation playing, or null
    public float captureT = -1f;  // ticks since the orb hit
    public RidePhase ridePhase = RidePhase.GROUND;   // riding: takeoff / flight / glide / landing (GROUND when not flying)
    public float rideT = 1f;      // 0..1 through a timed ride phase
    public boolean ridden, rideSprint;
    public int carry;   // PickupRules.Carry ordinal: 0 none, 1 shoulder, 2 arms
}
