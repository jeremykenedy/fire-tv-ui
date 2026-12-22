package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;

final class Inspiration {
    private static final Inspiration[] IDEAS = {
        new Inspiration("One good line", "Write down the funniest thing someone said today. Keep the exact words."),
        new Inspiration("Look closer", "Find three shades of the same color in the room. Which one would you paint a door?"),
        new Inspiration("Send a song", "Send a friend a song and tell them which part made you think of them."),
        new Inspiration("The first try", "Pick something you would happily be a beginner at. Give it ten minutes today."),
        new Inspiration("A little room", "Clear a space the size of a book for something you enjoy making."),
        new Inspiration("Ask for a story", "Ask someone what their kitchen smelled like when they were growing up."),
        new Inspiration("Quiet credits", "Think of someone whose work made today easier. Tell them what you noticed."),
        new Inspiration("A closer look", "Choose a family photo. What is happening in the background that you missed the first time?"),
        new Inspiration("Start a sketch", "Draw a familiar object from memory. Then look at it and add one missing detail."),
        new Inspiration("Small favor", "Pick a chore someone else usually does and take care of it before they ask."),
        new Inspiration("Hear it again", "Play a favorite song and follow just one instrument all the way through."),
        new Inspiration("Future you", "Leave a short note where you will find it on an ordinary morning next week."),
        new Inspiration("Pass it on", "Show a friend a trick you use so often that you forgot you had to learn it."),
        new Inspiration("Find the light", "Notice where the last patch of daylight lands in your home."),
        new Inspiration("Change seats", "Sit somewhere different for a few minutes. What can you see from there?"),
        new Inspiration("Local history", "Ask a longtime neighbor what used to be on a familiar corner."),
        new Inspiration("A small win", "Name one thing you can do easily now that once took all your concentration."),
        new Inspiration("Three sounds", "Listen for the nearest sound, the farthest sound and one somewhere in between."),
        new Inspiration("Remember why", "Find something you kept through a move. Tell someone why it came with you."),
        new Inspiration("Family recipe", "Ask who first made a favorite meal and what they changed along the way."),
        new Inspiration("A first page", "Open a book you have been saving. Read the first page out loud."),
        new Inspiration("A new ending", "Imagine a different last scene for a movie you know by heart."),
        new Inspiration("Name the day", "If today were a chapter in a book, what would you call it?"),
        new Inspiration("Trade places", "Let someone else choose the music for a task you usually do together."),
        new Inspiration("Be specific", "Tell a person you admire about one moment when you saw them at their best."),
        new Inspiration("Make a map", "Draw the route to a favorite place using only the landmarks you remember."),
        new Inspiration("A tiny museum", "Pick three objects that tell the story of your week. What would their labels say?"),
        new Inspiration("Come back", "Open an unfinished project. Leave one clear next step for the next time you sit down."),
        new Inspiration("Find a pattern", "Look for a shape that appears in both a plant and a building."),
        new Inspiration("An invitation", "Think of something you already plan to do this week. Who might like to come along?"),
        new Inspiration("One more detail", "When someone tells you about their day, ask about the part that made them smile.")
    };

    final String title, text;

    private Inspiration(String title, String text) {
        this.title = title;
        this.text = text;
    }

    static Inspiration forDate(LocalDate date) {
        return IDEAS[(int) Math.floorMod(date.toEpochDay(), (long) IDEAS.length)];
    }
}
