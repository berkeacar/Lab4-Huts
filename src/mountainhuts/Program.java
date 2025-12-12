package mountainhuts;

import java.util.Collection;
import java.util.Map;

public class Program {

	public static void main(String[] args) {
		
		Region reg = Region.fromFile("Piemonte", "data/mountain_huts.csv");
		
		reg.setAltitudeRanges("0-1000", "1001-2000", "2001-3000");

		System.out.println("Region: " + reg.getName());
		
		Collection<Municipality> allMuns = reg.getMunicipalities();
		System.out.println("Total muns: " + allMuns.size());

		Collection<MountainHut> allHuts = reg.getMountainHuts();
		System.out.println("Total huts: " + allHuts.size());

		Map<String, Long> testQuery = reg.countMunicipalitiesPerProvince();
		System.out.println("Result: " + testQuery);
	}
}