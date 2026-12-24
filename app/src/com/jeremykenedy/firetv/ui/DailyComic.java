package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;

final class DailyComic {
    static final String NAME = "Sprout & Socket";
    private static final String[][] STRIPS = {
        {"Did you water me?", "Yes. Why?", "I just wanted to know if I could blame you for the puddle."},
        {"I dreamed I could walk.", "Where did you go?", "Three inches to the left. Much better sun."},
        {"What’s in the box?", "A spare part for me.", "You ordered a whole second robot just for the hat?"},
        {"Is it spring yet?", "The calendar says no.", "Quick, hide it. I already started."},
        {"Tell me a bedtime story.", "Once there was a seed.", "Grandma!"},
        {"I made a new friend.", "The bee?", "We’re pollen pals."},
        {"I’m thinking of moving.", "To a bigger pot?", "To the other side of this conversation."},
        {"You look tired.", "I spent all night counting sheep.", "You were supposed to stop when you fell asleep."},
        {"Is that my shadow?", "It’s grown six inches.", "Finally. Something around here is growing."},
        {"You named every leaf?", "You name all your roots.", "Yes, but I don’t make you sing to them."},
        {"What’s your favorite book?", "My instruction manual.", "No spoilers. I’m still on the part where we meet."},
        {"Did the mail come?", "You got a letter from the garden.", "Let me guess. They need someone to cover a patch."},
        {"Can you keep a secret?", "I have private storage.", "Good. I’m a plastic plant."},
        {"I wish I had wheels.", "I could put some on your pot.", "Then what would I wish for all afternoon?"},
        {"Any plans for the weekend?", "I’m going to unplug.", "Good. That outlet has the best view."},
        {"The window is open!", "That’s a nice breeze.", "That’s a standing ovation from the trees."},
        {"I have a new leaf.", "What happened to the old one?", "We’re keeping both. It’s a collection."},
        {"Can you take a picture?", "Say cheese.", "Wait. Let me get my good side into the light."},
        {"Did you finish the puzzle?", "One piece is missing.", "Try lifting my pot. I was wobbling."},
        {"Would you like some shade?", "I’m solar powered.", "Then stop standing in my lunch."},
        {"What time is it?", "A quarter past three.", "I asked the sundial. You two should talk."},
        {"I’m learning to whistle.", "How’s it going?", "So far I’ve attracted two kettles."},
        {"What’s that blinking light?", "A reminder to take a break.", "It’s been blinking since Tuesday."},
        {"Can I borrow your charger?", "You don’t have a plug.", "I’m training a vine to climb it."},
        {"How was your trip?", "I went all the way around the pot.", "Did you see the sticker? How much was I?"},
        {"I’ve been working on a joke.", "Let’s hear it.", "Give it another week. It’s still a seed."},
        {"Why did you turn me around?", "So you’d grow straight.", "I was trying to see the television."},
        {"What do you do when it rains?", "I stay inside.", "Could you stay inside a little farther from the window?"},
        {"Something tickles.", "There’s a ladybug on your head.", "Tell her the upstairs apartment is taken."},
        {"I won the staring contest.", "Who were you up against?", "The moon. It blinked for a whole night."},
        {"Have we met before?", "We’ve shared a shelf for years.", "Sorry. I just woke up from a very convincing nap."}
    };

    static int count() { return STRIPS.length; }

    static int index(LocalDate day) {
        return (int) Math.floorMod(day.toEpochDay(), (long) count());
    }

    static String line(LocalDate day, int panel) {
        return STRIPS[index(day)][panel];
    }
}
