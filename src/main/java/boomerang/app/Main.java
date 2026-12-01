package boomerang.app;

import boomerang.edition.Edition;
import boomerang.edition.australia.AustraliaEdition;
import boomerang.edition.europe.EuropeEdition;
import boomerang.game.AlternatingPassing;
import boomerang.game.NextPlayerPassing;
import boomerang.game.PassingStrategy;
import boomerang.network.GameClient;
import boomerang.network.GameServer;
import boomerang.ui.ConsoleView;
import java.io.IOException;
import java.util.Random;

/**
 * Entry point. Parses the arguments and starts either the server or a client.
 * All game logic lives in the core packages; this class only wires things together
 * (the edition is chosen here, so a future edition is selected in one place).
 */
public final class Main {

    static final String USAGE = """
            Usage:
              Server: java BoomerangAustralia [#Players] [#Bots] [australia|europe] [--alternate]
                      Example: java BoomerangAustralia 2 0 europe
              Client: java BoomerangAustralia [IP-address]
                      Example: java BoomerangAustralia 127.0.0.1
            The edition defaults to australia. --alternate enables Europe's direction variant.
            The game is for 2-4 players in total (players + bots).
            Start the server first; it waits until all network players have connected.""";

    private Main() {
    }

    public static void main(String[] args) {
        LaunchOptions options;
        try {
            options = LaunchOptions.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println(USAGE);
            System.exit(1);
            return;
        }
        try {
            switch (options) {
                case LaunchOptions.ServerOptions server -> runServer(server);
                case LaunchOptions.ClientOptions client -> runClient(client);
            }
        } catch (IOException e) {
            System.err.println("Network error: " + e.getMessage());
            System.exit(1);
        } catch (RuntimeException e) {
            System.err.println("Unexpected error: " + e);
            System.exit(1);
        }
    }

    private static void runServer(LaunchOptions.ServerOptions options) throws IOException {
        Edition edition = switch (options.edition()) {
            case AUSTRALIA -> new AustraliaEdition();
            case EUROPE -> new EuropeEdition();
        };
        PassingStrategy passing = options.alternatePassing()
                ? new AlternatingPassing() : new NextPlayerPassing();
        GameServer server = new GameServer(edition, options.humans(), options.bots(), passing,
                new Random(), System.out);
        int port = server.bind(GameServer.DEFAULT_PORT);
        System.out.println("Server started on port " + port + " for " + edition.name() + ", "
                + options.humans() + " player(s) and " + options.bots() + " bot(s).");
        server.run();
        System.out.println("The game is over.");
    }

    private static void runClient(LaunchOptions.ClientOptions options) throws IOException {
        try {
            GameClient.connect(options.host(), GameServer.DEFAULT_PORT, new ConsoleView()).run();
        } catch (java.net.ConnectException e) {
            throw new IOException("Could not connect to " + options.host() + ":" + GameServer.DEFAULT_PORT
                    + ". Is the server started?", e);
        }
    }
}
