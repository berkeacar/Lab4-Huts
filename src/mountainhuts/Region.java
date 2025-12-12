package mountainhuts;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import static java.util.stream.Collectors.*;

public class Region {

	private String regName;
	private List<String> altRanges;
	private Map<String, Municipality> munRepo;
	private Map<String, MountainHut> hutRepo;

	public Region(String name) {
		this.regName = name;
		this.altRanges = new ArrayList<>();
		this.munRepo = new HashMap<>();
		this.hutRepo = new HashMap<>();
	}

	public String getName() {
		return regName;
	}

	public void setAltitudeRanges(String... ranges) {
		this.altRanges = new ArrayList<>();
		for(String r : ranges) {
			this.altRanges.add(r);
		}
	}

	public String getAltitudeRange(Integer altitude) {
		if(altitude == null) return "0-INF";

		for(String rangeStr : altRanges) {
			String[] tokens = rangeStr.split("-");
			int low = Integer.parseInt(tokens[0]);
			int high = Integer.parseInt(tokens[1]);
			
			if(altitude >= low && altitude <= high) {
				return rangeStr;
			}
		}
		return "0-INF";
	}

	public Collection<Municipality> getMunicipalities() {
		return munRepo.values();
	}

	public Collection<MountainHut> getMountainHuts() {
		return hutRepo.values();
	}

	public Municipality createOrGetMunicipality(String name, String province, Integer altitude) {
		if(munRepo.containsKey(name)) {
			return munRepo.get(name);
		}
		Municipality m = new Municipality(name, province, altitude);
		munRepo.put(name, m);
		return m;
	}

	public MountainHut createOrGetMountainHut(String name, String category, Integer bedsNumber,
			Municipality municipality) {
		return createOrGetMountainHut(name, null, category, bedsNumber, municipality);
	}

	public MountainHut createOrGetMountainHut(String name, Integer altitude, String category, Integer bedsNumber,
			Municipality municipality) {
		if(hutRepo.containsKey(name)) {
			return hutRepo.get(name);
		}
		MountainHut h = new MountainHut(name, altitude, category, bedsNumber, municipality);
		hutRepo.put(name, h);
		return h;
	}

	public static Region fromFile(String name, String file) {
		Region r = new Region(name);
		List<String> rawLines = readData(file);
		
		// Header kontrolü
		int lineNum = 0;
		for(String line : rawLines) {
			lineNum++;
			if(lineNum == 1) continue; // Başlığı atla
			
			String[] cols = line.split(";");
			
			// Güvenli parsing
			String prov = cols[0];
			String munName = cols[1];
			Integer munAlt = Integer.parseInt(cols[2]);
			
			Municipality mun = r.createOrGetMunicipality(munName, prov, munAlt);
			
			String hutName = cols[3];
			String hutAltStr = cols[4];
			String cat = cols[5];
			Integer beds = Integer.parseInt(cols[6]);
			
			Integer hutAlt = null;
			if(hutAltStr != null && !hutAltStr.isEmpty()) {
				hutAlt = Integer.parseInt(hutAltStr);
			}
			
			r.createOrGetMountainHut(hutName, hutAlt, cat, beds, mun);
		}
		return r;
	}

	public static List<String> readData(String file) {
		try (BufferedReader br = new BufferedReader(new FileReader(file))) {
			return br.lines().collect(toList());
		} catch (IOException e) {
			return new ArrayList<>();
		}
	}

	// --- QUERY METOTLARI (Stream API) ---

	public Map<String, Long> countMunicipalitiesPerProvince() {
		return munRepo.values().stream()
			.collect(groupingBy(m -> m.getProvince(), counting()));
	}

	public Map<String, Map<String, Long>> countMountainHutsPerMunicipalityPerProvince() {
		return hutRepo.values().stream()
			.collect(groupingBy(
				h -> h.getMunicipality().getProvince(),
				groupingBy(
					h -> h.getMunicipality().getName(),
					counting()
				)
			));
	}

	public Map<String, Long> countMountainHutsPerAltitudeRange() {
		return hutRepo.values().stream()
			.collect(groupingBy(
				h -> {
					// Yükseklik yoksa belediyeninkini al
					Integer val = h.getAltitude().orElse(h.getMunicipality().getAltitude());
					return getAltitudeRange(val);
				},
				counting()
			));
	}

	public Map<String, Integer> totalBedsNumberPerProvince() {
		return hutRepo.values().stream()
			.collect(groupingBy(
				h -> h.getMunicipality().getProvince(),
				summingInt(h -> h.getBedsNumber())
			));
	}

	public Map<String, Optional<Integer>> maximumBedsNumberPerAltitudeRange() {
		return hutRepo.values().stream()
			.collect(groupingBy(
				h -> {
					Integer val = h.getAltitude().orElse(h.getMunicipality().getAltitude());
					return getAltitudeRange(val);
				},
				mapping(h -> h.getBedsNumber(), maxBy(Comparator.naturalOrder()))
			));
	}

	public Map<Long, List<String>> municipalityNamesPerCountOfMountainHuts() {
		// 1. Önce her belediyedeki kulübe sayısını bul
		Map<String, Long> countPerMun = hutRepo.values().stream()
			.collect(groupingBy(
				h -> h.getMunicipality().getName(),
				counting()
			));
		
		// 2. Map'i ters çevir (Sayı -> İsim Listesi) ve isimleri sırala
		return countPerMun.entrySet().stream()
			.collect(groupingBy(
				entry -> entry.getValue(),
				TreeMap::new, // Sıralı map (opsiyonel ama iyi durur)
				mapping(
					entry -> entry.getKey(),
					collectingAndThen(toList(), list -> {
						Collections.sort(list);
						return list;
					})
				)
			));
	}
}