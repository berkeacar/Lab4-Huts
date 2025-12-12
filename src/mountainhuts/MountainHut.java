package mountainhuts;

import java.util.Optional;

public class MountainHut {
	
	private String hName;
	private Integer hAlt;
	private String cat;
	private Integer numBeds;
	private Municipality mun;

	public MountainHut(String name, Integer altitude, String category, Integer bedsNumber, Municipality municipality) {
		this.hName = name;
		this.hAlt = altitude;
		this.cat = category;
		this.numBeds = bedsNumber;
		this.mun = municipality;
	}

	public String getName() {
		return hName;
	}

	public Optional<Integer> getAltitude() {
		return Optional.ofNullable(hAlt);
	}

	public String getCategory() {
		return cat;
	}

	public Integer getBedsNumber() {
		return numBeds;
	}

	public Municipality getMunicipality() {
		return mun;
	}
}