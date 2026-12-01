package boomerang.app;

/**
 * The parsed command-line arguments. The original syntax is kept:
 * <pre>
 *   java BoomerangAustralia [#Players] [#Bots]   start a server
 *   java BoomerangAustralia [IP-address]         start a client
 * </pre>
 * Parsing is separated from starting the game so that the validation
 * (requirement 1: 2-4 players) can be unit tested without opening sockets.
 */
public sealed interface LaunchOptions {

    int MIN_PLAYERS = 2;
    int MAX_PLAYERS = 4;

    /** The editions that can be selected on the command line. */
    enum EditionId {
        AUSTRALIA,
        EUROPE;

        static EditionId parse(String value) {
            return switch (value.trim().toLowerCase()) {
                case "australia" -> AUSTRALIA;
                case "europe" -> EUROPE;
                default -> throw new IllegalArgumentException("Unknown edition: \"" + value + "\".");
            };
        }
    }

    /** Start a server for {@code humans} network players and {@code bots} bots. */
    record ServerOptions(int humans, int bots, EditionId edition, boolean alternatePassing)
            implements LaunchOptions {

        public ServerOptions(int humans, int bots) {
            this(humans, bots, EditionId.AUSTRALIA, false);
        }

        public int totalPlayers() {
            return humans + bots;
        }
    }

    /** Start a client that connects to the server at {@code host}. */
    record ClientOptions(String host) implements LaunchOptions {
    }

    /**
     * Parses the command-line arguments.
     *
     * @throws IllegalArgumentException if the arguments are invalid; the message explains why
     */
    static LaunchOptions parse(String[] args) {
        if (args.length == 1) {
            String host = args[0].trim();
            if (host.isEmpty()) {
                throw new IllegalArgumentException("The server address must not be empty.");
            }
            return new ClientOptions(host);
        }
        if (args.length >= 2 && args.length <= 4) {
            int humans = parseCount(args[0], "#Players");
            int bots = parseCount(args[1], "#Bots");
            int total = humans + bots;
            // Requirement 1: there can be between 2 and 4 players.
            if (total < MIN_PLAYERS || total > MAX_PLAYERS) {
                throw new IllegalArgumentException("The game is for " + MIN_PLAYERS + "-" + MAX_PLAYERS
                        + " players in total (players + bots), but " + total + " were given.");
            }
            EditionId edition = args.length >= 3 ? EditionId.parse(args[2]) : EditionId.AUSTRALIA;
            boolean alternate = false;
            if (args.length == 4) {
                if (!"--alternate".equalsIgnoreCase(args[3].trim())) {
                    throw new IllegalArgumentException("Unknown option: \"" + args[3] + "\".");
                }
                alternate = true;
            }
            return new ServerOptions(humans, bots, edition, alternate);
        }
        throw new IllegalArgumentException("Expected 1 argument (client) or 2-4 arguments (server), but got "
                + args.length + ".");
    }

    private static int parseCount(String value, String name) {
        int count;
        try {
            count = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number, but was \"" + value + "\".", e);
        }
        if (count < 0) {
            throw new IllegalArgumentException(name + " must not be negative, but was " + count + ".");
        }
        return count;
    }
}
