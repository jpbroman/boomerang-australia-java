package boomerang.app;

import boomerang.edition.australia.AustraliaEdition;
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
              Server: java BoomerangAustralia [#Players] [#Bots]   (example: java BoomerangAustralia 2 0)
              Client: java BoomerangAustralia [IP-address]         (example: java BoomerangAustralia 127.0.0.1)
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
        GameServer server = new GameServer(new AustraliaEdition(), options.humans(), options.bots(),
                new Random(), System.out);
        int port = server.bind(GameServer.DEFAULT_PORT);
        System.out.println("Server started on port " + port + " for " + options.humans() + " player(s) and "
                + options.bots() + " bot(s).");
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
