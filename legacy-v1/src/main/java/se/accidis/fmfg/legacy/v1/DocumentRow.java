package se.accidis.fmfg.legacy.v1;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;

/**
 * Resurrected v1.7 DocumentRow model focused on JSON serialization and value calculation.
 */
public final class DocumentRow {
	private Material mMaterial;
	private BigDecimal mMultiplier;
	private BigDecimal mAmount;
	private boolean mIsVolume;
	private int mNumberOfPkgs;
	private String mTypeOfPkgs;
	private BigDecimal mWeightVolume;

	public DocumentRow(Material material) {
		mAmount = BigDecimal.ZERO;
		mMaterial = material;
		mMultiplier = new BigDecimal(ValueHelper.getMultiplierByTpKat(mMaterial.getTpKat()));
		mTypeOfPkgs = "";
		mWeightVolume = BigDecimal.ZERO;
	}

	public static DocumentRow fromJson(JSONObject json) throws JSONException {
		Material material = Material.fromJSON(json);
		DocumentRow row = new DocumentRow(material);
		row.mAmount = new BigDecimal(json.getString(Keys.AMOUNT));
		row.mIsVolume = json.getBoolean(Keys.IS_VOLUME);
		row.mNumberOfPkgs = json.getInt(Keys.NUMBER_OF_PKGS);
		row.mTypeOfPkgs = json.optString(Keys.TYPE_OF_PKGS, "");
		row.mWeightVolume = new BigDecimal(json.getString(Keys.WEIGHT_VOLUME));
		return row;
	}

	public void copyTo(DocumentRow other) {
		other.mAmount = mAmount;
		other.mIsVolume = mIsVolume;
		other.mNumberOfPkgs = mNumberOfPkgs;
		other.mTypeOfPkgs = mTypeOfPkgs;
		other.mWeightVolume = mWeightVolume;
		if (mMaterial.isCustom()) {
			other.setMaterial(mMaterial);
		}
	}

	public BigDecimal getAmount() {
		return mAmount;
	}

	public void setAmount(BigDecimal amount) {
		mAmount = amount;
	}

	public BigDecimal getCalculatedValue() {
		BigDecimal value;
		if (0 != mMaterial.getNEMmg()) {
			value = getNEMkg();
		} else {
			value = mWeightVolume;
		}
		return value.multiply(mMultiplier);
	}

	public Material getMaterial() {
		return mMaterial;
	}

	public void setMaterial(Material material) {
		mMaterial = material;
		mMultiplier = new BigDecimal(ValueHelper.getMultiplierByTpKat(mMaterial.getTpKat()));
	}

	public BigDecimal getNEMkg() {
		return mMaterial.getNEMkg().multiply(mAmount);
	}

	public int getNumberOfPackages() {
		return mNumberOfPkgs;
	}

	public void setNumberOfPackages(int numPackages) {
		mNumberOfPkgs = numPackages;
	}

	public String getTypeOfPackages() {
		return mTypeOfPkgs;
	}

	public void setTypeOfPackages(String typeOfPackages) {
		mTypeOfPkgs = typeOfPackages;
	}

	public BigDecimal getWeightVolume() {
		return mWeightVolume;
	}

	public void setWeightVolume(BigDecimal weightVolume) {
		mWeightVolume = (null != weightVolume ? weightVolume : BigDecimal.ZERO);
	}

	public boolean hasNEM() {
		return mMaterial.hasNEM();
	}

	public boolean isFreeText() {
		return mMaterial.isCustom();
	}

	public boolean isVolume() {
		return mIsVolume;
	}

	public void setIsVolume(boolean isVolume) {
		mIsVolume = isVolume;
	}

	public JSONObject toJson() throws JSONException {
		JSONObject json = mMaterial.toJson();
		json.put(Keys.AMOUNT, mAmount.toString());
		json.put(Keys.IS_VOLUME, mIsVolume);
		json.put(Keys.NUMBER_OF_PKGS, mNumberOfPkgs);
		json.put(Keys.TYPE_OF_PKGS, mTypeOfPkgs);
		json.put(Keys.WEIGHT_VOLUME, mWeightVolume.toString());
		return json;
	}

	public static class Keys {
		public static final String AMOUNT = "Amount";
		public static final String IS_VOLUME = "IsVolume";
		public static final String NUMBER_OF_PKGS = "NumberOfPkgs";
		public static final String TYPE_OF_PKGS = "TypeOfPkgs";
		public static final String WEIGHT_VOLUME = "WeightVolume";

		private Keys() {
		}
	}
}
