package mountainhuts;

import java.util.Optional;

public class MountainHut {
	
	private String hutName;
	private Integer hutAlt;
	private String category;
	private Integer beds;
	private Municipality location;

	public MountainHut(String name, Integer altitude, String category, Integer bedsNumber, Municipality municipality) {
		this.hutName = name;
		this.hutAlt = altitude;
		this.category = category;
		this.beds = bedsNumber;
		this.location = municipality;
	}

	public String getName() {
		return hutName;
	}

	public Optional<Integer> getAltitude() {
		return Optional.ofNullable(hutAlt);
	}

	public String getCategory() {
		return category;
	}

	public Integer getBedsNumber() {
		return beds;
	}

	public Municipality getMunicipality() {
		return location;
	}
}