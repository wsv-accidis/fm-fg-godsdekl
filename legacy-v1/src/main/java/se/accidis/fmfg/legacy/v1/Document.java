package se.accidis.fmfg.legacy.v1;

import org.joda.time.DateTime;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Resurrected v1.7 Document model focused on JSON serialization and value calculation.
 */
public final class Document {
	private final List<DocumentRow> mRows = new ArrayList<>();
	private String mAuthor;
	private boolean mHasUnsavedChanges;
	private UUID mId;
	private Boolean mIsProtectedTransport;
	private String mName;
	private String mRecipient;
	private String mSender;
	private DateTime mTimestamp;
	private String mVehicleReg;
	private String mVehicleType;

	public Document() {
		this(UUID.randomUUID());
	}

	public Document(UUID id) {
		mId = id;
	}

	public static Document fromJson(JSONObject json) throws JSONException {
		UUID id = UUID.fromString(json.getString(Keys.ID));
		Document document = new Document(id);
		document.mAuthor = JSONUtils.getStringOrNull(json, Keys.AUTHOR);
		document.mHasUnsavedChanges = json.optBoolean(Keys.UNSAVED_CHANGES);
		document.mIsProtectedTransport = JSONUtils.optBooleanOrNull(json, Keys.PROTECTED_TRANSPORT);
		document.mName = JSONUtils.getStringOrNull(json, Keys.NAME);
		document.mRecipient = JSONUtils.getStringOrNull(json, Keys.RECIPIENT);
		document.mSender = JSONUtils.getStringOrNull(json, Keys.SENDER);
		document.mTimestamp = JSONUtils.getDateTimeOrNull(json, Keys.TIMESTAMP);
		document.mVehicleReg = json.optString(Keys.VEHICLE_REG);
		document.mVehicleType = json.optString(Keys.VEHICLE_TYPE);

		JSONArray rowsArray = json.getJSONArray(Keys.ROWS);
		for (int i = 0; i < rowsArray.length(); i++) {
			DocumentRow row = DocumentRow.fromJson(rowsArray.getJSONObject(i));
			document.mRows.add(row);
		}

		return document;
	}

	public void addOrUpdateRow(DocumentRow row) {
		DocumentRow existing = getRowByMaterial(row.getMaterial());
		if (null != existing) {
			row.copyTo(existing);
		} else {
			mRows.add(row);
		}
	}

	public String getAuthor() {
		return mAuthor;
	}

	public void setAuthor(String author) {
		mAuthor = author;
	}

	public BigDecimal getCalculatedTotalValue() {
		BigDecimal result = BigDecimal.ZERO;
		for (DocumentRow row : mRows) {
			result = result.add(row.getCalculatedValue());
		}
		return result;
	}

	public BigDecimal getCalculatedValueByTpKat(int tpKat) {
		BigDecimal result = BigDecimal.ZERO;
		for (DocumentRow row : mRows) {
			if (tpKat == row.getMaterial().getTpKat()) {
				result = result.add(row.getCalculatedValue());
			}
		}
		return result;
	}

	public UUID getId() {
		return mId;
	}

	public String getName() {
		return mName;
	}

	public void setName(String name) {
		mName = name;
	}

	public String getRecipient() {
		return mRecipient;
	}

	public void setRecipient(String recipient) {
		mRecipient = recipient;
	}

	public DocumentRow getRowByMaterial(Material material) {
		for (DocumentRow row : mRows) {
			if (row.getMaterial().equals(material)) {
				return row;
			}
		}
		return null;
	}

	public List<DocumentRow> getRows() {
		return Collections.unmodifiableList(mRows);
	}

	public String getSender() {
		return mSender;
	}

	public void setSender(String sender) {
		mSender = sender;
	}

	public DateTime getTimestamp() {
		return mTimestamp;
	}

	public void setTimestamp(DateTime timestamp) {
		mTimestamp = timestamp;
	}

	public BigDecimal getTotalNEMkg() {
		BigDecimal totalNEM = BigDecimal.ZERO;
		for (DocumentRow row : mRows) {
			if (row.hasNEM()) {
				totalNEM = totalNEM.add(row.getNEMkg());
			}
		}
		return totalNEM;
	}

	public String getVehicleReg() {
		return mVehicleReg;
	}

	public void setVehicleReg(String vehicleReg) {
		mVehicleReg = vehicleReg;
	}

	public String getVehicleType() {
		return mVehicleType;
	}

	public void setVehicleType(String vehicleType) {
		mVehicleType = vehicleType;
	}

	public boolean hasUnsavedChanges() {
		return mHasUnsavedChanges;
	}

	public void setHasUnsavedChanges(boolean value) {
		mHasUnsavedChanges = value;
	}

	public boolean isProtectedTransport() {
		return (null != mIsProtectedTransport && mIsProtectedTransport);
	}

	public Boolean getProtectedTransportRaw() {
		return mIsProtectedTransport;
	}

	public void setIsProtectedTransport(Boolean isProtectedTransport) {
		mIsProtectedTransport = isProtectedTransport;
	}

	public JSONObject toJson() throws JSONException {
		JSONArray rowsArray = new JSONArray();
		for (DocumentRow row : mRows) {
			rowsArray.put(row.toJson());
		}

		JSONObject json = new JSONObject();
		json.put(Keys.ID, mId.toString());
		JSONUtils.putDateTime(json, Keys.TIMESTAMP, mTimestamp);
		json.put(Keys.NAME, mName);
		json.put(Keys.SENDER, mSender);
		json.put(Keys.RECIPIENT, mRecipient);
		json.put(Keys.AUTHOR, mAuthor);
		JSONUtils.putIfTrue(json, Keys.UNSAVED_CHANGES, mHasUnsavedChanges);
		JSONUtils.putBooleanOrNull(json, Keys.PROTECTED_TRANSPORT, mIsProtectedTransport);
		JSONUtils.putIfNotEmpty(json, Keys.VEHICLE_REG, mVehicleReg);
		JSONUtils.putIfNotEmpty(json, Keys.VEHICLE_TYPE, mVehicleType);
		json.put(Keys.ROWS, rowsArray);
		return json;
	}

	public static class Keys {
		public static final String AUTHOR = "Author";
		public static final String ID = "Id";
		public static final String NAME = "Name";
		public static final String PROTECTED_TRANSPORT = "ProtectedTransport";
		public static final String RECIPIENT = "Recipient";
		public static final String ROWS = "Rows";
		public static final String SENDER = "Sender";
		public static final String TIMESTAMP = "Timestamp";
		public static final String UNSAVED_CHANGES = "UnsavedChanges";
		public static final String VEHICLE_REG = "VehicleReg";
		public static final String VEHICLE_TYPE = "VehicleType";

		private Keys() {
		}
	}
}
