package io.github.isaluki.splitty.packcompat.controller;

/** Turns a held stick into single steps: one at once, a pause, then a steady repeat that is faster the further it's pushed. */
final class StepRepeater {
	private static final float PRESS = 0.35F;
	private static final float RELEASE = 0.2F;
	private static final long INITIAL_DELAY_MS = 500;
	private static final long SLOWEST_REPEAT_MS = 700;
	private static final long FASTEST_REPEAT_MS = 300;

	private int direction;
	private long nextStep;
	private boolean repeating;

	/** Returns -1, 0 or 1. */
	int step(float amount, long now) {
		float size = Math.abs(amount);
		int newDirection = size < (direction == 0 ? PRESS : RELEASE) ? 0 : amount > 0 ? 1 : -1;
		if (newDirection != direction) {
			direction = newDirection;
			repeating = false;
			nextStep = now + INITIAL_DELAY_MS;
			return direction;
		}
		if (direction == 0 || now < nextStep) {
			return 0;
		}
		repeating = true;
		float push = Math.clamp((size - PRESS) / (1 - PRESS), 0, 1);
		nextStep = now + (long) (SLOWEST_REPEAT_MS + (FASTEST_REPEAT_MS - SLOWEST_REPEAT_MS) * push);
		return direction;
	}

	/** Whether the last step came from holding the stick rather than from a new push. */
	boolean isRepeating() {
		return repeating;
	}
}
