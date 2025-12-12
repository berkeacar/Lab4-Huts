package mountainhuts;

public class Municipality {
	
	private String nameOfMun;
	private String nameOfProv;
	private Integer altMeters;

	public Municipality(String name, String province, Integer altitude) {
		this.nameOfMun = name;
		this.nameOfProv = province;
		this.altMeters = altitude;
	}

	public String getName() {
		return nameOfMun;
	}

	public String getProvince() {
		return nameOfProv;
	}

	public Integer getAltitude() {
		return altMeters;
	}
}