package alabaster.crabbersdelight.item;

/** Works from the lure slot of a tackle box, see {@link alabaster.crabbersdelight.fishing.FishingEvents}. */
public class LureItem extends TooltipItem {
	private final Effect effect;

	public LureItem(Properties properties, Effect effect, String tooltip) {
		super(properties, tooltip);
		this.effect = effect;
	}

	public Effect getEffect() {
		return effect;
	}

	public enum Effect {
		BARBED, DOUBLE, MAGNETIC, AUTOMATIC, STORM
	}
}
