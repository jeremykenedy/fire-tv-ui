package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;

final class Horoscope {
    static final String[] SIGNS = {"Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
            "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"};

    private static final String[][] READINGS = {
        {"First move", "An invitation you have been waiting for might be yours to send. Try a time and a place."},
        {"An encore", "A song you used to know by heart has a second act in it. Play it for someone new."},
        {"Good company", "Two people from different corners of your life might share a favorite obscure movie."},
        {"A small detour", "The familiar route has a side street worth a second look. Leave a few minutes for curiosity."},
        {"Slow morning", "A quiet start could make an ordinary day feel like a holiday. Give breakfast a soundtrack."},
        {"Old friends", "A detail from an old story might make a friend laugh all over again. Send the short version."},
        {"Bright idea", "The oddest suggestion in the room could be the start of a good plan. Give it a turn."},
        {"Open seat", "A spare place at the table could turn a simple meal into the best part of the day."},
        {"Hidden talent", "Someone close to you knows a trick you would love to learn. Ask for a demonstration."},
        {"A fresh look", "The view from a different chair might change your mind about where the lamp belongs."},
        {"Play time", "A little friendly competition suits you today. Give the youngest player the first pick."},
        {"New chapter", "An unfinished book has been waiting for a second chance. Start one page before the bookmark."},
        {"Right words", "A specific compliment will travel farther than you think. Name the little thing you noticed."},
        {"A surprise", "The back of a drawer holds a small piece of your history. See what still makes you smile."},
        {"Double feature", "Your favorite film and a friend's favorite could make an unlikely pair. Let them pick the order."},
        {"Room to roam", "An empty hour is a rare guest. Let one plan stay undecided until the last moment."},
        {"Quiet magic", "A familiar room looks different at dusk. Catch the last few minutes of daylight from the window."},
        {"Second draft", "The first idea got you moving. Let the second one be a little stranger."},
        {"Sweet timing", "A tiny celebration is overdue. Find a reason to bring out the good plates."},
        {"Lost and found", "A forgotten photo might tell a different story now. Look at what was happening in the background."},
        {"The long way", "A conversation could wander somewhere delightful. Leave the next question open."},
        {"Local color", "A place you usually pass by has a story. Look for a name, a date or a hand-painted sign."},
        {"New rhythm", "Someone else's playlist could introduce you to the song you will hum all week."},
        {"A shared secret", "An old family recipe may have an unwritten step. Ask who remembers it."},
        {"Good questions", "The best part of a familiar story may be the bit nobody ever asks about."},
        {"A tiny debut", "Something you made for fun deserves an audience of one. Choose your kindest critic."},
        {"Lucky find", "A recommendation from a surprising source might be just your speed. Give the first episode a try."},
        {"A little space", "Clearing one shelf could make room for a favorite object to come out of hiding."},
        {"Change of pace", "An everyday task might go better as a duet. Hand someone the other end of the project."},
        {"An inside joke", "A phrase from years ago is ready for a comeback. Someone will know exactly what you mean."},
        {"After credits", "Stay for the names at the end of the movie. A familiar one could point you to your next watch."}
    };

    private static final String[] COLORS = {"Copper", "Teal", "Marigold", "Silver", "Indigo", "Coral", "Mint",
            "Cobalt", "Amber", "Plum", "Jade", "Sky blue", "Rose", "Ochre", "Lilac", "Crimson", "Sage"};

    final String sign, heading, reading, color;

    Horoscope(int index, LocalDate day) {
        sign = SIGNS[index];
        long date = day.toEpochDay();
        String[] entry = READINGS[(int) Math.floorMod(date + index * 7L, (long) READINGS.length)];
        heading = entry[0];
        reading = entry[1];
        color = COLORS[(int) Math.floorMod(date * 5 + index, (long) COLORS.length)];
    }

    static boolean valid(int index) {
        return index >= 0 && index < SIGNS.length;
    }
}
