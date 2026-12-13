import java.util.Scanner;

public class Main {
    private static final int TYPEWRITER_DELAY_MS = 65;
    private static final int RESULT_PAUSE_MS = 1000;
    private static final int ATTACK_POSE_MS = 400;
    private static final int PROJECTILE_STEP_MS = 80;
    private static final int PROJECTILE_STEPS = 8;
    private static final int OUTCOME_PAUSE_MS = 500;

    private static final int ARENA_WIDTH = 72;
    private static final int FIGURE_WIDTH = 18;
    private static final int FIGURE_HEIGHT = 9;
    private static final int LABEL_ROW = 0;
    private static final int FIGURE_TOP_ROW = 1;
    private static final int PROJECTILE_ROW = 5;
    private static final int ARENA_HEIGHT = FIGURE_TOP_ROW + FIGURE_HEIGHT;
    private static final int LEFT_FIGURE_COLUMN = 4;
    private static final int RIGHT_FIGURE_COLUMN = ARENA_WIDTH - LEFT_FIGURE_COLUMN - FIGURE_WIDTH;
    private static final int RIGHT_BLOCK_COLUMN = 42;
    private static final int HEALTH_BAR_LENGTH = 20;
    private static final int HIT_SHIFT = 2;
    private static final int DODGE_SHIFT = 4;

    private static final int QUIT_OPTION = 8;

    private static final int MISSED = 0;
    private static final int DODGED = 1;
    private static final int HIT = 2;

    // Alle Figuren schauen nach rechts. Für die rechte Seite werden sie gespiegelt.
    private static final String[] MAGE_IDLE = {
            "      /\\",
            "     /  \\",
            "    /____\\",
            "     (o o)   *",
            "    __|=|__  |",
            "   /  |  |  \\|",
            "      |  |   |",
            "     /    \\  |",
            "    /______\\ |"
    };
    private static final String[] MAGE_ATTACK = {
            "      /\\",
            "     /  \\",
            "    /____\\",
            "     (o o)  \\ /",
            "    __|=|___-*-",
            "   /  |  |  / \\",
            "      |  |",
            "     /    \\",
            "    /______\\"
    };
    private static final String[] FIGHTER_IDLE = {
            "     ____",
            "    [o  o]",
            "    [_==_]  __",
            "   __|  |__|  |",
            "  |  |  |  |  |",
            "  |  |__|  |__|",
            "     |  |",
            "     |  |",
            "    _|  |_"
    };
    private static final String[] FIGHTER_ATTACK = {
            "     ____",
            "    [>  <]",
            "    [_==_]    __",
            "   __|  |____|  |",
            "  |  |  |    |  |",
            "  |  |__|    |__|",
            "     /  \\",
            "    /    \\",
            "  _/      \\_"
    };
    private static final String[] ASSASSIN_IDLE = {
            "      ___",
            "     (- -)",
            "     _\\_/_",
            "    / | | \\",
            "   /  | |  \\",
            "      | |   \\",
            "     /   \\   \\",
            "    /     \\",
            "   _/     \\_"
    };
    private static final String[] ASSASSIN_ATTACK = {
            "      ___",
            "     (> <)",
            "     _\\_/______",
            "    / | |     /",
            "   /  | |",
            "      | |",
            "     /   \\",
            "    /     \\",
            "  _/       \\_"
    };
    private static final String[] ARCHER_IDLE = {
            "      ___",
            "     (o o)",
            "      \\_/   )",
            "    __| |__ |\\",
            "   /  | |  \\| \\",
            "      | |   | /",
            "     /   \\  |/",
            "    /     \\ )",
            "   _/     \\_"
    };
    private static final String[] ARCHER_ATTACK = {
            "      ___",
            "     (o -)",
            "      \\_/    )",
            "    __| |___/|",
            "   /  | |---->",
            "      | |   \\|",
            "     /   \\   )",
            "    /     \\",
            "   _/     \\_"
    };

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Champion[] champions = createChampions();

        System.out.println("=== Champion-Arena ===");
        System.out.println("Wähle deinen Champion:");
        for (int i = 0; i < champions.length; i++) {
            System.out.println((i + 1) + ". " + champions[i].name + " ("
                    + champions[i].role + ")"
                    + " (Geschwindigkeit: " + champions[i].speed
                    + ", Stärke: " + champions[i].strength
                    + ", Schutz: " + champions[i].protection
                    + ", Treffsicherheit: " + champions[i].accuracy + ")");
        }

        int choice = readChoice(scanner, champions.length);
        Champion player = champions[choice - 1];
        System.out.println("\nDu spielst " + player.name + "!");

        // Der Spieler kämpft nacheinander gegen alle anderen Champions.
        // Nach einer Niederlage endet das Spiel sofort.
        int numberOfOpponents = champions.length - 1;
        int wins = 0;
        int round = 1;
        Champion lostAgainst = null;
        for (int i = 0; i < champions.length && lostAgainst == null; i++) {
            if (i != choice - 1) {
                if (playRound(scanner, player, champions[i], round)) {
                    wins++;
                } else {
                    lostAgainst = champions[i];
                }
                round++;
            }
        }

        pause(RESULT_PAUSE_MS);
        printEndingScreen(player, wins, numberOfOpponents, lostAgainst);
        scanner.close();
    }

    private static void printEndingScreen(Champion player, int wins, int numberOfOpponents,
                                          Champion lostAgainst) {
        clearScreen();
        System.out.println("=== Spielende ===");
        System.out.println();
        if (lostAgainst == null) {
            System.out.println("Du hast alle Champions besiegt. Glückwunsch!");
        } else {
            System.out.println(player.name + " wurde von " + lostAgainst.name + " besiegt.");
        }
        System.out.println("Gewonnene Runden: " + wins + " von " + numberOfOpponents);
        System.out.println();
        System.out.println("Verwendete Angriffe:");
        for (int i = 0; i < player.abilities.length; i++) {
            Ability ability = player.abilities[i];
            System.out.println("  " + padRight(ability.name, 20) + ability.timesUsed + "x");
        }
        System.out.println();
        System.out.println("Danke fürs Spielen!");
    }

    private static Champion[] createChampions() {
        Champion[] champions = new Champion[4];
        champions[0] = new Champion("Seraphine", "Magierin", 5, 7, 5, 7,
                MAGE_IDLE, MAGE_ATTACK, "~*",
                new Ability[]{
                        new Ability("Arkane Kugel", "Zuverlässiger Zauber", 10, 0),
                        new Ability("Feuerstoß", "Starker Zauber", -5, 6),
                        new Ability("Magischer Strahl", "Ausgewogener Zauber", 0, 3)
                });
        champions[1] = new Champion("Volibear", "Kämpfer", 5, 8, 7, 4,
                FIGHTER_IDLE, FIGHTER_ATTACK, ")))",
                new Ability[]{
                        new Ability("Schneller Hieb", "Zuverlässiger Angriff", 10, 0),
                        new Ability("Wuchtiger Schlag", "Starker Angriff", -5, 6),
                        new Ability("Schildstoß", "Ausgewogener Angriff", 0, 3)
                });
        champions[2] = new Champion("Master Yi", "Assassin", 9, 6, 4, 5,
                ASSASSIN_IDLE, ASSASSIN_ATTACK, "=>",
                new Ability[]{
                        new Ability("Schattenstich", "Zuverlässiger Angriff", 10, 0),
                        new Ability("Tödlicher Schnitt", "Starker Angriff", -5, 6),
                        new Ability("Wirbelklinge", "Ausgewogener Angriff", 0, 3)
                });
        champions[3] = new Champion("Ashe", "Schützin", 6, 5, 5, 8,
                ARCHER_IDLE, ARCHER_ATTACK, "-->",
                new Ability[]{
                        new Ability("Schnellschuss", "Zuverlässiger Angriff", 10, 0),
                        new Ability("Durchschuss", "Starker Angriff", -5, 6),
                        new Ability("Präzisionsschuss", "Ausgewogener Angriff", 0, 3)
                });
        return champions;
    }

    private static int readChoice(Scanner scanner, int numberOfChampions) {
        while (true) {
            System.out.print("Deine Wahl (1-" + numberOfChampions + "): ");
            int choice = readNumber(scanner);
            if (choice >= 1 && choice <= numberOfChampions) {
                return choice;
            }
            System.out.println("Das war keine gültige Eingabe. Bitte gib eine Zahl von 1 bis "
                    + numberOfChampions + " ein.");
        }
    }

    // Liest eine Zeile und wandelt sie in eine Zahl um.
    // Ist die Eingabe keine Zahl, wird -1 zurückgegeben, damit der Aufrufer erneut fragen kann.
    private static int readNumber(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            // Die Eingabe wurde geschlossen (z. B. Strg+D / Strg+Z), es kann nicht erneut gefragt werden.
            System.out.println();
            System.out.println("Eingabe abgebrochen. Spiel wird beendet.");
            System.exit(0);
        }
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private static boolean playRound(Scanner scanner, Champion player, Champion opponent, int round) {
        player.health = player.maximumHealth;
        opponent.health = opponent.maximumHealth;

        while (player.health > 0 && opponent.health > 0) {
            printScene(round, player, opponent, player.health, opponent.health,
                    buildArena(player.idleFigure, 0, "", opponent.idleFigure, 0, ""));
            Ability selectedAbility = readAbilityChoice(scanner, player);
            animateAttack(round, player, opponent, true, selectedAbility);

            if (opponent.health > 0) {
                Ability opponentAbility = opponent.abilities[randomIndex(opponent.abilities.length)];
                animateAttack(round, player, opponent, false, opponentAbility);
            }
        }

        String playerLabel = "";
        String opponentLabel = "";
        if (player.health > 0) {
            opponentLabel = "K.O.";
        } else {
            playerLabel = "K.O.";
        }
        printScene(round, player, opponent, player.health, opponent.health,
                buildArena(player.idleFigure, 0, playerLabel, opponent.idleFigure, 0, opponentLabel));
        if (player.health > 0) {
            typeText(player.name + " gewinnt die Runde!");
            System.out.println();
            return true;
        }

        typeText(opponent.name + " gewinnt die Runde!");
        System.out.println();
        return false;
    }

    private static AttackResult performAttack(Champion attacker, Champion defender, Ability ability) {
        String result = attacker.name + " verwendet " + ability.name + ". ";
        int hitChance = 70 + attacker.accuracy * 3 + ability.accuracyBonus;
        if (hitChance < 5) {
            hitChance = 5;
        }
        if (hitChance > 95) {
            hitChance = 95;
        }
        if (!random(hitChance)) {
            return new AttackResult(result + attacker.name + " verfehlt den Angriff.", MISSED, 0);
        }

        int dodgeChance = 5 + defender.speed;
        if (random(dodgeChance)) {
            return new AttackResult(result + defender.name + " weicht dem Angriff aus.", DODGED, 0);
        }

        int damage = 4 + attacker.strength + ability.damageBonus;
        if (random(attacker.strength * 6)) {
            damage += 5;
            result += attacker.name + " landet einen starken Treffer! ";
        }

        if (random(defender.protection * 5)) {
            damage = (damage + 1) / 2;
            result += defender.name + " blockt einen Teil des Schadens. ";
        }

        if (damage < 1) {
            damage = 1;
        }
        defender.health -= damage;
        if (defender.health < 0) {
            defender.health = 0;
        }
        return new AttackResult(result + attacker.name + " trifft und verursacht " + damage + " Schaden.",
                HIT, damage);
    }

    private static boolean random(int probability) {
        return Math.random() * 100 < probability;
    }

    private static int randomIndex(int length) {
        return (int) (Math.random() * length);
    }

    private static Ability readAbilityChoice(Scanner scanner, Champion champion) {
        while (true) {
            System.out.println("\nWähle eine Fähigkeit für " + champion.name + ":");
            for (int i = 0; i < champion.abilities.length; i++) {
                Ability ability = champion.abilities[i];
                System.out.println((i + 1) + ". " + ability.name + " - " + ability.description);
            }
            System.out.println();
            System.out.println(QUIT_OPTION + ". Spiel beenden");
            System.out.print("Deine Wahl (1-" + champion.abilities.length
                    + " oder " + QUIT_OPTION + "): ");

            int choice = readNumber(scanner);
            if (choice == QUIT_OPTION) {
                System.out.println("Spiel wird beendet. Bis zum nächsten Mal!");
                System.exit(0);
            }
            if (choice >= 1 && choice <= champion.abilities.length) {
                Ability selected = champion.abilities[choice - 1];
                selected.timesUsed++;
                return selected;
            }
            System.out.println("Das war keine gültige Eingabe. Bitte gib eine Zahl von 1 bis "
                    + champion.abilities.length + " oder " + QUIT_OPTION + " ein.");
        }
    }

    // Zeigt einen Angriff in drei Schritten: Angriffshaltung, fliegendes Geschoss, Ergebnis.
    private static void animateAttack(int round, Champion player, Champion opponent,
                                      boolean playerAttacks, Ability ability) {
        Champion attacker = opponent;
        Champion defender = player;
        if (playerAttacks) {
            attacker = player;
            defender = opponent;
        }
        int playerHealthBefore = player.health;
        int opponentHealthBefore = opponent.health;
        AttackResult result = performAttack(attacker, defender, ability);

        String[] playerPose = player.idleFigure;
        String[] opponentPose = opponent.attackFigure;
        String playerLabel = "";
        String opponentLabel = ability.name;
        if (playerAttacks) {
            playerPose = player.attackFigure;
            opponentPose = opponent.idleFigure;
            playerLabel = ability.name;
            opponentLabel = "";
        }

        printScene(round, player, opponent, playerHealthBefore, opponentHealthBefore,
                buildArena(playerPose, 0, playerLabel, opponentPose, 0, opponentLabel));
        pause(ATTACK_POSE_MS);

        String projectile = attacker.projectile;
        int startColumn = LEFT_FIGURE_COLUMN + FIGURE_WIDTH;
        int endColumn = RIGHT_FIGURE_COLUMN - projectile.length();
        if (!playerAttacks) {
            projectile = mirrorText(projectile);
            startColumn = RIGHT_FIGURE_COLUMN - projectile.length();
            endColumn = LEFT_FIGURE_COLUMN + FIGURE_WIDTH;
        }
        for (int step = 0; step <= PROJECTILE_STEPS; step++) {
            char[][] arena = buildArena(playerPose, 0, playerLabel, opponentPose, 0, opponentLabel);
            int column = startColumn + (endColumn - startColumn) * step / PROJECTILE_STEPS;
            placeText(arena, PROJECTILE_ROW, column, projectile);
            printScene(round, player, opponent, playerHealthBefore, opponentHealthBefore, arena);
            pause(PROJECTILE_STEP_MS);
        }

        // Der Verteidiger wird bei einem Treffer zurückgestoßen und springt beim Ausweichen weiter weg.
        int shift = 0;
        String outcomeLabel = "Verfehlt!";
        if (result.outcome == HIT) {
            shift = HIT_SHIFT;
            outcomeLabel = "-" + result.damage;
        } else if (result.outcome == DODGED) {
            shift = DODGE_SHIFT;
            outcomeLabel = "Ausgewichen!";
        }
        char[][] arena;
        if (playerAttacks) {
            arena = buildArena(player.idleFigure, 0, "", opponent.idleFigure, shift, outcomeLabel);
        } else {
            arena = buildArena(player.idleFigure, -shift, outcomeLabel, opponent.idleFigure, 0, "");
        }
        printScene(round, player, opponent, player.health, opponent.health, arena);
        pause(OUTCOME_PAUSE_MS);
        System.out.println();
        typeText(result.text);
        System.out.println();
        pauseAfterAttack();
    }

    private static char[][] buildArena(String[] playerFigure, int playerShift, String playerLabel,
                                       String[] opponentFigure, int opponentShift, String opponentLabel) {
        char[][] arena = new char[ARENA_HEIGHT][ARENA_WIDTH];
        for (int row = 0; row < ARENA_HEIGHT; row++) {
            for (int column = 0; column < ARENA_WIDTH; column++) {
                arena[row][column] = ' ';
            }
        }
        placeFigure(arena, playerFigure, LEFT_FIGURE_COLUMN + playerShift, false);
        placeFigure(arena, opponentFigure, RIGHT_FIGURE_COLUMN + opponentShift, true);
        placeLabel(arena, playerLabel, LEFT_FIGURE_COLUMN + playerShift);
        placeLabel(arena, opponentLabel, RIGHT_FIGURE_COLUMN + opponentShift);
        return arena;
    }

    private static void placeFigure(char[][] arena, String[] figure, int column, boolean mirrored) {
        for (int row = 0; row < figure.length; row++) {
            String line = figure[row];
            for (int i = 0; i < line.length(); i++) {
                char symbol = line.charAt(i);
                if (symbol == ' ') {
                    continue;
                }
                int targetColumn = column + i;
                if (mirrored) {
                    symbol = mirrorChar(symbol);
                    targetColumn = column + FIGURE_WIDTH - 1 - i;
                }
                placeChar(arena, FIGURE_TOP_ROW + row, targetColumn, symbol);
            }
        }
    }

    private static void placeLabel(char[][] arena, String label, int figureColumn) {
        int column = figureColumn + (FIGURE_WIDTH - label.length()) / 2;
        if (column < 0) {
            column = 0;
        }
        if (column + label.length() > ARENA_WIDTH) {
            column = ARENA_WIDTH - label.length();
        }
        placeText(arena, LABEL_ROW, column, label);
    }

    private static void placeText(char[][] arena, int row, int column, String text) {
        for (int i = 0; i < text.length(); i++) {
            placeChar(arena, row, column + i, text.charAt(i));
        }
    }

    private static void placeChar(char[][] arena, int row, int column, char symbol) {
        if (row >= 0 && row < ARENA_HEIGHT && column >= 0 && column < ARENA_WIDTH) {
            arena[row][column] = symbol;
        }
    }

    private static String mirrorText(String text) {
        String mirrored = "";
        for (int i = text.length() - 1; i >= 0; i--) {
            mirrored += mirrorChar(text.charAt(i));
        }
        return mirrored;
    }

    private static char mirrorChar(char symbol) {
        switch (symbol) {
            case '/': return '\\';
            case '\\': return '/';
            case '(': return ')';
            case ')': return '(';
            case '[': return ']';
            case ']': return '[';
            case '<': return '>';
            case '>': return '<';
            default: return symbol;
        }
    }

    private static void printScene(int round, Champion player, Champion opponent,
                                   int playerHealth, int opponentHealth, char[][] arena) {
        clearScreen();
        printRoundHeader(round, player, opponent);
        printHealth(player, opponent, playerHealth, opponentHealth);
        System.out.println();
        for (int row = 0; row < ARENA_HEIGHT; row++) {
            System.out.println(trimRight(new String(arena[row])));
        }
        System.out.println(repeatChar('=', ARENA_WIDTH));
    }

    private static String trimRight(String text) {
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == ' ') {
            end--;
        }
        return text.substring(0, end);
    }

    private static String repeatChar(char symbol, int count) {
        String text = "";
        for (int i = 0; i < count; i++) {
            text += symbol;
        }
        return text;
    }

    private static String padRight(String text, int width) {
        String padded = text;
        while (padded.length() < width) {
            padded += " ";
        }
        return padded;
    }

    private static String healthBar(int health, int maximumHealth) {
        int filled = health * HEALTH_BAR_LENGTH / maximumHealth;
        if (health > 0 && filled == 0) {
            filled = 1;
        }
        return "[" + repeatChar('█', filled)
                + repeatChar('░', HEALTH_BAR_LENGTH - filled) + "] "
                + health + "/" + maximumHealth;
    }

    private static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static void printRoundHeader(int round, Champion player, Champion opponent) {
        System.out.println("=== Runde " + round + ": " + player.name
                + " gegen " + opponent.name + " ===");
        System.out.println();
    }

    private static void clearScreen() {
        try {
            String osName = System.getProperty("os.name").toLowerCase();
            if (osName.contains("windows") && System.console() != null) {
                System.out.print("\u001B[H\u001B[2J\u001B[3J");
                System.out.flush();
                return;
            }
        } catch (Exception exception) {
            // Fortfahren mit dem Fallback, falls das Terminal keine ANSI-Ausgaben unterstützt.
        }

        for (int i = 0; i < 30; i++) {
            System.out.println();
        }
        System.out.flush();
    }

    private static void typeText(String text) {
        for (int i = 0; i < text.length(); i++) {
            System.out.print(text.charAt(i));
            System.out.flush();
            try {
                Thread.sleep(TYPEWRITER_DELAY_MS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static void pauseAfterAttack() {
        try {
            Thread.sleep(RESULT_PAUSE_MS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static void printHealth(Champion player, Champion opponent,
                                    int playerHealth, int opponentHealth) {
        System.out.println(padRight(player.name + " (" + player.role + ")", RIGHT_BLOCK_COLUMN)
                + opponent.name + " (" + opponent.role + ")");
        System.out.println(padRight(healthBar(playerHealth, player.maximumHealth), RIGHT_BLOCK_COLUMN)
                + healthBar(opponentHealth, opponent.maximumHealth));
    }

    private static class Champion {
        private final String name;
        private final String role;
        private final int speed;
        private final int strength;
        private final int protection;
        private final int accuracy;
        private final int maximumHealth;
        private final String[] idleFigure;
        private final String[] attackFigure;
        private final String projectile;
        private final Ability[] abilities;
        private int health;

        private Champion(String name, String role, int speed, int strength,
                         int protection, int accuracy, String[] idleFigure,
                         String[] attackFigure, String projectile, Ability[] abilities) {
            this.name = name;
            this.role = role;
            this.speed = speed;
            this.strength = strength;
            this.protection = protection;
            this.accuracy = accuracy;
            this.maximumHealth = 70 + protection * 10;
            this.idleFigure = idleFigure;
            this.attackFigure = attackFigure;
            this.projectile = projectile;
            this.abilities = abilities;
            this.health = maximumHealth;
        }
    }

    private static class AttackResult {
        private final String text;
        private final int outcome;
        private final int damage;

        private AttackResult(String text, int outcome, int damage) {
            this.text = text;
            this.outcome = outcome;
            this.damage = damage;
        }
    }

    private static class Ability {
        private final String name;
        private final String description;
        private final int accuracyBonus;
        private final int damageBonus;
        private int timesUsed;

        private Ability(String name, String description, int accuracyBonus, int damageBonus) {
            this.name = name;
            this.description = description;
            this.accuracyBonus = accuracyBonus;
            this.damageBonus = damageBonus;
        }
    }
}

