package mountainhuts;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import static java.util.stream.Collectors.*;

public class Region {

	private String regionName;
	private List<String> rangeList;
	private Map<String, Municipality> munMap;
	private Map<String, MountainHut> hutMap;

	public Region(String name) {
		this.regionName = name;
		this.rangeList = new ArrayList<>();
		this.munMap = new HashMap<>();
		this.hutMap = new HashMap<>();
	}

	public String getName() {
		return regionName;
	}

	public void setAltitudeRanges(String... r) {
		rangeList.clear();
		for(String s : r) {
			rangeList.add(s);
		}
	}

	public String getAltitudeRange(Integer alt) {
		if(alt == null) return "0-INF";

		for(String s : rangeList) {
			String[] split = s.split("-");
			int low = Integer.parseInt(split[0]);
			int high = Integer.parseInt(split[1]);
			
			if(alt >= low && alt <= high) {
				return s;
			}
		}
		return "0-INF";
	}

	public Collection<Municipality> getMunicipalities() {
		return munMap.values();
	}

	public Collection<MountainHut> getMountainHuts() {
		return hutMap.values();
	}

	public Municipality createOrGetMunicipality(String name, String province, Integer altitude) {
		if(munMap.containsKey(name)) {
			return munMap.get(name);
		}
		Municipality newMun = new Municipality(name, province, altitude);
		munMap.put(name, newMun);
		return newMun;
	}

	public MountainHut createOrGetMountainHut(String name, String category, Integer bedsNumber,
			Municipality municipality) {
		return createOrGetMountainHut(name, null, category, bedsNumber, municipality);
	}

	public MountainHut createOrGetMountainHut(String name, Integer altitude, String category, Integer bedsNumber,
			Municipality municipality) {
		if(hutMap.containsKey(name)) {
			return hutMap.get(name);
		}
		MountainHut newHut = new MountainHut(name, altitude, category, bedsNumber, municipality);
		hutMap.put(name, newHut);
		return newHut;
	}

	public static Region fromFile(String name, String file) {
		Region reg = new Region(name);
		List<String> fileLines = readData(file);
		
		int lineCount = 0;
		for(String row : fileLines) {
			lineCount++;
			if(lineCount == 1) continue; // Skip header
			
			String[] cols = row.split(";");
			
			// Columns mapping
			String pName = cols[0];
			String mName = cols[1];
			Integer mAlt = Integer.parseInt(cols[2]);
			
			Municipality mun = reg.createOrGetMunicipality(mName, pName, mAlt);
			
			String hName = cols[3];
			String hAltTxt = cols[4];
			String cat = cols[5];
			Integer beds = Integer.parseInt(cols[6]);
			
			Integer finalAlt = null;
			if(hAltTxt != null && !hAltTxt.trim().isEmpty()) {
				finalAlt = Integer.parseInt(hAltTxt);
			}
			
			reg.createOrGetMountainHut(hName, finalAlt, cat, beds, mun);
		}
		return reg;
	}

	public static List<String> readData(String file) {
		try (BufferedReader br = new BufferedReader(new FileReader(file))) {
			return br.lines().collect(toList());
		} catch (IOException e) {
			return new ArrayList<>();
		}
	}

	// --- Query Methods with Lambdas instead of Method References ---

	public Map<String, Long> countMunicipalitiesPerProvince() {
		return munMap.values().stream()
			.collect(groupingBy(m -> m.getProvince(), counting()));
	}

	public Map<String, Map<String, Long>> countMountainHutsPerMunicipalityPerProvince() {
		return hutMap.values().stream()
			.collect(groupingBy(
				h -> h.getMunicipality().getProvince(),
				groupingBy(
					h -> h.getMunicipality().getName(),
					counting()
				)
			));
	}

	public Map<String, Long> countMountainHutsPerAltitudeRange() {
		return hutMap.values().stream()
			.collect(groupingBy(
				h -> {
					Integer val = h.getAltitude().orElse(h.getMunicipality().getAltitude());
					return getAltitudeRange(val);
				},
				counting()
			));
	}

	public Map<String, Integer> totalBedsNumberPerProvince() {
		return hutMap.values().stream()
			.collect(groupingBy(
				h -> h.getMunicipality().getProvince(),
				summingInt(h -> h.getBedsNumber())
			));
	}

	public Map<String, Optional<Integer>> maximumBedsNumberPerAltitudeRange() {
		return hutMap.values().stream()
			.collect(groupingBy(
				h -> {
					Integer val = h.getAltitude().orElse(h.getMunicipality().getAltitude());
					return getAltitudeRange(val);
				},
				mapping(h -> h.getBedsNumber(), maxBy(Comparator.naturalOrder()))
			));
	}

	public Map<Long, List<String>> municipalityNamesPerCountOfMountainHuts() {
		// 1. Calculate counts
		Map<String, Long> tempCounts = hutMap.values().stream()
			.collect(groupingBy(
				h -> h.getMunicipality().getName(),
				counting()
			));
		
		// 2. Invert map (Count -> List of Names)
		return tempCounts.entrySet().stream()
			.collect(groupingBy(
				entry -> entry.getValue(),
				TreeMap::new,
				mapping(
					entry -> entry.getKey(),
					collectingAndThen(toList(), l -> {
						Collections.sort(l);
						return l;
					})
				)
			));
	}
}