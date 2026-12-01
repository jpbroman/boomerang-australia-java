/**
 * Game events (Observer pattern): what happened in the game, published by the
 * game core and received by players and user interfaces. Kept in its own package
 * so that both game and player can depend on it without a package cycle.
 */
package boomerang.event;
