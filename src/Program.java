package mountainhuts;

import java.util.*;

public class Program {

	public static void main(String[] args) {
		
		Region myRegion = Region.fromFile("Piemonte", "data/mountain_huts.csv");
		
		myRegion.setAltitudeRanges("0-1000", "1001-2000", "2001-3000");

		System.out.println("Region: " + myRegion.getName());
		System.out.println("Mun Count: " + myRegion.getMunicipalities().size());
		System.out.println("Hut Count: " + myRegion.getMountainHuts().size());
		
		// Test queries
		System.out.println(myRegion.countMunicipalitiesPerProvince());
		System.out.println(myRegion.countMountainHutsPerAltitudeRange());
	}
}