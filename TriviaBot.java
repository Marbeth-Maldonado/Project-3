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

    // Searches the Life Series Wiki and returns the result titles
    public static String[] searchLifeSeries(String searchTerm)
            throws IOException, InterruptedException {

        HttpClient client = HttpClient.newHttpClient();

        String encodedSearch = searchTerm.replace(" ", "%20");

        String url = "https://the-life-series.fandom.com/api.php?action=query&list=search&srsearch="
                + encodedSearch + "&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {

            JSONObject json = new JSONObject(response.body());

            JSONArray results = json.getJSONObject("query")
                    .getJSONArray("search");

            int resultCount = results.length();

            if (resultCount > 3) {
                resultCount = 3;
            }

            String[] titles = new String[resultCount];

            for (int i = 0; i < resultCount; i++) {
                JSONObject result = results.getJSONObject(i);
                titles[i] = result.getString("title");
            }

            return titles;

        } else {
            System.out.println("Could not connect to the Life Series Wiki.");
            return new String[0];
        }
    }

    // Prints the Wiki search results
    public static void printSearchResults(String[] titles) {

        System.out.println("\nWiki Search Results:");

        if (titles.length == 0) {
            System.out.println("No results found.");
        } else {
            for (int i = 0; i < titles.length; i++) {
                System.out.println((i + 1) + ". " + titles[i]);
            }
        }
    }

    // Chooses a question based on the current difficulty
    public static int chooseQuestion(boolean[] asked, int[] difficulties,
            int difficulty, Random random) {

        int[] possibleQuestions = new int[asked.length];
        int possibleCount = 0;

        for (int i = 0; i < asked.length; i++) {

            if (!asked[i] && difficulties[i] == difficulty) {
                possibleQuestions[possibleCount] = i;
                possibleCount++;
            }
        }

        if (possibleCount == 0) {

            for (int i = 0; i < asked.length; i++) {

                if (!asked[i]) {
                    possibleQuestions[possibleCount] = i;
                    possibleCount++;
                }
            }
        }

        int randomChoice = random.nextInt(possibleCount);

        return possibleQuestions[randomChoice];
    }

    // Checks whether the player's answer is correct
    public static boolean checkAnswer(int playerAnswer, int correctAnswer) {

        return playerAnswer == correctAnswer + 1;
    }

    // Prints a different message when the player gets an answer wrong
    public static void printWrongAnswer(int wrongCount, String correctAnswer) {

        System.out.println("\nWrong answer!");
        System.out.println("The correct answer was: " + correctAnswer);

        if (wrongCount == 1) {
            System.out.println("Come on, you can do better than that.");
        } else if (wrongCount == 2) {
            System.out.println("Are you even paying attention?");
        } else if (wrongCount == 3) {
            System.out.println("This is getting embarrassing.");
        } else {
            System.out.println("I'm starting to think you don't watch the Life Series.");
        }
    }

    // Asks a bonus question using information from the Wiki API
    public static int askWikiQuestion(Scanner in, String[] titles) {
    
    String[] choices = new String[4];

    choices[0] = titles[1];
    choices[1] = titles[0];

    if (titles.length >= 3) {
        choices[2] = titles[2];
    } else {
        choices[2] = "No third result was returned";
    }

    choices[3] = "None of these";

    System.out.println("\nBONUS QUESTION!");
    System.out.println("Which title was the first result from your Wiki search?");

    for (int i = 0; i < choices.length; i++) {
        System.out.println((i + 1) + ". " + choices[i]);
    }

    System.out.print("Your answer (1-4): ");
    int answer = Integer.parseInt(in.nextLine());

    if (answer == 2) {
        System.out.println("Correct! At least you remembered something.");
        return 1;
    } else {
        System.out.println("Wrong! The answer was " + choices[1] + ".");
        return 0;
    }
}

    // Displays the player's final score
    public static void printFinalScore(int score, int totalQuestions) {

        System.out.println("\n========== QUIZ FINISHED ==========");
        System.out.println("Your final score: " + score + "/" + totalQuestions);

        if (score >= 15) {
            System.out.println("Impressive! You actually know your Life Series lore.");
        } else if (score >= 10) {
            System.out.println("Not bad! You know a decent amount.");
        } else {
            System.out.println("Maybe you should rewatch the seasons.");
        }
    }

    // Runs the trivia game
    public static void playTrivia(Scanner in, String[] wikiTitles) {

        String[] questions = {
            "Who created the Life Series?",
            "Which season introduced the Boogeyman?",
            "Who was known as the Red King in 3rd Life?",
            "Who was the first player eliminated in 3rd Life?",
            "How many lives did players start with in 3rd Life?",
            "What color name did players receive when they reached their final life?",
            "Which season introduced the ability to trade lives?",
            "How many players were in each Double Life soulmate pair?",
            "What was the linked-player mechanic in Double Life called?",
            "Who was Jimmy's partner in the Flower Husbands duo?",
            "When did players need to complete their Secret Life tasks?",
            "Who won Last Life?",
            "What were the special challenges in Secret Life called?",
            "Who was one of the members of the Desert Duo?",
            "What were the changing game modifiers in Wild Life called?",
            "Who was Jimmy's partner in the Ranchers duo?",
            "Who won 3rd Life?",
            "What was the name of the mysterious group watching the players?",
            "How many hours did players start with in Limited Life?",
            "What was the mysterious afterlife area called?"
        };

        String[][] choices = {
            {"Mumbo", "Grian", "Scott", "Martyn"},
            {"Double Life", "3rd Life", "Last Life", "Limited Life"},
            {"Grian", "Scar", "Ren", "Martyn"},
            {"Grian", "Joel", "Scott", "Solidarity"},
            {"2", "4", "3", "6"},
            {"Yellow", "Green", "Red", "Blue"},
            {"3rd Life", "Double Life", "Last Life", "Secret Life"},
            {"3 to 5", "2", "1 to 5", "3 to 6"},
            {"Rivals", "Teams", "Soulmates", "Secret Keepers"},
            {"Pearl", "Martyn", "Scott", "Cleo"},
            {"At the end of the session", "After 24 hours", "At the start of the next season", "Whenever they wanted"},
            {"Martyn", "Scott", "Impulse", "Cleo"},
            {"Boogeyman tasks", "Wildcards", "Secret tasks", "Soulmate quests"},
            {"Grian", "Pearl", "Scar", "Martyn"},
            {"Boogeyman", "Soulmates", "Wildcards", "Secret tasks"},
            {"Joel", "Grian", "Tango", "Martyn"},
            {"Martyn", "Scott", "Pearl", "Grian"},
            {"Secret Society", "Soulmates", "Watchers", "Boogeyman"},
            {"6", "12", "24", "48"},
            {"Nether", "In-Between", "End", "The Watchers' Realm"}
        };

        // The number represents the correct answer's position in the choices array
        int[] correctAnswers = {
            1, 2, 2, 3, 2,
            2, 2, 1, 2, 2,
            0, 1, 2, 0, 2,
            2, 3, 2, 2, 1
        };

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

        System.out.println("\nWelcome to Life Series Trivia!");
        System.out.println("You will answer 20 questions.");
        System.out.println("Correct answers make the questions harder.");
        System.out.println("Wrong answers make the questions easier.");
        System.out.println("Good luck! You're probably going to need it.\n");

        for (int round = 0; round < questions.length; round++) {

            int questionNumber = chooseQuestion(asked, difficulties,
                    difficulty, random);

            asked[questionNumber] = true;

            System.out.println("\nQuestion " + (round + 1) + ":");
            System.out.println(questions[questionNumber]);

            for (int i = 0; i < choices[questionNumber].length; i++) {
                System.out.println((i + 1) + ". "
                        + choices[questionNumber][i]);
            }

            System.out.print("Your answer (1-4): ");
            int playerAnswer = Integer.parseInt(in.nextLine());

            if (checkAnswer(playerAnswer,
                    correctAnswers[questionNumber])) {

                System.out.println("Correct!");
                score++;

                if (difficulty < 3) {
                    difficulty++;
                }

            } else {

                wrongCount++;

                printWrongAnswer(wrongCount,
                        choices[questionNumber][correctAnswers[questionNumber]]);

                if (difficulty > 1) {
                    difficulty--;
                }
            }

            System.out.println("Current score: " + score);
        }

        int totalQuestions = questions.length;

        if (wikiTitles.length >= 2) {
            score += askWikiQuestion(in, wikiTitles);
            totalQuestions++;
        }

        printFinalScore(score, totalQuestions);
    }

    // Starts the program
    public static void main(String[] args)
            throws IOException, InterruptedException {

        Scanner in = new Scanner(System.in);

        System.out.println("=================================");
        System.out.println("       LIFE SERIES TRIVIA BOT");
        System.out.println("=================================");

        System.out.println("\nType 'Life Series' or 'Minecraft' to start:");

        String topic = in.nextLine();

        if (topic.equalsIgnoreCase("Life Series")
                || topic.equalsIgnoreCase("Minecraft")) {

            System.out.println("\nStarting your quiz...");

            String[] wikiTitles = searchLifeSeries("Life Series");

            playTrivia(in, wikiTitles);

            printSearchResults(wikiTitles);

        } else {

            System.out.println("\nI don't recognize that phrase.");
            System.out.println("Please restart and type 'Life Series' or 'Minecraft'.");
        }

        in.close();
    }
}