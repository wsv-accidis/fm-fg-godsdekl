package se.accidis.fmfg.legacy.v1;

/**
 * Resurrected v1.7 multiplier helper for value calculations.
 */
public final class ValueHelper {
	private ValueHelper() {
	}

	public static int getMultiplierByTpKat(int tpKat) {
		switch (tpKat) {
			case 1:
				return 50;
			case 2:
				return 3;
			case 3:
				return 1;
			default:
				return 0;
		}
	}
}
