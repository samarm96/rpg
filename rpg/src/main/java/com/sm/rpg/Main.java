package com.sm.rpg;

import java.util.Scanner;

import com.sm.rpg.game.RpgGameState;
import com.sm.rpg.launch.RpgLaunchConfigParser;
import com.sm.rpg.loop.ConsoleRenderer;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.loop.TurnCommand;
import com.sm.rpg.loop.TurnInputBuffer;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        var config = parseConfig(args);
        if (config == null || config.helpRequested()) {
            return;
        }

        var log = new GameLog(8);
        var input = new TurnInputBuffer();
        var game = RpgGameState.create(config.model(), input, log, config.generator());
        log.add(config.summary());

        var renderer = new ConsoleRenderer();
        printHelp();

        try (var scanner = new Scanner(System.in)) {
            while (true) {
                renderer.render(game.world(), game.tick(), game.log());

                if (!game.playerAlive()) {
                    System.out.println("\nGame Over. Type 'quit' to exit or restart the app to play again.");
                    break;
                }

                if (game.enemyCount() == 0) {
                    System.out.println("\nVictory! All enemies are defeated.");
                    break;
                }

                System.out.print("\nAction [w/a/s/d, f attack, p potion, . wait, help, quit]: ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String raw = scanner.nextLine().trim().toLowerCase();
                if (raw.isEmpty()) {
                    raw = ".";
                }

                if (raw.equals("help") || raw.equals("h") || raw.equals("?")) {
                    printHelp();
                    continue;
                }

                if (raw.equals("quit") || raw.equals("q") || raw.equals("exit")) {
                    System.out.println("Exiting RPG.");
                    break;
                }

                var parsed = TurnCommand.parse(raw);
                if (parsed.isEmpty()) {
                    log.add("Unknown input: '" + raw + "'. Type 'help'.");
                    continue;
                }

                input.submit(parsed.get());
                game.step();
            }
        }
    }

    private static void printHelp() {
        System.out.println();
        System.out.println("Text RPG Controls");
        System.out.println("  w/a/s/d : move");
        System.out.println("  f       : attack nearest enemy in range");
        System.out.println("  p       : drink one potion (if available)");
        System.out.println("  .       : wait a turn");
        System.out.println("  help    : show controls");
        System.out.println("  quit    : exit");
        System.out.println();
    }

    private static com.sm.rpg.launch.RpgLaunchConfig parseConfig(String[] args) {
        try {
            var config = RpgLaunchConfigParser.parse(args);
            if (config.helpRequested()) {
                System.out.println(RpgLaunchConfigParser.helpText());
            }
            return config;
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid RPG options: " + ex.getMessage());
            System.out.println();
            System.out.println(RpgLaunchConfigParser.helpText());
            return null;
        }
    }

}
