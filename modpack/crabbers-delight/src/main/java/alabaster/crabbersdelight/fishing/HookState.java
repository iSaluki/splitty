package alabaster.crabbersdelight.fishing;

/** What the mod remembers about a hook. */
public interface HookState {
	/** Shows particles when the hook gets into a fishing spot. */
	void crabbersdelight$enterSpot(boolean inSpot);

	/** Whether a new bite began. */
	boolean crabbersdelight$startBite(boolean biting);
}
