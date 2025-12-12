package mountainhuts;

public class Municipality {
	
	private String mName;
	private String mProv;
	private Integer mAlt;

	public Municipality(String name, String province, Integer altitude) {
		this.mName = name;
		this.mProv = province;
		this.mAlt = altitude;
	}

	public String getName() {
		return mName;
	}

	public String getProvince() {
		return mProv;
	}

	public Integer getAltitude() {
		return mAlt;
	}
}