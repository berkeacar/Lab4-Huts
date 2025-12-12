package mountainhuts;

import java.util.Collection;
import java.util.Map;
import java.util.List;
import java.util.Optional;

public class Program {

	public static void main(String[] args) {
		
		// 1. Veriyi CSV dosyasından yükle
		Region myReg = Region.fromFile("Piemonte", "data/mountain_huts.csv");
		
		// 2. Yükseklik aralıklarını belirle
		myReg.setAltitudeRanges("0-1000", "1001-2000", "2001-3000");

		// 3. Temel bilgileri yazdır
		System.out.println("Region Name: " + myReg.getName());
		
		Collection<Municipality> muns = myReg.getMunicipalities();
		System.out.println("Total Municipalities: " + muns.size());

		Collection<MountainHut> huts = myReg.getMountainHuts();
		System.out.println("Total Huts: " + huts.size());

		// 4. Sorguları Test Et
		// (Hata veriyorsa Region.java'daki metot isimleri ile buradakiler uyuşmuyor demektir
		// ama şu anki kodlarda hepsi birebir aynı.)
		
		Map<String, Long> res1 = myReg.countMunicipalitiesPerProvince();
		System.out.println("Per Province: " + res1);

		Map<String, Long> res2 = myReg.countMountainHutsPerAltitudeRange();
		System.out.println("Per Altitude: " + res2);
	}
}