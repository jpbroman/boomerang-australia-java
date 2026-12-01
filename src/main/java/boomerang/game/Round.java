package boomerang.game;

import boomerang.edition.Edition;
import boomerang.event.EventBus;
import boomerang.event.GameEvent;
import boomerang.event.GameEvent.PlayerRoundScore;
import boomerang.model.Card;
import boomerang.model.Deck;
import boomerang.model.PlayerState;
import boomerang.model.Region;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.BonusRule;
import boomerang.scoring.BonusTracker;
import boomerang.scoring.ChoiceScoringRule;
import boomerang.scoring.RoundContext;
import boomerang.scoring.ScoreOption;
import boomerang.scoring.ScoringRule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Plays one round: deal, choose Throw cards, draft by passing hands, pass the Catch
 * cards, reveal the Throw cards and score (requirements 2-10). Players are asked
 * one at a time; every choice is validated before it is applied.
 */
final class Round {

    private final Edition edition;
    private final List<PlayerSeat> seats;
    private final PassingStrategy passing;
    private final EventBus events;
    private final BonusTracker bonusTracker;
    private final Random random;
    private List<Card> unusedFromPreviousRound = List.of();

    Round(Edition edition, List<PlayerSeat> seats, PassingStrategy passing, EventBus events,
          BonusTracker bonusTracker, Random random) {
        this.edition = edition;
        this.seats = seats;
        this.passing = passing;
        this.events = events;
        this.bonusTracker = bonusTracker;
        this.random = random;
    }

    void play(int round) {
        events.publish(new GameEvent.RoundStarted(round));
        dealHands();
        chooseThrowCards();
        int step = 0;
        while (seats.get(0).state().hand().size() > 1) { // requirement 8: until one card remains
            passHands(round, false);                       // requirement 6
            draftOneCardEach();                            // requirement 7
            step++;
            publishVisibleDrafts(round, step);             // requirement 7: show the cards
        }
        passHands(round, true);                            // requirement 9: Catch card
        revealThrowCards(round);                           // requirement 5
        score(round);                                      // requirement 10
    }

    /**
     * Requirements 2-4 and 11: seven cards each. With fewer than four players the
     * undealt cards are kept face down and dealt first in the next round.
     */
    private void dealHands() {
        List<Card> used = new ArrayList<>(edition.cards());
        used.removeAll(unusedFromPreviousRound);
        Collections.shuffle(used, random);
        List<Card> ordered = new ArrayList<>(unusedFromPreviousRound);
        ordered.addAll(used);
        Deck deck = new Deck(ordered, random);
        for (PlayerSeat seat : seats) {
            seat.state().clearRoundCards();
            seat.state().receiveHand(deck.deal(edition.handSize()));
        }
        unusedFromPreviousRound = deck.remaining();
    }

    /** Requirement 5: each player picks a Throw card, which stays hidden from the others. */
    private void chooseThrowCards() {
        for (PlayerSeat seat : seats) {
            seat.state().draftFromHand(askForCard(seat, ChoicePurpose.THROW));
        }
    }

    private void draftOneCardEach() {
        for (PlayerSeat seat : seats) {
            seat.state().draftFromHand(askForCard(seat, ChoicePurpose.DRAFT));
        }
    }

    /** Collects every hand first, then delivers them, so no player sees a hand twice. */
    private void passHands(int round, boolean finalPass) {
        int count = seats.size();
        List<List<Card>> hands = new ArrayList<>();
        for (PlayerSeat seat : seats) {
            hands.add(seat.state().takeHand());
        }
        for (int from = 0; from < count; from++) {
            PlayerState receiver = seats.get(passing.receiver(from, count, round, finalPass)).state();
            if (finalPass) {
                receiver.addCatchCard(hands.get(from).get(0));
            } else {
                receiver.receiveHand(hands.get(from));
            }
        }
    }

    private Card askForCard(PlayerSeat seat, ChoicePurpose purpose) {
        List<Card> hand = seat.state().hand();
        Card chosen = seat.controller().chooseCard(hand, purpose);
        if (chosen == null || !hand.contains(chosen)) {
            throw new IllegalStateException(seat.state() + " chose " + chosen + ", which is not in the hand " + hand);
        }
        return chosen;
    }

    private void publishVisibleDrafts(int round, int step) {
        Map<Integer, List<Card>> visible = new LinkedHashMap<>();
        for (PlayerSeat seat : seats) {
            visible.put(seat.state().id(), List.copyOf(seat.state().visibleDraft()));
        }
        events.publish(new GameEvent.CardsDrafted(round, step, visible));
    }

    private void revealThrowCards(int round) {
        Map<Integer, Card> throwCards = new LinkedHashMap<>();
        for (PlayerSeat seat : seats) {
            throwCards.put(seat.state().id(), seat.state().throwCard());
        }
        events.publish(new GameEvent.ThrowCardsRevealed(round, throwCards));
    }

    /** Requirement 10: every rule, then the optional choice, then the game-wide bonuses. */
    private void score(int round) {
        List<PlayerState> players = seats.stream().map(PlayerSeat::state).toList();
        RoundContext context = new RoundContext(round, players);
        Map<PlayerState, Map<String, Integer>> points = new LinkedHashMap<>();
        Map<PlayerState, Set<Region>> regionsBefore = new LinkedHashMap<>();

        for (PlayerSeat seat : seats) {
            PlayerState player = seat.state();
            regionsBefore.put(player, new LinkedHashSet<>(player.completedRegions()));
            Map<String, Integer> playerPoints = new LinkedHashMap<>();
            for (ScoringRule rule : edition.scoringRules()) {
                playerPoints.put(rule.category(), rule.score(player, context));
            }
            for (ChoiceScoringRule rule : edition.choiceRules()) {
                playerPoints.put(rule.category(), scoreChoice(seat, rule, context));
            }
            points.put(player, playerPoints);
        }

        for (BonusRule rule : edition.bonusRules()) {
            Map<PlayerState, Integer> awarded = rule.award(players, bonusTracker);
            for (PlayerState player : players) {
                points.get(player).put(rule.category(), awarded.getOrDefault(player, 0));
            }
        }

        List<PlayerRoundScore> scores = new ArrayList<>();
        for (PlayerState player : players) {
            points.get(player).forEach((category, value) -> player.scoreSheet().record(round, category, value));
            List<String> newRegions = player.completedRegions().stream()
                    .filter(region -> !regionsBefore.get(player).contains(region))
                    .map(Region::name)
                    .toList();
            scores.add(new PlayerRoundScore(player.id(), player.draft(), points.get(player), newRegions));
            player.recordVisitedSites(); // after scoring, so this round's sites counted as new
        }
        events.publish(new GameEvent.RoundScored(round, scores));
    }

    /** Requirement 10e: ask the player, validate the answer and mark the choice as used. */
    private int scoreChoice(PlayerSeat seat, ChoiceScoringRule rule, RoundContext context) {
        List<ScoreOption> options = rule.options(seat.state(), context);
        if (options.isEmpty()) {
            return 0;
        }
        Optional<ScoreOption> chosen = seat.controller().chooseScoreOption(options);
        if (chosen == null || chosen.isEmpty()) {
            return 0;
        }
        if (!options.contains(chosen.get())) {
            throw new IllegalStateException(seat.state() + " chose " + chosen.get() + ", which was not offered.");
        }
        seat.state().markChoiceUsed(chosen.get().symbol());
        return chosen.get().points();
    }
}
