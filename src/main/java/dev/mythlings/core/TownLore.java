package dev.mythlings.core;

import java.util.*;

/**
 * Lore told by the town NPCs. Lorekeepers tell a TALE (2 pages, each at most {@link #MAX_PAGE} characters, so it also fits a written book), and
 * townsfolk share a one-line RUMOUR. The next tale a player hears is picked from how many they have heard (a player tag counter), so a player
 * hears every tale once before any repeats. Written from LORE.md. Pure Java (TownLoreTest).
 */
public final class TownLore {
    private TownLore() {}
    public static final int MAX_PAGE = 250, MAX_RUMOUR = 170;
    public record Tale(String id, String topic, String title, List<String> pages) {}

    private static final List<Tale> TALES = new ArrayList<>();
    private static final List<String> RUMOURS = new ArrayList<>();
    private static void t(String topic, String id, String title, String... pages) { TALES.add(new Tale(id, topic, title, List.of(pages))); }
    private static void r(String s) { RUMOURS.add(s); }

    public static List<Tale> tales() { return Collections.unmodifiableList(TALES); }
    public static List<String> rumours() { return Collections.unmodifiableList(RUMOURS); }
    /** The tale a player hears after having heard {@code heard} of them. Cycles, so the whole book is told before anything repeats. */
    public static Tale next(int heard) { return TALES.get(Math.floorMod(heard, TALES.size())); }
    public static String rumour(int n) { return RUMOURS.get(Math.floorMod(n, RUMOURS.size())); }

    static {
        // ---- the Hum and the Song ----
        t("song", "hum_first", "Before the First Dream", "Before any Mythling there was the Hum, a low note under all stone and sea.", "Where it is loud, matter dreams. A Mythling is a dream that kept its shape, and you are standing in a world that dreams out loud.");
        t("song", "listener_oath", "What a Listener Is", "A Listener is not a collector. The orb is cupped hands, the scanner a tuning fork.", "A caught Mythling is a promise, not a possession. Keep it, or the song goes a little flat.");
        t("song", "mythlite", "Mythlite", "Mythlite is the Hum gone solid, the teal metal found where it sounded loudest.", "It rings when a bond is true. That is why every orb is made of it and why a smith can tell a lie by the sound.");
        t("song", "ten_notes", "The Ten Notes", "Ten Mythlings are not dreams but instruments, the first notes struck from the Hum.", "Each sleeps at its own altar, and each altar keeps the sigil of the next. The Choir cannot be woken out of order.");
        t("song", "bond_ladder", "The Five Rungs", "Wary, Familiar, Trusted, Devoted, Soulbound. A bond is climbed, never bought.", "Treats help. Time helps more. The top rung is a Mythling that would rather stand beside you than win.");
        t("song", "first_town", "Why We Built Here", "Our founders found the Hum was gentle in this spot, and the Mythlings came to the lamplight uninvited.", "So we kept the lamps lit. A town is only a very patient campfire.");
        // ---- the twelve types, two tales each ----
        t("flame", "flame_one", "The Cinder Kind", "Flame Mythlings are the Hum when it is angry or glad, which are the same sound for them.", "They hate being left in the rain. They love a hearth, and a hearth that loves them back.");
        t("flame", "flame_two", "Kilns and Cradles", "In the Emberlee Barrens the old kilns still hold their heat. Flame young are born in them.", "A Flame Mythling's first memory is warmth. Its second is someone letting it out.");
        t("tide", "tide_one", "The Patient Water", "Tide Mythlings follow rivers upward to see where they start. None has reported back.", "They are gentle, and they remember every pond they have ever been poured into.");
        t("tide", "tide_two", "Saltmurmur", "At the Saltmurmur Shoals the sea whispers. Sailors say it is the Hum learning to swim.", "Leave a shell at the shore and a Tide Mythling will, eventually, leave one for you.");
        t("grove", "grove_one", "Slow Green", "Grove Mythlings measure time in seasons and apologise for it. They are never late, only early for next year.", "Plant a seed near one and it will tell you, in its way, how the seed feels about it.");
        t("grove", "grove_two", "Mossbell", "In Mossbell Hollow the bellflowers ring when a Grove Mythling is born.", "If you hear them, walk softly. The newborn is shy and very green.");
        t("venom", "venom_one", "A Fair Warning", "Venom Mythlings wear their colours loudly. It is the only honest warning in nature.", "Treat them kindly and they are the gentlest of partners. Their poison is for those who did not read the colours.");
        t("venom", "venom_two", "Nettlewild", "The Nettlewild Basin is thick with stinging vines. Nothing there is cruel; everything there is cautious.", "Venom young learn restraint first. A sting is a sentence, and they dislike long ones.");
        t("shade", "shade_one", "Under the Lamp", "Shade Mythlings are afraid of nothing except being looked at too long.", "Light a lamp and they gather at its edge. Never reach into the dark. Let them come out on their own time.");
        t("shade", "shade_two", "Hushwood", "In Hushwood no bird sings. The Shade Mythlings there are listening for the rest between notes.", "If you stand still long enough you will hear it too. It sounds like being forgiven.");
        t("stone", "stone_one", "The Low Drone", "Stone Mythlings hold the world up in small ways. A cairn is a promise they keep.", "They are slow to anger and very slow to forget. Do not be rude to a rock until you know whose it is.");
        t("stone", "stone_two", "Cragwhistle", "On the Cragwhistle Peaks the wind makes a note through the rock, and Stone Mythlings hum along.", "Climbers who hear it say the mountain is humming back. They are right, and a little frightened.");
        t("frost", "frost_one", "The Held Breath", "Frost Mythlings are patient the way ice is patient. They wait for you to be ready.", "Their cold is a courtesy. It is how they keep from rushing anything, including you.");
        t("frost", "frost_two", "Rimeglass", "Rimeglass Reach glitters on windless days. The Frost young draw on the air with their breath.", "Pick a pattern and keep it. It will be the same pattern on the day you meet again.");
        t("spark", "spark_one", "Static", "Spark Mythlings carry thunder in small jars. It is only polite to ask before you hug one.", "They love storms. They love being told that storms are also afraid of them.");
        t("spark", "spark_two", "Stormcrown", "On the Stormcrown Plateau the lightning strikes the same stones nightly. Spark young learn to catch it.", "A caught bolt is a good omen. A dropped one is a very bad day, and everyone helps clean it up.");
        t("gear", "gear_one", "Tick and Tinker", "Gear Mythlings were not made, they were noticed. A cog turned once, and decided to keep going.", "They take apart what they love and put it back better. Expect your belongings to improve.");
        t("gear", "gear_two", "Tinkerwaste", "The Tinkerwaste is a graveyard of old machines. Nothing is dead there, only waiting for the right hands.", "Bring oil, and a kind word. They have been alone with their ticking a long time.");
        t("radiant", "radiant_one", "The Glow Kind", "Radiant Mythlings are bright because they are honest. They cannot hide what they feel.", "Praise one and it brightens. Shout at one and the whole village will see you do it.");
        t("radiant", "radiant_two", "Dawnspire", "At the Dawnspire Isles the first light lands on a gold altar. Radiant young are born in that minute.", "It is said that no Radiant Mythling has ever been born at dusk. Nobody has found a reason.");
        t("gale", "gale_one", "Wind with Manners", "Gale Mythlings are the breeze that knows your name. They carry seeds, gossip and the smell of rain.", "They dislike closed windows and love open ones. A Gale partner makes a house less stuffy and a person less lonely.");
        t("gale", "gale_two", "The Updraft Rule", "A Gale Mythling will not ask for a ride. It will drift under you at the cliff's edge and look innocent.", "Accept. They only ever carry people they trust, and they will tell the others about it, at length.");
        t("normal", "normal_one", "Plain Wonders", "Some Mythlings are no particular type at all. We call them Plain. They would say they are everything else's friend.", "Plain Mythlings learn from any partner. In the right hands, they are whatever you need.");
        t("normal", "normal_two", "The Comfort Kind", "Plain Mythlings are the ones that wander into the kitchen at night. They are never the strongest, and rarely alone.", "If a town has too many of them, the town is happy. We have quite a lot.");
        // ---- the Choir ----
        t("choir", "auralith_t", "Auralith, the Dawn-Note", "Auralith was the first note struck, and it has not stopped ringing.", "Its halo turns because the sound has not finished leaving it. It wakes at the Dawnspire, and so, they say, does the sun.");
        t("choir", "hush_t", "Hush, the Rest", "Hush is not silence. Silence is what the Titans keep. Hush is the pause a musician takes so the next note matters.", "It sleeps where the moon does not rise, and it is kinder than its shrine suggests.");
        t("choir", "tumble_t", "Tumbledown", "Under every mountain a single note holds up the rest. Tumbledown is that note.", "When it shifts, stones fall. The old cairns were built to say sorry.");
        t("choir", "ostinato_t", "Ostinato", "Ostinato repeats and never resolves. The makers built a hall so the phrase would have somewhere to echo.", "The hall is louder at night. Do not ask it to stop. It cannot.");
        t("choir", "oomphalo_t", "Oomphalo", "Oomphalo rises like a wave and falls like one. The Spiral was dug so that its swell could turn in a circle and never break.", "Divers say it is warmer inside than it should be.");
        t("choir", "nivalune_t", "Nivalune", "Before every chord, a breath. Nivalune is the breath.", "It is cold because the world is waiting. Do not rush it.");
        t("choir", "kilnagog_t", "Kilnagog", "The beat of Kilnagog lit the first forge, and the first smith learned to listen.", "The Forge still glows. The metal there is Mythlite, the Hum gone solid.");
        t("choir", "eldervine_t", "Eldervine", "Eldervine hums so slowly that seeds hear it as a season.", "Greenheart grows around it. Plant something nearby and see how it answers.");
        t("choir", "horologon_t", "Horologon", "Horologon counts how long the song has played. Nobody has found the number it started from.", "The Clockwork shrine keeps a place for the final tick. Please do not hurry it.");
        t("choir", "scorvane_t", "Scorvane, the Sour Note", "Every song needs one note that does not belong. Scorvane knows this and wears it proudly.", "It is not an enemy of the others. It is the reason they sound beautiful by comparison.");
        t("choir", "choir_order", "The Order of Waking", "The Choir wakes in a ring. Each sigil is held by the previous altar, so nobody can skip ahead.", "The makers said a song begun in the middle is only noise. We think they were right.");
        // ---- Auralith and its line ----
        t("line", "dawn_line", "The Three Lights", "Auralith, Solarith and Lunarith are one thought in three bodies: dawn, noon and moon.", "Where one stands, the others are near. Where they are near, the Hum is very, very loud.");
        t("line", "mega_t", "What a Mega Is", "Mega is what a bond looks like when it is loud enough to wear. It lasts a battle, and the partners are tired after.", "The Mega Core hums as if it knew your name. Do not use it casually.");
        t("line", "max_t", "What a MAX Is", "MAX is when the Hum answers with its whole weight. A MAX Mythling does not grow, it becomes a landscape.", "The MAX Crystal cracks along the bond, never across it. Heal your partner after.");
        t("line", "dawn_mega", "Auralith, Armoured", "A Mega Auralith wears wings of light and a sun at its back. The sky behind it holds its breath.", "Its halo turns faster, as if time were hurrying to be there.");
        t("line", "dawn_max", "Noon Made Flesh", "MAX Auralith carries three halos and a crown of spires. It does not walk across a field; the field arranges itself around it.", "The bravest Listeners look at their feet.");
        t("line", "sol_t", "Solarith, the Noon-Note", "Solarith is the note at the height of the day. Forges burn a little brighter when it is near.", "In its Mega form it wears plumes of living flame. In MAX, the ground glows where it has stood.");
        t("line", "lun_t", "Lunarith, the Night-Note", "Lunarith is the note after the light has gone. It is cold, kind and extremely patient.", "A Mega Lunarith wears a crescent of cold light. A MAX Lunarith is a full moon that has learned to walk.");
        // ---- Titans and dragons ----
        t("titan", "titan_one", "The Silence", "The Titans are not notes. They are the silence the song is written against.", "They sleep in the Wyrmspine on crowns of blackstone and magma, and they do not want anything from you.");
        t("titan", "titan_two", "Titan Scales", "A Titan sheds scales, and in each scale is a little of the silence.", "Carry a fragment carefully. It makes loud things quiet, and quiet things heavy.");
        t("titan", "titan_three", "How Many Titans", "There are three to five in any world, we are told, and the mountain grew around the nest. Nobody has counted twice and got the same number.", "Some say the number depends on how many Listeners the world has hopes for.");
        t("space", "cosmic_t", "The Star-Dragons", "When the Hum is struck hard enough, the sound escapes the sky. A Cosmic Dragon is what a star remembers about being a dragon.", "Each wears one star orbiting its body for every century it has lived. They are proud and calm, and they like to be asked first.");
        t("space", "alien_t", "The Alien Dragons", "The Alien Dragons answer the same sound from somewhere the Hum is a smell, not a note.", "They are hammer-headed and four-eyed and generally misunderstood. They will bond with anyone who does not flinch.");
        // ---- forms and rarities ----
        t("craft", "shiny_t", "On Shinies", "Sometimes the Hum sounds twice in one dream, and the Mythling comes out a different colour.", "A shiny is no stronger. It is simply rarer, and it knows. Be kind to it about that.");
        t("craft", "evo_t", "Evolution", "A Mythling does not change because it is stronger. It changes because it is ready, and a stone is only a permission slip.", "Some want to stay as they are. That is allowed, and the stone will keep.");
        t("craft", "orbs_t", "Orbs", "An orb is cupped hands made of Mythlite. The better the orb, the gentler the grip.", "A Mythling that breaks free was never really caught. It was only listening.");
        t("craft", "healing_t", "Berries and Potions", "A healing berry is food. A potion is a favour owed. An elixir is both and a little extra.", "The Heal Center is for when the favours run out.");
        t("craft", "scanner_t", "The Scanner", "The Scanner is a tuning fork shaped to read a Mythling's note. It is rude to scan an unfriendly one twice.", "The numbers it shows are true. They are not the whole truth.");
        t("craft", "boost_t", "Boosts and Brews", "A boost is borrowed courage, and lasts about as long as courage does: two minutes.", "Use it for the fight you cannot avoid. Walk away from the one you can.");
        // ---- places and the people in them ----
        t("place", "lullabloom", "Lullabloom Meadow", "In Lullabloom Meadow even the grass sleeps. Walk quietly. A lullaby is only music if nobody stomps.", "Sanctuaries dot the meadow. They are the safest places the world has.");
        t("place", "plushfold", "Plushfold Downs", "The Plushfold Downs roll like bedclothes. Plain Mythlings gather there in numbers that start rumours.", "You will not be hurt. You may be followed.");
        t("place", "glimmerfen", "Glimmerfen", "Glimmerfen glows after dark with froglight. The frogs are not a Mythling; they are neighbours.", "The marsh keeps its secrets by being very pretty about them.");
        t("place", "lanternroot", "Lanternroot Caverns", "Lanternroot hangs its lights from the roots overhead. The Mythlings down there collect them.", "Do not take the lanterns. Take only a friend.");
        t("place", "ribcage", "The Wyrm Ribcage", "A Wyrm's ribcage lies half-buried in the desert. It is the oldest building we know of.", "Nobody built it. It was left, which is not the same thing.");
        t("place", "monolith", "The Monoliths", "The Monoliths hum when the Hum is loud, and they all hum the same note. We have not yet worked out whose.", "Sit with one at midnight and listen. Do not talk.");
        t("place", "tinker_lab", "Tinker Labs", "The Tinker Labs were workshops of the old makers. They are tidy in a way that is almost eerie.", "Everything is where it was left. Everything still works. Nobody lives there.");
        t("place", "sanctuary", "The Sanctuaries", "Sanctuaries are the one kind of place that no Mythling will fight in. Even the angry ones sit and wait.", "Learn from them. Come in, rest, and leave a flower.");
        t("place", "trainer_camp", "Trainer Camps", "Camps are rest stops with an opinion. They remind you that being a Listener is mostly walking.", "The targets are for orbs. The campfire is for stories. Please do not mix them up.");
        t("place", "well", "The Wishing Well", "The Wishing Wells are older than the towns around them. A wish dropped in is a note added to the Hum.", "It is not a promise. It is a small, sincere request that the world be a little more like what you asked for.");
        t("place", "wyrmspine", "The Wyrmspine", "The Wyrmspine rises behind every other range, and its peaks are the colour of old iron.", "Climb it only if you are prepared to be small. Most of its residents have been there since before the Choir.");
        t("place", "sunken_choir", "The Sunken Choir", "Under the shoals lies a hall with no roof. Its walls sing when the tide changes.", "Divers have heard all ten notes in it, one after another, and surfaced very quiet.");
        // ---- town life ----
        t("town", "healers_t", "The Heal Center", "The Heal Center is the oldest custom in the Hum. If your partner is hurt, bring it in. It costs nothing.", "Nobody here keeps a record of who came, only that they did.");
        t("town", "questmaster_t", "Why Quests", "A quest is a favour that lets you meet the world. The Quest Master does not set tasks, only introductions.", "Complete them in any order. The rewards are real, and so is the gratitude.");
        t("town", "lorekeeper_t", "The Keepers", "A Lorekeeper is a person who has decided that stories are the most useful tool. We have a great many.", "Ask again and we will tell another. There is no end to them.");
        t("town", "market_t", "On Markets", "Our markets sell what the Mythlings leave us. Do not ask where the berries came from.", "A fair price is one both sides smile at.");
        t("town", "listeners_t", "The Long Road", "The long road is to hear all ten notes of the Choir. Most Listeners do not finish it. They do not regret it.", "Walk anyway. It is a good road, and your partner will remember every step.");
        t("town", "closing_t", "Sit Down", "The town is yours for the night. Sit, eat, tell us what you have seen. We would love to hear it.", "Come back when you have seen more.");

        // ---- the landmarks and their people (session 10) ----
        t("place", "archive_t", "The Hollow Archive", "Out in the old hills stands a library with no words left in it. The Shade Mythlings read every book until the ink gave up.", "The Archivist stays anyway. Ask her about the overdue book, and bring something to sit on.");
        t("place", "arena_t", "The Ashen Arena", "Trainers meet in the Ashen Arena to test their bond. The sand is soft, the rules are short, and the Champion bows first.", "Win or lose, shake hands afterwards. Nobody remembers the score, only whether you were kind.");
        t("place", "hermit_t", "Hermits of the Hum", "Some Listeners walk away from towns and live quietly under mossy roofs. The Mythlings gather at their windows anyway.", "If you find one, bring berries and say nothing. That is how you say everything.");
        t("place", "ranger_t", "The Rangers", "Rangers keep watch from tall wooden towers and know where every shrine lies. They are not guides, they say, only people who pay attention.", "They will point, if you ask. They will also tell you to pack a snack. Listen to the second part.");
        t("place", "fossil_t", "Digging Up Wyrms", "The dig sites are tents, brushes and one nervous scholar. Everything they uncover is a mountain that decided to lie down.", "They ask visitors not to sneeze. This is a serious rule. Please respect it.");
        t("place", "starwatch_t", "Starwatch", "Domes of glass stand on windy ridges so someone can look at the sky and take notes. The notes are mostly questions.", "The astronomer will tell you about the Blackhole, if you ask politely and do not wave at it.");
        t("place", "pier_t", "Saltmurmur Pier", "A long pier runs out over the shoals. The old fisher on it has never caught the one fish he wants, and he is quietly pleased about that.", "Sit a while. Hold the rod. The sea is counting something, and you are now part of the count.");
        t("place", "poacher_t", "The Poacher Years", "There was a time when some people kept Mythlings in cages. The camps are empty now, the bars bent, the doors open.", "One man stayed behind to tell the story. He does not ask for forgiveness. He asks you to do it better.");
        t("place", "nursery_t", "The Nursery", "In a walled garden, young Mythlings nap in nests of hay. A very patient keeper makes soup and enforces quiet.", "Visitors are welcome if they are gentle. Visitors who wake the nap are made to carry hay.");
        t("place", "grove_t", "Memorial Groves", "Small stones under dark trees remember Mythlings who went home to the Hum. Each stone has one line, written by a keeper who does not waste words.", "Light a candle. Read a line. Let the line be enough.");
        t("place", "caravan_t", "The Wayfarer Caravans", "Painted wagons travel the roads with news, trinkets and soup. A caravan arrives like weather and leaves like a good memory.", "They trade fairly and gossip freely. Both are worth your time, in that order.");
        t("place", "dig_t", "The Prospectors", "Mythlite is found where the Hum rings loudest, and a few stubborn folk dig for it with respect. The best ones hum while they dig.", "They will tell you the vein must be invited. They are not being poetic. They are being practical.");
        t("place", "inn_t", "The Wanderer's Inn", "A roadside inn with a fire, a nurse and a very strict innkeeper. Travellers swap rumours over soup that no one questions.", "If your partners are hurt, the inn nurse will heal them. If your boots are muddy, Pippa will have something to say.");

        // ---- rumours (one-liners from townsfolk) ----
        r("I heard a Gale Mythling carried a baker over the river and was paid in bread. A fair rate.");
        r("There is a Mythling in the lake that only ever shows its left eye. I do not trust the right.");
        r("Never give a Spark Mythling a metal spoon. I have the singe marks to prove it.");
        r("My cousin says Hushwood has no birds. My cousin has never been to Hushwood, so she may be right.");
        r("The wishing wells grant exactly what you wish, only slightly sideways.");
        r("Flame Mythlings and rain: do not. I have a table with a scorch mark to remind me.");
        r("A Radiant Mythling lit my whole kitchen once. We found the cat three days later, glowing.");
        r("If you hear bellflowers at night in Mossbell, something small has been born. Be quiet.");
        r("Stone Mythlings never lie. They just take their time telling the truth.");
        r("Someone found a gear in the Tinkerwaste that was still warm. It followed him home.");
        r("A Frost Mythling drew a window on my window. It is nicer than the original.");
        r("The Quest Master gave me a task and then thanked me twice. It was suspicious.");
        r("Venom Mythlings are the politest. They tell you first.");
        r("I swear the Lorekeeper has been telling the same story for years and it keeps changing.");
        r("My Bumbly ate the map. I am told that is a compliment to the map.");
        r("The Heal Center nurse has never been seen to sleep. I am not asking.");
        r("They say there is a Titan in the highest range. They also say that about every range.");
        r("If a shiny follows you home, you are probably fine. If three follow you, we should talk.");
        r("A Tide Mythling brought me a boot. I did not ask. I am wearing it.");
        r("The Choir is said to have ten notes. My aunt claims eleven and will not elaborate.");
        r("I stood on a Monolith once. It hummed back. I am no longer allowed on Monoliths.");
        r("A Shade Mythling sat on my bed for a week. It was the best week I have had in years.");
        r("The Clockwork shrine ticks. Everyone agrees on this. Nobody agrees on how fast.");
        r("Plain Mythlings are never actually plain. That is their joke.");
        r("A Grove Mythling grew a flower in my boot. I have kept the boot.");
        r("The old makers left lanterns in Lanternroot. They are still lit. Nobody has a good explanation.");
        r("If you ever see a Mega, do not clap. It has been through enough.");
        r("The MAX crystals are cold in the hand. I held one for two seconds and have not been the same.");
        r("Auralith's shrine is said to be warm even in snow. I would like to see that, once.");
        r("I heard Lunarith's footprints turn to frost and then to stars. That seems excessive.");
        r("A Gear Mythling fixed my clock. It is now five minutes fast on purpose.");
        r("The Wyrmspine at night looks like a sleeping animal. I think that is because it is.");
        r("There is a camp on the hill where the targets always need replacing. The orbs know why.");
        r("A girl in the next town has a Mythling that talks. It says one word. It is always 'bread'.");
        r("When a Sanctuary flower wilts, a Mythling somewhere is leaving home. I do not know why that is.");
        r("The wishing wells are older than the towns. We built near them to be polite.");
        r("Ask the Lorekeeper about the first town. Then ask again in a month. You will get a different story.");
        r("Bond is not a number. It is how a Mythling stands when you walk into a room.");
        r("There is a woman in the market who sells nothing but compliments. She has the best business here.");
        r("Do not try to name a Mythling after a person you owe money. They always know.");
        r("A Venom Mythling sneezed in the bakery. We have been eating very carefully ever since.");
        r("A Ranger told me the nearest shrine is always the one you were not looking for. She was smiling when she said it.");
        r("The Ashen Champion bows first at every match. I asked why. She said it is so nobody sees her knees shake.");
        r("I met a hermit who talks to a kettle. The kettle, I am told, has opinions.");
        r("There is a library in the hills with no words in it. The librarian still shushes people, out of habit.");
        r("The dig-site scholar says never to sneeze near a bone. I sneezed. We do not speak of it.");
        r("Someone at the Starwatch dome claims the sky is slowly turning around a single star. The rest of us are still arguing about it.");
        r("At the pier they say a fish named Bartholomew has outwitted the old Captain for forty years. The Captain refuses to retire.");
        r("The empty cages in the old camp are so tidy now. A man swept them, every one. Nobody asked him to.");
        r("If you are tired of fighting, visit the Nursery. Everybody there is asleep, and the hay is very forgiving.");
        r("They put one stone for every Mythling at the Memorial Grove. The stones have jokes on them. The jokes are the sad part.");
        r("Painted wagons passed through at dawn. By noon the whole town was humming a tune none of us could place.");
        r("A prospector told me Mythlite must be asked, not dug. I said I did not understand. She said that was the correct amount of understanding.");
        r("The innkeeper says never to ask about the stew. A boy asked. The stew now has his name on it.");
        r("Heal Centers are the safest place in the land. The Wanderer's Inn is the second, and has better soup.");
        r("Rangers drink tea made from fallen pine needles. It tastes like a forest that has been told a secret.");
        r("My uncle says the Arena trainers are strongest at dusk. My uncle has never won there, so he may be right.");
        r("A fossil in a cliff face started humming when I walked by. I hummed back. We are now friends.");
        r("The Archive's overdue book is eleven centuries late. The fine is an apology and a small thunderstorm.");
        r("I leave berries on my windowsill. In the morning there is a pebble. I think we are trading.");
        r("The Reformed Poacher gives away his gifts to anyone who listens to all four of his stories. He says it is the cheapest honest apology he knows.");
        r("They say every character in the hills has a gift if you hear them out. I do not know who 'they' are, but they have not lied yet.");
        r("A wanderer told me a goose once beat her in a staring contest. She now carries snacks for geese. The goose has not softened.");
        r("The Starwatch astronomer says there are dragons beyond the last star. I asked if they are friendly. She said, 'Define friendly.'");
        r("Hush has no footprints. Everyone agrees on that. No one agrees on what that means.");
        r("If you listen to enough stories, people start thanking you for it. That is how you know you are collecting something real.");
        r("The Nursery keeper says her first Mythling's first word was 'bwip'. She has never recovered from how proud she is.");
        r("Never try to out-bow the Ashen Champion. A girl tried last month. They are both still bowing.");
        r("There is a lamp in the Memorial Grove that never goes out. Nobody has seen it lit. Nobody has seen it dark.");
        r("A Gale Mythling dropped a letter on my doorstep. It was addressed to somebody else. I delivered it anyway, and we are now friends.");
        r("The caravan trader says the best deals are the ones you walk away from and come back to. I have been walking back and forth for an hour.");
        r("They found a Shade Mythling sleeping on the inn's roof. The innkeeper charged it rent. It paid, in silence.");
        r("Stories are a kind of currency up here. Collect enough and the right people start giving you things.");
        r("The prospector says a good ingot rings like a bell. Mine rings like a spoon. I have been politely informed that is a different thing.");
        r("I once saw three Mythlings share one berry. The fourth watched. I have never seen anything so well-behaved.");
    }
}
