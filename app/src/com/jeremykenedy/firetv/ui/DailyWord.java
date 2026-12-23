package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;

final class DailyWord {
    private static final DailyWord[] WORDS = {
        new DailyWord("Glimpse", "noun", "A brief look at something.", "We caught a glimpse of the moon between the clouds."),
        new DailyWord("Mend", "verb", "To repair something broken or torn.", "I used bright yellow thread to mend the pocket."),
        new DailyWord("Brisk", "adjective", "Quick and full of energy.", "A brisk walk warmed us up before the game."),
        new DailyWord("Detour", "noun", "A different route around an obstacle.", "The detour took us past a field of sunflowers."),
        new DailyWord("Linger", "verb", "To stay longer than expected.", "We decided to linger at the table after dinner."),
        new DailyWord("Fragile", "adjective", "Easy to break or damage.", "He wrapped the fragile bowl in a towel."),
        new DailyWord("Echo", "noun", "A sound you hear again after it bounces off a surface.", "My shout came back as an echo from the cliff."),
        new DailyWord("Drift", "verb", "To move slowly with air or water.", "We watched leaves drift down the creek."),
        new DailyWord("Vivid", "adjective", "Bright and strong in color.", "She painted a vivid red door on the tiny house."),
        new DailyWord("Clutter", "noun", "A jumble of things that take up space.", "Under the clutter on my desk, I found the concert tickets."),
        new DailyWord("Gather", "verb", "To bring things together in one place.", "We went outside to gather sticks for the fire."),
        new DailyWord("Sturdy", "adjective", "Strong enough to stand up to heavy use.", "A sturdy shelf held all six boxes of books."),
        new DailyWord("Horizon", "noun", "The line where the land or sea seems to meet the sky.", "A white sail appeared on the horizon."),
        new DailyWord("Glide", "verb", "To move smoothly with little effort.", "The skaters made it look easy to glide across the ice."),
        new DailyWord("Faint", "adjective", "Hard to see, hear or smell.", "A faint smell of cinnamon came from the kitchen."),
        new DailyWord("Shelter", "noun", "A place that protects you from danger or bad weather.", "The porch gave us shelter from the rain."),
        new DailyWord("Notice", "verb", "To become aware of something.", "Did you notice the bird sitting on the sign?"),
        new DailyWord("Scarce", "adjective", "Available in very small amounts.", "Empty seats were scarce on the last train."),
        new DailyWord("Ripple", "noun", "A small wave on the surface of water.", "One ripple spread across the pond as the duck landed."),
        new DailyWord("Borrow", "verb", "To take something with permission and return it later.", "May I borrow your pencil until lunch?"),
        new DailyWord("Eager", "adjective", "Excited to do something soon.", "The dog was eager to try the new trail."),
        new DailyWord("Remedy", "noun", "A way to fix a problem.", "A second lamp was a simple remedy for the dark corner."),
        new DailyWord("Tangle", "verb", "To twist things together so they are hard to separate.", "These long cords tangle in my bag."),
        new DailyWord("Narrow", "adjective", "Small in width from side to side.", "A narrow path led to the beach."),
        new DailyWord("Trace", "noun", "A small sign that something was there.", "A trace of flour marked the spot where the cake had cooled."),
        new DailyWord("Wander", "verb", "To move around without a fixed route.", "We had an hour to wander through the market."),
        new DailyWord("Hollow", "adjective", "Empty inside.", "A squirrel hid acorns in a hollow log."),
        new DailyWord("Gesture", "noun", "A movement that communicates an idea or feeling.", "A small gesture of her hand invited us inside."),
        new DailyWord("Adjust", "verb", "To change something slightly so it works or fits better.", "I had to adjust the seat before I could reach the pedals."),
        new DailyWord("Distant", "adjective", "Far away in space or time.", "We could hear a distant train whistle."),
        new DailyWord("Summit", "noun", "The highest point of a hill or mountain.", "The trail reached the summit just above the trees."),
        new DailyWord("Unfold", "verb", "To open something that was folded.", "We needed the whole table to unfold the map."),
        new DailyWord("Steady", "adjective", "Regular and even over time.", "A steady beat helped the dancers stay together."),
        new DailyWord("Murmur", "noun", "A low, soft sound.", "The murmur of the crowd faded as the lights dimmed."),
        new DailyWord("Restore", "verb", "To bring something back to an earlier condition.", "It took a summer to restore the old canoe."),
        new DailyWord("Patient", "adjective", "Able to wait calmly.", "Our patient cat sat by the mouse hole for an hour."),
        new DailyWord("Outline", "noun", "The line around the outside of a shape.", "The outline of the island appeared through the fog."),
        new DailyWord("Scatter", "verb", "To spread things across an area.", "We used a spoon to scatter seeds over the soil."),
        new DailyWord("Swift", "adjective", "Moving or happening quickly.", "A swift current carried the raft around the bend."),
        new DailyWord("Breeze", "noun", "A light wind.", "A breeze lifted one corner of the picnic blanket."),
        new DailyWord("Measure", "verb", "To find the size or amount of something.", "We used a piece of string to measure the tree trunk."),
        new DailyWord("Silent", "adjective", "Making no sound.", "The room went silent when the music stopped."),
        new DailyWord("Pattern", "noun", "A design or sequence that repeats.", "The tiles formed a pattern of blue and white stars."),
        new DailyWord("Explore", "verb", "To look around a place to learn about it.", "We used a flashlight to explore the attic."),
        new DailyWord("Gentle", "adjective", "Using little force.", "A gentle push set the swing in motion."),
        new DailyWord("Huddle", "noun", "A group gathered close together.", "The team formed a huddle by the bench."),
        new DailyWord("Reveal", "verb", "To show something that was hidden.", "The curtains opened to reveal a painted forest."),
        new DailyWord("Curious", "adjective", "Wanting to know more.", "I was curious about the tiny tracks in the snow."),
        new DailyWord("Sliver", "noun", "A thin, narrow piece of something.", "A sliver of light slipped under the door."),
        new DailyWord("Balance", "verb", "To keep something steady so it does not fall.", "Can you balance a book on your head?"),
        new DailyWord("Crisp", "adjective", "Firm and easy to break with a crunch.", "The crisp apple snapped as I bit into it."),
        new DailyWord("Harvest", "noun", "The crops collected during a season.", "Our first harvest filled three baskets with tomatoes."),
        new DailyWord("Weave", "verb", "To pass threads or strips over and under each other.", "She taught me to weave a mat from strips of paper."),
        new DailyWord("Familiar", "adjective", "Easy to recognize from past experience.", "I heard a familiar voice on the radio."),
        new DailyWord("Pause", "noun", "A short break in an activity.", "During a pause in the song, we heard someone laugh."),
        new DailyWord("Polish", "verb", "To rub a surface until it shines.", "We used a soft cloth to polish the silver tray."),
        new DailyWord("Shallow", "adjective", "Only a short distance from the surface to the bottom.", "We could see every stone in the shallow pool."),
        new DailyWord("Spark", "noun", "A tiny glowing piece that flies from a fire.", "A single spark rose above the campfire."),
        new DailyWord("Wobble", "verb", "To rock from side to side without falling.", "A short leg made the kitchen table wobble."),
        new DailyWord("Cozy", "adjective", "Warm, comfortable and inviting.", "A blanket and a reading lamp made the little room cozy.")
    };

    final String word, part, meaning, example;

    private DailyWord(String word, String part, String meaning, String example) {
        this.word = word;
        this.part = part;
        this.meaning = meaning;
        this.example = example;
    }

    static DailyWord forDate(LocalDate day) {
        return WORDS[(int) Math.floorMod(day.toEpochDay(), (long) WORDS.length)];
    }
}
