import java.util.Random;
import java.util.Scanner;

public class Battleship {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        int size = 10;
        int[] shipSizes = {3, 2, 1};
        int totalShipCells = 0;
        for (int len : shipSizes) {
            totalShipCells += len;
        }

        char[][] playerBoard = new char[size][size];
        char[][] computerBoard = new char[size][size];

        initBoard(playerBoard);
        initBoard(computerBoard);

        System.out.println("=== BATTLESHIP ===");
        System.out.println("Place your ships (rows 0-9, columns 0-9):");

        for (int i = 0; i < shipSizes.length; i++) {
            int length = shipSizes[i];
            boolean placed = false;

            while (!placed) {
                printBoard(playerBoard, false);
                if (length == 1) {
                    System.out.print("Enter row and column for 1-cell ship: ");
                    String line = scanner.nextLine().trim();
                    String[] parts = line.split("\\s+");

                    if (parts.length != 2 || !isNumber(parts[0]) || !isNumber(parts[1])) {
                        System.out.println("Invalid input. Enter two numbers 0-9.");
                        continue;
                    }

                    int row = Integer.parseInt(parts[0]);
                    int column = Integer.parseInt(parts[1]);

                    if (canPlaceShip(playerBoard, row, column, length, 'H')) {
                        placeShip(playerBoard, row, column, length, 'H');
                        placed = true;
                    } else {
                        System.out.println("Invalid placement (out of bounds or overlaps another ship). Try again.");
                    }
                } else {
                    System.out.print("Enter row, column, and direction (H/V) for " + length + "-cell ship: ");
                    String line = scanner.nextLine().trim();
                    String[] parts = line.split("\\s+");

                    if (parts.length != 3 || !isNumber(parts[0]) || !isNumber(parts[1])) {
                        System.out.println("Invalid input. Example: 2 3 H");
                        continue;
                    }

                    int row = Integer.parseInt(parts[0]);
                    int column = Integer.parseInt(parts[1]);
                    char dir = Character.toUpperCase(parts[2].charAt(0));

                    if (parts[2].length() != 1 || (dir != 'H' && dir != 'V')) {
                        System.out.println("Invalid direction. Use H (horizontal) or V (vertical).");
                        continue;
                    }

                    if (canPlaceShip(playerBoard, row, column, length, dir)) {
                        placeShip(playerBoard, row, column, length, dir);
                        placed = true;
                    } else {
                        System.out.println("Invalid placement (out of bounds or overlaps another ship). Try again.");
                    }
                }
            }
        }

        for (int i = 0; i < shipSizes.length; i++) {
            int length = shipSizes[i];
            boolean compPlaced = false;
            while (!compPlaced) {
                int row = random.nextInt(size);
                int column = random.nextInt(size);
                char dir = random.nextBoolean() ? 'H' : 'V';
                if (canPlaceShip(computerBoard, row, column, length, dir)) {
                    placeShip(computerBoard, row, column, length, dir);
                    compPlaced = true;
                }
            }
        }

        int playerCellsLeft = totalShipCells;
        int computerCellsLeft = totalShipCells;
        int playerValidShots = 0;
        int computerValidShots = 0;
        boolean surrendered = false;

        while (playerCellsLeft > 0 && computerCellsLeft > 0 && !surrendered) {
            System.out.println("\nYour Board:");
            printBoard(playerBoard, false);
            System.out.println("Computer Board:");
            printBoard(computerBoard, true);
            System.out.println("Remaining Ship Cells -> You: " + playerCellsLeft + " | Computer: " + computerCellsLeft);

            boolean validPlayerShot = false;
            while (!validPlayerShot) {
                System.out.print("Your shot (row column) or 'surrender' to give up: ");
                String line = scanner.nextLine().trim();

                if (line.equalsIgnoreCase("surrender")) {
                    surrendered = true;
                    validPlayerShot = true;
                    System.out.println("You surrendered!");
                    continue;
                }

                String[] parts = line.split("\\s+");
                if (parts.length != 2 || !isNumber(parts[0]) || !isNumber(parts[1])) {
                    System.out.println("Invalid input. Enter two numbers 0-9 (e.g., 2 4) or 'surrender'.");
                    continue;
                }

                int row = Integer.parseInt(parts[0]);
                int column = Integer.parseInt(parts[1]);

                if (row < 0 || row >= size || column < 0 || column >= size) {
                    System.out.println("Invalid coordinates. Try again.");
                } else if (computerBoard[row][column] == 'X' || computerBoard[row][column] == 'o') {
                    System.out.println("Already shot there. Try again.");
                } else {
                    validPlayerShot = true;
                    playerValidShots++;
                    if (computerBoard[row][column] == 'S') {
                        computerBoard[row][column] = 'X';
                        computerCellsLeft--;
                        System.out.println("Hit!");
                    } else {
                        computerBoard[row][column] = 'o';
                        System.out.println("Miss.");
                    }
                }
            }

            if (computerCellsLeft == 0 || surrendered) {
                break;
            }

            boolean validCompShot = false;
            while (!validCompShot) {
                int row = random.nextInt(size);
                int column = random.nextInt(size);
                if (playerBoard[row][column] != 'X' && playerBoard[row][column] != 'o') {
                    validCompShot = true;
                    computerValidShots++;
                    System.out.println("Computer shot: row " + row + ", column " + column);
                    if (playerBoard[row][column] == 'S') {
                        playerBoard[row][column] = 'X';
                        playerCellsLeft--;
                        System.out.println("Hit!");
                    } else {
                        playerBoard[row][column] = 'o';
                        System.out.println("Miss.");
                    }
                }
            }
        }

        System.out.println("\n=== GAME OVER ===");
        System.out.println("Final Computer Board (ships revealed):");
        printBoard(computerBoard, false);

        if (surrendered) {
            System.out.println("Winner: Computer (Player surrendered)!");
            System.out.println("Your valid shots: " + playerValidShots);
        } else if (computerCellsLeft == 0) {
            System.out.println("Winner: Player!");
            System.out.println("Your valid shots: " + playerValidShots);
        } else {
            System.out.println("Winner: Computer!");
            System.out.println("Computer valid shots: " + computerValidShots);
        }

        scanner.close();
    }

    public static boolean canPlaceShip(char[][] board, int row, int column, int length, char dir) {
        int size = board.length;
        if (row < 0 || row >= size || column < 0 || column >= size) {
            return false;
        }
        if (dir == 'H') {
            if (column + length > size) {
                return false;
            }
            for (int c = column; c < column + length; c++) {
                if (board[row][c] != '~') {
                    return false;
                }
            }
        } else {
            if (row + length > size) {
                return false;
            }
            for (int r = row; r < row + length; r++) {
                if (board[r][column] != '~') {
                    return false;
                }
            }
        }
        return true;
    }

    public static void placeShip(char[][] board, int row, int column, int length, char dir) {
        if (dir == 'H') {
            for (int c = column; c < column + length; c++) {
                board[row][c] = 'S';
            }
        } else {
            for (int r = row; r < row + length; r++) {
                board[r][column] = 'S';
            }
        }
    }

    public static boolean isNumber(String str) {
        if (str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (i == 0 && ch == '-' && str.length() > 1) {
                continue;
            }
            if (!Character.isDigit(ch)) {
                return false;
            }
        }
        return true;
    }

    public static void initBoard(char[][] board) {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                board[i][j] = '~';
            }
        }
    }

    public static void printBoard(char[][] board, boolean hideShips) {
        System.out.print("  ");
        for (int j = 0; j < board.length; j++) {
            System.out.print(j + " ");
        }
        System.out.println();

        for (int i = 0; i < board.length; i++) {
            System.out.print(i + " ");
            for (int j = 0; j < board[i].length; j++) {
                char cell = board[i][j];
                if (hideShips && cell == 'S') {
                    System.out.print("~ ");
                } else {
                    System.out.print(cell + " ");
                }
            }
            System.out.println();
        }
    }
}