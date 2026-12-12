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
        "FIELD GUIDE TO MYTHLINGS\n\nWelcome, Listener.\n\nMythlings roam the world: on land, in the water, in caves and in the sky. This book tells you how to befriend them.\n\nTurn the page.",
        "1. CATCHING\n\nYou start with 10 Orbs. Throw one at a wild Mythling. Weaken it first: low health and a better orb mean a better chance. Rarer Mythlings are harder to catch.\n\nA caught Mythling rests in its orb. Right-click the orb to send it out.",
        "2. YOUR PARTY\n\nSneak + empty hand on your Mythling cycles its favourite move.\n\nStick + sneak on it makes it stay or follow.\n\nEmpty hand on a small one picks it up. Big ones can be ridden.",
        "3. BATTLES\n\nFight wild Mythlings with your own. Moves have types, and types beat each other: Flame melts Frost, Tide douses Flame, and so on.\n\nIf yours faints it seals itself into an orb with 1 HP. Heal it at a Heal Center or with a Revive Feather.",
        "4. TOOLS\n\nListener's Journal: your collection, habitats and silhouettes.\nQuest Log: what the townsfolk asked.\nScanner: reads a Mythling's stats.\nTracker: points to a species.\nWhistle: calls your party.\nBond and Breeding Treats: friendship and eggs.",
        "5. TOWNS\n\nVillages of Mythling-lovers hide in the world. Their people tell lore and give quests, and they heal your party. Talk to everyone: the old ones know where the legends sleep.",
        "6. LEGENDS\n\nLegendary Mythlings sleep at shrines and wake only for a ritual. Mythics are higher still: find their relics and their shrines, and bring friends.\n\nThere are also rumours of a very small, very divine cat.",
        "7. A RUMOUR\n\nThe cat is said to love one offering above all others.\n\nHold a fish. Try to feed it to an ordinary Mythling.\n\nThen mind your manners.\n\nGood luck, Listener."
    };

    public static ItemStack create() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        List<Filterable<Component>> pages = new ArrayList<>();
        for (String p : PAGES) pages.add(Filterable.passThrough(Component.literal(p)));
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Field Guide to Mythlings"), "The Listeners", 0, pages, true));
        return book;
    }
}
