package dev.mythlings.world;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/** The field guide every player gets once: a written book that walks a new player through the mod. */
public final class MythlingGuide {
    private MythlingGuide() {}

    static final String[] PAGES = {
        "FIELD GUIDE TO MYTHLINGS\n\nWelcome, Listener.\n\nMythlings roam on land, in water, in caves and in the sky. This book shows how to befriend them.",
        "1. CATCHING\n\nYou start with 10 Orbs. Throw one at a wild Mythling. Weaken it first: low health and a better orb help. Rarer ones resist more.",
        "2. YOUR PARTY\n\nRight-click an orb to send your Mythling out.\n\nSneak + empty hand: pick its favourite move.\nStick + sneak: stay or follow.\nBig ones can be ridden.",
        "3. BATTLES\n\nMoves have types: Flame melts Frost, Tide douses Flame, and so on.\n\nA fainted Mythling seals into an orb with 1 HP. Heal it at a Heal Center or with a Revive Feather.",
        "4. TOWNS\n\nHidden villages of Mythling-lovers tell lore, give quests and heal your party. Talk to everyone: the old ones know where the legends sleep.",
        "5. LEGENDS\n\nLegendaries sleep at shrines and wake for a ritual. Mythics are higher still: find their relics and shrines.\n\nAlso, rumour of a very small, very divine cat.",
        "RECIPES: START\n\nMythlite: mine Mythlite ore, smelt the Raw Mythlite (furnace or blast furnace). 9 ingots = block.\n\nHealing Berry: sweet berries + glow berries.",
        "ORBS\n\nBasic: iron nuggets in a plus, redstone in the middle.\nImproved: Basic + gold ingot.\nAdvanced: Improved + diamond.\nRare: Advanced + 2 amethyst shards + ender pearl.\nLegendary: Rare + Cosmic Core + Legendary Essence.",
        "TOOLS\n\nJournal: book + Mythlite + ink sac.\nQuest Log: book + feather + gold nugget.\nScanner: spyglass + Mythlite + redstone.\nTracker: compass + Mythlite + amethyst.\nWhistle: iron + Mythlite + string.",
        "TREATS\n\nBond Treat: wheat + sugar + berry.\nGourmet: 2 Bond + golden carrot + honey bottle.\nFeast: 2 Gourmet + golden apple + honey block.\nBreeding: Bond + golden carrot + honey bottle + egg.",
        "DEN & EXP\n\nMythling Den: planks in a ring around a hay block.\n\nExperience Crystal: 2 amethyst shards + emerald + lapis.\n\nRevive Feather: feather + berry + glowstone + Mythlite.",
        "HEAL CENTER\n\nCraft it: red dye in a plus, Mythlite ingot in the middle, 3 quartz blocks below. Right-click it to heal your party and every Sealed Orb you carry.\n\nTowns have free ones with a nurse.",
        "HEALING\n\nMinor: bottle + 2 berries + redstone.\nGreater: 2 Minor + gold + glowstone.\nSupreme: 2 Greater + diamond + Mythlite.\nRecovery Kit: Greater + leather + paper + berry.",
        "CURES (bottle + berry +)\n\nBurn: snowball.\nFreeze: blaze powder.\nPoison: honey bottle.\nParalysis: amethyst shard.\nConfusion: sugar.\nFull Remedy: all five cures + Mythlite.",
        "BOOSTS (bottle + berry +)\n\nAttack: blaze powder + gunpowder.\nDefense: iron + leather.\nSpeed: sugar + feather.\nEnergy: 2 lapis + redstone.",
        "EVOLUTION STONES\n\nEach is 1 Mythlite + 2 of:\nFlame: blaze powder\nTide: prismarine shard\nGrove: moss block\nSpark: copper ingot\nFrost: packed ice\nGale: feather\nStone: deepslate\nVenom: fermented spider eye\nShade: echo shard\nRadiant: glowstone dust\nGear: iron ingot\nNormal: amethyst shard",
        "MEGA & MAX\n\nMega Core: nether star centre, 4 Mythlite, 4 echo shards.\n\nMax Crystal: heavy core centre, 2 Mythlite block, 4 Mythlite ingot, 4 breeze rods.",
        "MYTHIC RELICS\n\nMythlite, Legendary Essence and a rare item, in a ring:\nDrakon: dragon head\nNerox: conduit\nVorthrax: nether star\nAmaterasu: totem\nCheroxa: spider eye\nEclydrax: end crystal",
        "ANOTHER RUMOUR\n\nA big golden dog is said to bound in for anyone who offers a bone to an ordinary Mythling. He is not a god. He is a very good boy.",
        "A RUMOUR\n\nThe small cat is said to love one offering above all others.\n\nHold a fish. Try to feed it to an ordinary Mythling.\n\nThen mind your manners.\n\nGood luck, Listener."
    };

    public static ItemStack create() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        List<Filterable<Component>> pages = new ArrayList<>();
        for (String p : PAGES) pages.add(Filterable.passThrough(Component.literal(p)));
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Field Guide to Mythlings"), "The Listeners", 0, pages, true));
        return book;
    }
}
