package mountainhuts;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import static java.util.stream.Collectors.*;

public class Region {
	
	private String name;
	private List<String> rangeList;
	private Map<String, Municipality> munMap;
	private Map<String, MountainHut> hutMap;

	public Region(String name) {
		this.name = name;
		this.rangeList = new ArrayList<>();
		this.munMap = new HashMap<>();
		this.hutMap = new HashMap<>();
	}

	public String getName() {
		return name;
	}

	public void setAltitudeRanges(String... ranges) {
		this.rangeList = new ArrayList<>();
		for(String r : ranges) {
			this.rangeList.add(r);
		}
	}

	public String getAltitudeRange(Integer altitude) {
		if(altitude == null) return "0-INF";

		for(String r : rangeList) {
			String[] split = r.split("-");
			int minVal = Integer.parseInt(split[0]);
			int maxVal = Integer.parseInt(split[1]);
			
			if(altitude >= minVal && altitude <= maxVal) {
				return r;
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
		Municipality newObj = new Municipality(name, province, altitude);
		munMap.put(name, newObj);
		return newObj;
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
		MountainHut newObj = new MountainHut(name, altitude, category, bedsNumber, municipality);
		hutMap.put(name, newObj);
		return newObj;
	}

	public static Region fromFile(String name, String file) {
		Region r = new Region(name);
		List<String> content = readData(file);
		
		boolean isHeader = true;
		for(String row : content) {
			if(isHeader) {
				isHeader = false;
				continue;
			}
			
			String[] cols = row.split(";");
			
			String p = cols[0];
			String m = cols[1];
			Integer altM = Integer.parseInt(cols[2]);
			
			Municipality munObj = r.createOrGetMunicipality(m, p, altM);
			
			String h = cols[3];
			String altHStr = cols[4];
			String cat = cols[5];
			Integer beds = Integer.parseInt(cols[6]);
			
			Integer altH = null;
			if(!altHStr.isEmpty()) {
				altH = Integer.parseInt(altHStr);
			}
			
			r.createOrGetMountainHut(h, altH, cat, beds, munObj);
		}
		return r;
	}

	public static List<String> readData(String file) {
		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			return reader.lines().collect(toList());
		} catch (IOException e) {
			return new ArrayList<>();
		}
	}

	public Map<String, Long> countMunicipalitiesPerProvince() {
		return munMap.values().stream()
			.collect(groupingBy(
				Municipality::getProvince, 
				counting()
			));
	}

	public Map<String, Map<String, Long>> countMountainHutsPerMunicipalityPerProvince() {
		return hutMap.values().stream()
			.collect(groupingBy(
				x -> x.getMunicipality().getProvince(),
				groupingBy(
					x -> x.getMunicipality().getName(),
					counting()
				)
			));
	}

	public Map<String, Long> countMountainHutsPerAltitudeRange() {
		return hutMap.values().stream()
			.collect(groupingBy(
				x -> getAltitudeRange(calcAltitude(x)),
				counting()
			));
	}

	public Map<String, Integer> totalBedsNumberPerProvince() {
		return hutMap.values().stream()
			.collect(groupingBy(
				x -> x.getMunicipality().getProvince(),
				summingInt(MountainHut::getBedsNumber)
			));
	}

	public Map<String, Optional<Integer>> maximumBedsNumberPerAltitudeRange() {
		return hutMap.values().stream()
			.collect(groupingBy(
				x -> getAltitudeRange(calcAltitude(x)),
				mapping(
					MountainHut::getBedsNumber,
					maxBy(Integer::compareTo)
				)
			));
	}

	public Map<Long, List<String>> municipalityNamesPerCountOfMountainHuts() {
		Map<String, Long> tempMap = hutMap.values().stream()
			.collect(groupingBy(
				x -> x.getMunicipality().getName(),
				counting()
			));
		
		return tempMap.entrySet().stream()
			.collect(groupingBy(
				Map.Entry::getValue,
				TreeMap::new,
				mapping(
					Map.Entry::getKey,
					collectingAndThen(toList(), l -> {
						Collections.sort(l);
						return l;
					})
				)
			));
	}
	
	private Integer calcAltitude(MountainHut h) {
		if(h.getAltitude().isPresent()) {
			return h.getAltitude().get();
		}
		return h.getMunicipality().getAltitude();
	}
}