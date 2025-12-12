package mountainhuts;

import java.util.Optional;

public class MountainHut {
	
	private String hutName;
	private Integer height;
	private String type;
	private Integer bedCount;
	private Municipality loc;

	public MountainHut(String name, Integer altitude, String category, Integer beds, Municipality mun) {
		this.hutName = name;
		this.height = altitude;
		this.type = category;
		this.bedCount = beds;
		this.loc = mun;
	}

	public String getName() {
		return hutName;
	}

	public Optional<Integer> getAltitude() {
		return Optional.ofNullable(height);
	}

	public String getCategory() {
		return type;
	}

	public Integer getBedsNumber() {
		return bedCount;
	}

	public Municipality getMunicipality() {
		return loc;
	}
}