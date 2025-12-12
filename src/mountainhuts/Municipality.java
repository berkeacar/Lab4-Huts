package mountainhuts;

public class Municipality {
	
	private String munName;
	private String provinceName;
	private Integer altitudeVal;

	public Municipality(String name, String prov, Integer alt) {
		this.munName = name;
		this.provinceName = prov;
		this.altitudeVal = alt;
	}

	public String getName() {
		return munName;
	}

	public String getProvince() {
		return provinceName;
	}

	public Integer getAltitude() {
		return altitudeVal;
	}
}