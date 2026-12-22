package com.jeremykenedy.firetv.ui;

import java.time.LocalDate;

final class Trivia {
    static final int LENGTH = 5;
    private static final Trivia[] QUESTIONS = {
        new Trivia("Space", "Which planet comes just after Earth as you travel away from the Sun?",
                "Venus", "Mars", "Jupiter", 1, "Earth is third from the Sun and Mars is fourth."),
        new Trivia("Words", "Which word reads the same from either end?",
                "Level", "Lever", "Lemon", 0, "Reverse the letters in LEVEL and you get LEVEL."),
        new Trivia("Elements", "Which metal has the chemical symbol Ag?",
                "Gold", "Copper", "Silver", 2, "Silver is Ag. Gold is Au and copper is Cu."),
        new Trivia("Time", "A movie starts at 7:45 PM and runs for 105 minutes. When does it end?",
                "9:15 PM", "9:30 PM", "9:45 PM", 1, "Add one hour and 45 minutes to 7:45 PM."),
        new Trivia("Numbers", "How many edges does a solid cube have?",
                "12", "8", "6", 0, "Four edges on top and four below are joined by four more."),

        new Trivia("Time", "Which of these years had a February 29 in the Gregorian calendar?",
                "1900", "2000", "2100", 1, "A century year must be divisible by 400 to be a leap year."),
        new Trivia("Elements", "Which of these elements has atomic number 1?",
                "Helium", "Oxygen", "Hydrogen", 2, "Hydrogen is number 1. Helium is number 2."),
        new Trivia("Space", "Which planet is the largest in our solar system?",
                "Jupiter", "Saturn", "Neptune", 0, "Jupiter is largest and Saturn comes second."),
        new Trivia("Numbers", "How many dots are there on all six faces of a standard die?",
                "18", "21", "24", 1, "The numbers 1 through 6 add up to 21."),
        new Trivia("Words", "Which word uses every letter in LISTEN exactly once?",
                "Tinsel", "Titles", "Lenses", 0, "LISTEN and TINSEL both sort to EILNST."),

        new Trivia("Words", "Which word has its letters in alphabetical order?",
                "Globe", "Frost", "Almost", 2, "A, L, M, O, S and T go from left to right in the alphabet."),
        new Trivia("Numbers", "How many squares of all sizes are in a two-by-two square grid?",
                "5", "4", "6", 0, "There are four small squares and one large square."),
        new Trivia("Time", "If today is Tuesday, what day will it be in 100 days?",
                "Wednesday", "Thursday", "Friday", 1, "One hundred days is 14 weeks plus two days."),
        new Trivia("Space", "Which dwarf planet orbits in the asteroid belt between Mars and Jupiter?",
                "Eris", "Pluto", "Ceres", 2, "Ceres is the largest object in that belt."),
        new Trivia("Elements", "What is the chemical symbol for iron?",
                "Ir", "Fe", "In", 1, "Iron is element 26 and its symbol is Fe."),

        new Trivia("Numbers", "Which number is both a perfect square and a perfect cube?",
                "64", "36", "27", 0, "Eight squared and four cubed both equal 64."),
        new Trivia("Space", "Which planet orbits farthest from the Sun?",
                "Uranus", "Neptune", "Saturn", 1, "Neptune is the eighth planet. Pluto is a dwarf planet."),
        new Trivia("Words", "Which word becomes a different English word when reversed?",
                "Paper", "Pencil", "Drawer", 2, "DRAWER backwards is REWARD."),
        new Trivia("Elements", "Which element uses the single letter K as its symbol?",
                "Potassium", "Copper", "Sodium", 0, "Potassium is K. Sodium is Na and copper is Cu."),
        new Trivia("Time", "How many minutes are in a week of seven 24-hour days?",
                "1,440", "10,080", "12,000", 1, "Seven times 24 times 60 gives 10,080 minutes."),

        new Trivia("Elements", "Which chemical symbol belongs to gold?",
                "Ag", "Cu", "Au", 2, "Gold is element 79. Its symbol is Au."),
        new Trivia("Time", "How many months have exactly 30 days in a Gregorian year?",
                "Four", "Five", "Six", 0, "April, June, September and November each have 30 days."),
        new Trivia("Numbers", "How many pieces are in a dozen and a half?",
                "16", "18", "24", 1, "A dozen is 12 and half a dozen is six."),
        new Trivia("Space", "Which planet is second from the Sun?",
                "Venus", "Mars", "Earth", 0, "Venus orbits between Mercury and Earth."),
        new Trivia("Words", "Which word has three consecutive pairs of identical letters?",
                "Balloon", "Address", "Bookkeeper", 2, "BOOKKEEPER has OO, KK and EE in a row."),

        new Trivia("Space", "In which year did Pluto become classified as a dwarf planet?",
                "1999", "2006", "2012", 1, "The International Astronomical Union changed its classification in 2006."),
        new Trivia("Time", "A countdown starts at 12:03 AM. What time was it five minutes earlier?",
                "11:58 AM", "12:58 AM", "11:58 PM", 2, "Go back three minutes to midnight, then two more into the previous day."),
        new Trivia("Elements", "Which element has atomic number 8?",
                "Oxygen", "Neon", "Sodium", 0, "Oxygen is number 8. Neon is 10 and sodium is 11."),
        new Trivia("Words", "Which word contains each of the letters A, E, I, O and U once?",
                "Orange", "Education", "Universe", 1, "The vowels in EDUCATION are E, U, A, I and O."),
        new Trivia("Numbers", "How many different two-letter arrangements can you make from A, B and C without repeats?",
                "Three", "Nine", "Six", 2, "They are AB, AC, BA, BC, CA and CB.")
    };

    final String topic, prompt, explanation;
    final String[] options;
    final int answer;

    private Trivia(String topic, String prompt, String a, String b, String c, int answer, String explanation) {
        this.topic = topic;
        this.prompt = prompt;
        options = new String[]{a, b, c};
        this.answer = answer;
        this.explanation = explanation;
    }

    static int start(LocalDate date) {
        return (int) Math.floorMod(date.toEpochDay(), (long) (QUESTIONS.length / LENGTH)) * LENGTH;
    }

    static Trivia at(int index) {
        return QUESTIONS[index % QUESTIONS.length];
    }
}
