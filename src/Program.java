package mountainhuts;

import java.util.*;

public class Program {

	public static void main(String[] args) {
		
		Region myReg = Region.fromFile("Piemonte", "data/mountain_huts.csv");
		
		myReg.setAltitudeRanges("0-1000", "1001-2000", "2001-3000");

		System.out.println("Muns: " + myReg.getMunicipalities().size());
		System.out.println("Huts: " + myReg.getMountainHuts().size());

		// Quick check
		System.out.println(myReg.countMunicipalitiesPerProvince());
		System.out.println(myReg.totalBedsNumberPerProvince());
	}
}