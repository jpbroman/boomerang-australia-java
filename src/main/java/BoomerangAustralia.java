/**
 * Launcher kept in the default package so that the original command-line syntax
 * still works: {@code java BoomerangAustralia 2 0} or {@code java BoomerangAustralia 127.0.0.1}.
 * It only forwards to {@link boomerang.app.Main}.
 */
public final class BoomerangAustralia {

    private BoomerangAustralia() {
    }

    public static void main(String[] args) {
        boomerang.app.Main.main(args);
    }
}
