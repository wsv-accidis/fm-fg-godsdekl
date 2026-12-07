package se.accidis.fmfg.legacy.v1;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Resurrected v1.7 Material model focused on JSON serialization and value calculation.
 */
public final class Material {
	public static final int TPKAT_MAX = 3;
	public static final int TPKAT_MIN = 1;
	public static final int TPKAT_NONE = 0;

	private static final String UUID_PREFIX = "Uuid_";
	private static long sUuidCounter = 0;

	private final String mFben;
	private final String mFbet;
	private final String mFrpGrp;
	private final boolean mIsCustom;
	private final List<String> mKlassKod;
	private final boolean mMiljo;
	private final int mNEMmg;
	private final String mNamn;
	private final int mTpKat;
	private final String mTunnelkod;
	private final String mUNnr;
	private final String mUuid;

	public static Material create(
		String fbet,
		String fben,
		String unNr,
		String namn,
		List<String> klassKod,
		int NEMmg,
		int tpKat,
		String frpGrp,
		String tunnelKod,
		boolean miljo
	) {
		return new Material(
			fbet, fben, unNr, namn,
			klassKod != null ? new ArrayList<>(klassKod) : Collections.emptyList(),
			NEMmg, tpKat, frpGrp, tunnelKod, miljo, false, null
		);
	}

	public static Material createCustom(String namn, List<String> klassKod, String uuid) {
		return new Material(
			"", "", "", namn,
			klassKod != null ? new ArrayList<>(klassKod) : Collections.emptyList(),
			0, TPKAT_NONE, "", "", false, true, uuid
		);
	}

	private Material(
		String fbet,
		String fben,
		String unNr,
		String namn,
		List<String> klassKod,
		int NEMmg,
		int tpKat,
		String frpGrp,
		String tunnelKod,
		boolean miljo,
		boolean isCustom,
		String uuid
	) {
		mFbet = fbet;
		mFben = fben;
		mUNnr = unNr;
		mNamn = namn;
		mKlassKod = Collections.unmodifiableList(klassKod);
		mNEMmg = NEMmg;
		mTpKat = tpKat;
		mFrpGrp = frpGrp;
		mTunnelkod = tunnelKod;
		mMiljo = miljo;
		mIsCustom = isCustom;

		if (!isCustom && uuid != null && !uuid.isEmpty()) {
			throw new IllegalArgumentException("Non-custom material may not have custom UUID.");
		}
		mUuid = (uuid != null && !uuid.isEmpty() && isCustom) ? uuid : createUuid();
	}

	public static Material fromJSON(JSONObject json) throws JSONException {
		final String fbet = JSONUtils.getStringOrNull(json, Keys.FBET);
		final String fben = JSONUtils.getStringOrNull(json, Keys.FBEN);
		final String unNr = JSONUtils.getStringOrNull(json, Keys.UNNR);
		final String namn = json.getString(Keys.NAMN);
		final int NEMmg = json.optInt(Keys.NEMMG);
		final int tpKat = json.getInt(Keys.TPKAT);
		final String frpGrp = JSONUtils.getStringOrNull(json, Keys.FRPGRP);
		final String tunnelkod = JSONUtils.getStringOrNull(json, Keys.TUNNELKOD);
		final boolean miljo = json.optBoolean(Keys.MILJO);
		final boolean isCustom = json.optBoolean(Keys.IS_CUSTOM);

		final JSONArray klassKodJson = json.optJSONArray(Keys.KLASSKOD);
		final List<String> klassKod = new ArrayList<>((null == klassKodJson) ? 0 : klassKodJson.length());
		if (null != klassKodJson) {
			for (int i = 0; i < klassKodJson.length(); i++) {
				klassKod.add(klassKodJson.getString(i));
			}
		}

		return new Material(fbet, fben, unNr, namn, klassKod, NEMmg, tpKat, frpGrp, tunnelkod, miljo, isCustom, null);
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Material)) {
			return false;
		}
		final Material other = (Material) o;
		return Objects.equals(mUuid, other.mUuid);
	}

	public String getFben() {
		return mFben;
	}

	public String getFbet() {
		return mFbet;
	}

	public String getFrpGrp() {
		return mFrpGrp;
	}

	public List<String> getKlassKod() {
		return mKlassKod;
	}

	public boolean getMiljo() {
		return mMiljo;
	}

	public BigDecimal getNEMkg() {
		final BigDecimal value = new BigDecimal(mNEMmg);
		return value.divide(new BigDecimal(1000000), 6, RoundingMode.FLOOR);
	}

	public int getNEMmg() {
		return mNEMmg;
	}

	public String getNamn() {
		return mNamn;
	}

	public int getTpKat() {
		return mTpKat;
	}

	public String getTunnelkod() {
		return mTunnelkod;
	}

	public String getUNnr() {
		return mUNnr;
	}

	public String getUuid() {
		return mUuid;
	}

	public boolean hasNEM() {
		return (0 != mNEMmg);
	}

	public boolean isCustom() {
		return mIsCustom;
	}

	@Override
	public int hashCode() {
		return mUuid.hashCode();
	}

	public JSONObject toJson() throws JSONException {
		final JSONObject json = new JSONObject();
		json.put(Keys.FBET, mFbet);
		json.put(Keys.FBEN, mFben);
		json.put(Keys.UNNR, mUNnr);
		json.put(Keys.NAMN, mNamn);
		json.put(Keys.KLASSKOD, new JSONArray(mKlassKod));
		json.put(Keys.NEMMG, mNEMmg);
		json.put(Keys.TPKAT, mTpKat);
		json.put(Keys.FRPGRP, mFrpGrp);
		json.put(Keys.TUNNELKOD, mTunnelkod);
		json.put(Keys.MILJO, mMiljo);
		json.put(Keys.IS_CUSTOM, mIsCustom);
		// UUID is not persisted
		return json;
	}

	private String createUuid() {
		if (mIsCustom) {
			return UUID_PREFIX + (++sUuidCounter);
		} else {
			return mNamn + "/" + mFbet + "/" + mFben;
		}
	}

	public static class Keys {
		public static final String FBEN = "Fben";
		public static final String FBET = "Fbet";
		public static final String FRPGRP = "FrpGrp";
		public static final String KLASSKOD = "KlassKod";
		public static final String IS_CUSTOM = "IsCustom";
		public static final String MILJO = "Miljo";
		public static final String NAMN = "Namn";
		public static final String NEMMG = "NEMmg";
		public static final String TPKAT = "TpKat";
		public static final String TUNNELKOD = "TunnelKod";
		public static final String UNNR = "UNnr";
		public static final String UUID = "Uuid";

		private Keys() {
		}
	}
}
