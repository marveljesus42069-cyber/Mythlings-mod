#!/usr/bin/env python3
"""Gives joke-named moves real, plain move names (display name only; ids stay). Idempotent. Run from repo root."""
import re,sys
R = {
"pillow_bonk":"Pound","lullaby_puff":"Soothing Breath","noodle_slap":"Whip Slap","steamroll":"Steamroller","spit_wad":"Quick Shot",
"confetti_pop":"Burst Shot","stink_eye":"Piercing Glare","pebble_flick":"Pebble Shot","ruckus":"Uproar","tantrum":"Rampage",
"mega_sneeze":"Sonic Blast","brace_up":"Brace","snack_break":"Recover","slumber_slam":"Dreambreaker","nightcap_whip":"Night Whip",
"wax_drip":"Molten Drip","wick_flare":"Flare Burst","hot_potato":"Heat Tackle","smoulder_nuzzle":"Smolder Strike","ember_spit":"Ember",
"fireball_burp":"Fireball","flare_gun":"Flare Shot","ash_fling":"Ash Cloud","bonfire_stomp":"Blaze Stomp","heat_shimmer":"Heat Wave",
"stoke":"Fire Up","hearth_hug":"Warming Embers","candelabra_volley":"Fire Volley","inferno_wick":"Inferno","tong_swing":"Searing Swing",
"dribble_dunk":"Aqua Tackle","fin_flick":"Fin Slash","bubble_barge":"Bubble Rush","wet_noodle":"Tail Splash","squirt":"Water Gun",
"pearl_pop":"Pearl Shot","ink_blot":"Ink Spray","belly_wave":"Tidal Wave","whirlpool_waltz":"Whirlpool","drizzle_burst":"Rain Burst",
"kelp_cloak":"Kelp Shield","tide_nap":"Tidal Rest","sting_tendril":"Tentacle Sting","tidal_crash":"Crashing Tide","snorkel_geyser":"Water Geyser",
"splash":"Water Jet","leaf_whap":"Leaf Slap","bramble_hug":"Bramble Grip","sprout_ram":"Sprout Charge","creeper_trip":"Creeping Vines",
"seed_spit":"Seed Shot","thorn_toss":"Thorn Throw","sunbeam_sip":"Sunbeam","spore_sprinkle":"Spore Cloud","bark_up":"Bark Armor",
"photosynth_nap":"Photosynthesis","moss_slosh":"Moss Splash","gush_barrel":"Sap Cannon","static_nip":"Static Bite","zip_dash":"Volt Dash",
"tangle_zap":"Chain Spark","fizzle_bolt":"Spark Bolt","arc_flick":"Arc Flash","thunder_hiccup":"Thunder Pulse","pop_rocks":"Crackle Burst",
"shock_waltz":"Shock Wave","storm_sneeze":"Storm Blast","static_cling":"Static Field","capacitor_nap":"Recharge","slither_shock":"Electro Strike",
"chill_nudge":"Chill Touch","icicle_poke":"Icicle Stab","slush_slap":"Slush Strike","glide_tackle":"Ice Slide","sleet_spit":"Sleet Shot",
"hail_hurl":"Hailstone","flurry_pop":"Flurry","shiver_wave":"Cold Wave","frost_coat":"Frost Armor","hibernate_hum":"Hibernate",
"snowball_toss":"Snowball","noggin_bonk":"Ice Headbutt","stag_charge":"Antler Charge","flutter_bump":"Wing Slap","talon_tap":"Talon Strike",
"whirl_swipe":"Gust Swipe","dive_peck":"Dive Strike","wind_whistle":"Whistling Wind","cotton_gust":"Soft Gust","twister_toss":"Twister",
"pinfeather_pop":"Feather Shot","tuck_and_drift":"Wind Veil","cloud_cuddle":"Cloud Rest","tempest_flap":"Tempest Wing","feather_barrage":"Feather Storm",
"pebble_punch":"Rock Punch","rubble_rumble":"Rubble Crush","grit_grind":"Gravel Grind","rockslide_rush":"Rockslide","gravel_gob":"Gravel Shot",
"geode_lob":"Geode Throw","dust_cough":"Dust Blast","tremor_tap":"Tremor","stoneface":"Stone Wall","moss_over":"Mossy Rest","shell_up":"Withdraw",
"nibble_nip":"Poison Nip","gooey_grab":"Sticky Grip","tail_prick":"Tail Sting","pounce_and_pout":"Toxic Pounce","drool_dart":"Acid Dart",
"mist_mutter":"Toxic Mist","gas_giggle":"Gas Cloud","slime_stomp":"Sludge Stomp","pustule_pop":"Venom Burst","rubbery_hide":"Rubber Hide",
"sleep_it_off":"Rest","cap_slam":"Mushroom Slam","creep_nibble":"Shadow Nip","pounce_in_dark":"Night Pounce","sulk_slam":"Dark Slam",
"dusk_spit":"Dusk Shot","nightmare_nibble":"Nightmare Bite","shadow_sneeze":"Shadow Pulse","lights_out":"Blackout","boo_stomp":"Haunt Stomp",
"umbrage_spin":"Shadow Spin","wisp_away":"Phase Shift","dream_sip":"Dream Drain","gloom_slick":"Murk Spray","puddle_lunge":"Shadow Lunge",
"glint_nudge":"Glint Strike","halo_bonk":"Halo Strike","ribbon_lash":"Light Ribbon","twinkle_spit":"Twinkle Shot","prism_pew":"Prism Beam",
"lantern_lob":"Lantern Flash","sparkle_pop":"Sparkle Burst","gleam_gavotte":"Radiant Dance","shine_shield":"Light Shield","glow_nap":"Glow Rest",
"rev_and_ram":"Rev Ram","bolt_bark":"Bolt Shot","rivet_rattle":"Rivet Shot","cog_catapult":"Cog Launch","steam_squeak":"Steam Jet",
"clatter_clap":"Gear Clash","pressure_release":"Pressure Burst","plating_up":"Plating","oil_and_polish":"Self Repair","spring_snap":"Spring Strike",
"overwind":"Overdrive","clank_guard":"Iron Guard",
}
p="src/main/java/dev/mythlings/core/Ability.java"; t=open(p).read(); n=0
for i,nm in R.items():
    pat=re.compile(r'(\("%s",\s*)"[^"]*"'%i)
    t,c=pat.subn(lambda m:m.group(1)+'"%s"'%nm,t); n+=c
    if c==0: print("MISSING",i)
open(p,"w").write(t); print("renamed",n)
