import java.util.Random;
import java.util.Scanner;

public class WheelOfFortune {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        String[] words = {
                "CALCULUS", "PROGRAMMING", "PYTHON", "COMPUTER", "PROCESSOR",
                "DISPLAY", "ALGORITHM", "DATABASE", "NETWORK", "SOFTWARE",
                "HARDWARE", "KEYBOARD", "COMPILER", "VARIABLE", "FUNCTION",
                "TERMINAL", "INTERNET", "SECURITY", "MATRICES", "LECTURE"
        };
        String secretWord = words[random.nextInt(words.length)];
        boolean[] revealed = new boolean[secretWord.length()];
        boolean[] guessedLetters = new boolean[26];

        int score = 0;
        int attemptsLeft = 6;

        System.out.println("=== WHEEL OF FORTUNE ===");

        while (attemptsLeft > 0 && !isWordRevealed(revealed)) {
            System.out.print("\nWord: ");
            printWord(secretWord, revealed);
            System.out.println("Score: " + score + " | Attempts left: " + attemptsLeft);
            System.out.print("Guess a letter (A-Z) or the full word: ");

            String input = scanner.nextLine().trim();

            if (!isValidUppercase(input)) {
                System.out.println("Invalid input. Enter uppercase letters (A-Z) only.");
                continue;
            }

            if (input.length() > 1) {
                if (input.equals(secretWord)) {
                    int unrevealedCount = 0;
                    for (int i = 0; i < revealed.length; i++) {
                        if (!revealed[i]) {
                            revealed[i] = true;
                            unrevealedCount++;
                        }
                    }
                    int earned = unrevealedCount * 10;
                    score += earned;
                    System.out.println("Correct word! Earned " + earned + " points.");
                } else {
                    attemptsLeft--;
                    System.out.println("Wrong word.");
                }
                continue;
            }

            char guess = input.charAt(0);
            int letterIndex = guess - 'A';

            if (guessedLetters[letterIndex]) {
                System.out.println("Letter '" + guess + "' was already guessed. Try another.");
                continue;
            }

            guessedLetters[letterIndex] = true;
            int matches = 0;

            for (int i = 0; i < secretWord.length(); i++) {
                if (secretWord.charAt(i) == guess && !revealed[i]) {
                    revealed[i] = true;
                    matches++;
                }
            }

            if (matches > 0) {
                int earned = matches * 10;
                score += earned;
                System.out.println("Correct! Earned " + earned + " points.");
            } else {
                attemptsLeft--;
                System.out.println("Wrong letter.");
            }
        }

        System.out.println("\n=== GAME OVER ===");
        if (isWordRevealed(revealed)) {
            System.out.println("You win!");
        } else {
            System.out.println("You lose! Out of attempts.");
        }
        System.out.println("The word was: " + secretWord);
        System.out.println("Final Score: " + score);

        scanner.close();
    }

    public static boolean isValidUppercase(String str) {
        if (str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (ch < 'A' || ch > 'Z') {
                return false;
            }
        }
        return true;
    }

    public static void printWord(String word, boolean[] revealed) {
        for (int i = 0; i < word.length(); i++) {
            if (revealed[i]) {
                System.out.print(word.charAt(i) + " ");
            } else {
                System.out.print("_ ");
            }
        }
        System.out.println();
    }

    public static boolean isWordRevealed(boolean[] revealed) {
        for (int i = 0; i < revealed.length; i++) {
            if (!revealed[i]) {
                return false;
            }
        }
        return true;
    }
}
