
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.util.Scanner;
import java.util.Random;
import org.json.JSONObject;
import org.json.JSONArray;

public class TriviaBot {

    // Searches the Life Series Wiki and returns the page titles
    public static String[] searchLifeSeries(String searchTerm)
            throws IOException, InterruptedException {

        HttpClient client = HttpClient.newHttpClient();

        String search = searchTerm.replace(" ", "%20");

        String url = "https://the-life-series.fandom.com/api.php?action=query&list=search&srsearch="
                + search + "&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {

            JSONObject data = new JSONObject(response.body());

            JSONObject query = data.getJSONObject("query");
            JSONArray results = query.getJSONArray("search");

            int resultCount = results.length();

            if (resultCount > 3) {
                resultCount = 3;
            }

            String[] titles = new String[resultCount];

            for (int i = 0; i < resultCount; i++) {
                JSONObject page = results.getJSONObject(i);
                titles[i] = page.getString("title");
            }

            return titles;

        } else {
            System.out.println("Could not connect to the Life Series Wiki.");
            return new String[0];
        }
    }

    // Prints the titles returned by the Wiki API
    public static void printSearchResults(String[] titles) {

        System.out.println();
        System.out.println("Wiki search results:");

        if (titles.length == 0) {
            System.out.println("No results found.");
        } else {
            for (int i = 0; i < titles.length; i++) {
                System.out.println(titles[i]);
            }
        }
    }

    // Chooses a random question that hasn't been asked yet
    public static int chooseQuestion(boolean[] asked,
            int[] difficulties, int difficulty, Random random) {

        int[] availableQuestions = new int[asked.length];
        int possibleCount = 0;

        // Finds questions that match the current difficulty
        for (int i = 0; i < asked.length; i++) {
            if (asked[i] == false && difficulties[i] == difficulty) {
                availableQuestions[possibleCount] = i;
                possibleCount++;
            }
        }

        // If there are no questions at this difficulty,
        // choose from any questions that haven't been asked
        if (possibleCount == 0) {
            for (int i = 0; i < asked.length; i++) {
                if (asked[i] == false) {
                    availableQuestions[possibleCount] = i;
                    possibleCount++;
                }
            }
        }

        int randomIndex = random.nextInt(possibleCount);

        return availableQuestions[randomIndex];
    }

    // Checks if the player's answer is correct
    public static boolean checkAnswer(int playerAnswer, int correctAnswer) {

        return playerAnswer == correctAnswer + 1;
    }

    // Prints the wrong answer message and the bot's sass
    public static void printWrongAnswer(int wrongCount, String correctAnswer) {

        System.out.println("Incorrect! The correct answer is: " + correctAnswer);

        if (wrongCount == 1) {
            System.out.println("Not quite. Maybe pay attention?");
        } else if (wrongCount == 2) {
            System.out.println("Again? This is becoming concerning.");
        } else if (wrongCount == 3) {
            System.out.println("Are you guessing at this point?");
        } else if (wrongCount == 4) {
            System.out.println("I think the wiki knows more than you.");
        } else {
            System.out.println("At this point, even Jimmy is judging you.");
        }
    }

    // Asks a multiple-choice question using the Wiki API results
    public static int askWikiQuestion(Scanner in, String[] titles) {

        System.out.println();
        System.out.println("BONUS WIKI QUESTION!");
        System.out.println("Which title was the first result from your Wiki search?");

        String[] choices = new String[4];

        choices[0] = titles[0];
        choices[1] = titles[1];

        if (titles.length >= 3) {
            choices[2] = titles[2];
        } else {
            choices[2] = "No third result was returned";
        }

        choices[3] = "None of these";

        for (int i = 0; i < choices.length; i++) {
            System.out.println((i + 1) + ". " + choices[i]);
        }

        System.out.print("Your answer (1-4): ");
        int answer = Integer.parseInt(in.nextLine());

        if (checkAnswer(answer, 0)) {
            System.out.println("Correct! At least you were paying attention.");
            return 1;
        } else {
            System.out.println("Incorrect! The first result was " + titles[0] + ".");
            return 0;
        }
    }

    // Displays the final score
    public static void printFinalScore(int score, int totalQuestions) {

        System.out.println();
        System.out.println("Trivia is over!");
        System.out.println("Your final score is " + score + "/"
                + totalQuestions + ".");

        if (score == totalQuestions) {
            System.out.println("Perfect score! You really know your Life Series!");
        } else if (score >= 15) {
            System.out.println("Not bad! You know your stuff.");
        } else if (score >= 10) {
            System.out.println("You have some studying to do.");
        } else {
            System.out.println("Maybe you should rewatch the Life Series.");
        }
    }

    // Runs the Trivia Bot
    public static void playTrivia(Scanner in, String[] wikiTitles) {

        String[] questions = {
            "Who created the Life Series?",
            "What is the name of the first season of the Life Series?",
            "Who won the first season of the Life Series?",
            "Which player is known for the Canary Curse?",
            "How many lives did players start with in 3rd Life?",
            "What color are players when they have only 1 life left?",
            "Which season introduced the Boogeyman?",
            "How many lives could players receive randomly in Last Life?",
            "What special connection did players have in Double Life?",
            "Who won Double Life?",
            "How much time did players start with in Limited Life?",
            "Who won Limited Life?",
            "What did players have to complete in Secret Life?",
            "Who won Secret Life?",
            "What special mechanic changed the gameplay in Wild Life?",
            "Who won Wild Life?",
            "Who won Past Life?",
            "What special mechanic was introduced in Past Life?",
            "How many lives did players start with in Final Life?",
            "What is the name of the place players visit after they die in Final Life?"
        };

        // Multiple-choice options for each question
        String[][] choices = {
            {"Grian", "Mumbo", "Scott", "Martyn"},
            {"3rd Life", "Last Life", "Double Life", "Limited Life"},
            {"Grian", "Scar", "Pearl", "Martyn"},
            {"Jimmy", "Grian", "Joel", "Scott"},
            {"3", "2", "4", "6"},
            {"Red", "Yellow", "Green", "Blue"},
            {"Last Life", "3rd Life", "Double Life", "Secret Life"},
            {"2 to 6", "3 to 5", "1 to 5", "3 to 6"},
            {"Soulmates", "Rivals", "Teams", "Secret Keepers"},
            {"Pearl", "Scott", "Martyn", "Cleo"},
            {"24 hours", "12 hours", "48 hours", "3 hours"},
            {"Martyn", "Scott", "Impulse", "Cleo"},
            {"Secret tasks", "Boogeyman tasks", "Wildcards", "Soulmate quests"},
            {"Scar", "Grian", "Pearl", "Martyn"},
            {"Wildcards", "Boogeyman", "Soulmates", "Secret tasks"},
            {"Joel", "Grian", "Scar", "Martyn"},
            {"Martyn", "Scott", "Pearl", "Cleo"},
            {"Secret Society", "Soulmates", "Wildcards", "Boogeyman"},
            {"6", "3", "4", "5"},
            {"In-Between", "Nether", "End", "The Watchers' Realm"}
        };

        // Stores the correct answer for each question
        // The first choice is 0, the second is 1, and so on
        int[] correctAnswers = {
            0, 0, 0, 0, 0,
            0, 0, 0, 0, 0,
            0, 0, 0, 0, 0,
            0, 0, 0, 0, 0
        };

        // 1 = easy, 2 = medium, 3 = hard
        int[] difficulties = {
            1, 1, 2, 1, 1,
            2, 1, 2, 2, 1,
            1, 2, 1, 2, 1,
            2, 2, 3, 2, 2
        };

        boolean[] asked = new boolean[questions.length];

        int score = 0;
        int difficulty = 1;
        int wrongCount = 0;

        Random random = new Random();

        System.out.println();
        System.out.println("Welcome to the Life Series Trivia Bot!");
        System.out.println("You will be asked 20 questions about the Life Series.");
        System.out.println("Let's see how much you actually know!");
        System.out.println();

        for (int round = 0; round < questions.length; round++) {

            int questionIndex = chooseQuestion(
                    asked, difficulties, difficulty, random);

            asked[questionIndex] = true;

            System.out.println("Question " + (round + 1) + ":");
            System.out.println(questions[questionIndex]);

            // Displays the four answer choices
            for (int i = 0; i < choices[questionIndex].length; i++) {
                System.out.println((i + 1) + ". " + choices[questionIndex][i]);
            }

            System.out.print("Your answer (1-4): ");
            int answer = Integer.parseInt(in.nextLine());

            // Checks if the answer is correct
            if (checkAnswer(answer, correctAnswers[questionIndex])) {

                System.out.println("Correct! Don't get too confident.");
                score++;

                // Makes the next question harder
                if (difficulty < 3) {
                    difficulty++;
                }

            } else {

                wrongCount++;

                printWrongAnswer(wrongCount,
                        choices[questionIndex][correctAnswers[questionIndex]]);

                // Makes the next question easier
                if (difficulty > 1) {
                    difficulty--;
                }
            }

            System.out.println("Score: " + score + "/" + (round + 1));
            System.out.println();
        }

        // Adds a bonus question if the Wiki returned enough results
        int totalQuestions = questions.length;

        if (wikiTitles.length >= 2) {
            score += askWikiQuestion(in, wikiTitles);
            totalQuestions++;
        }

        printFinalScore(score, totalQuestions);
    }

    // Main method to run the Trivia Bot
    public static void main(String[] args)
            throws IOException, InterruptedException {

        Scanner in = new Scanner(System.in);

        System.out.println("What Life Series topic would you like to search for?");
        String topic = in.nextLine();

        String[] wikiTitles = searchLifeSeries(topic);

        playTrivia(in, wikiTitles);

        printSearchResults(wikiTitles);

        in.close();
    }
}
