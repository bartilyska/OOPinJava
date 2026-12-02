import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ZolwTest {

	@Test
	void odbijaAtakSlabszyNiz5() {
		Zolw zolw = new Zolw(0, 0, null);
		Organizm atakujacy = new Owca(1, 0, null);
		atakujacy.setSila(4);
		assertTrue(zolw.czyOdbilAtak(atakujacy));
		atakujacy.setSila(0);
		assertTrue(zolw.czyOdbilAtak(atakujacy));
	}

	@Test
	void nieOdbijaAtakuOSileCoNajmniej5() {
		Zolw zolw = new Zolw(0, 0, null);
		Organizm atakujacy = new Owca(1, 0, null);
		atakujacy.setSila(5);
		assertFalse(zolw.czyOdbilAtak(atakujacy));
		atakujacy.setSila(9);
		assertFalse(zolw.czyOdbilAtak(atakujacy));
	}

	@Test
	void maZdolnoscOdbijaniaAtaku() {
		assertTrue(new Zolw(0, 0, null) instanceof OdbijaAtak);
	}

	@Test
	void ruszaSieRzadkoIOdNajwyzejJednoPole() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		int stal = 0, ruszyl = 0;
		for (int i = 0; i < 300; i++) {
			Zolw zolw = new Zolw(5, 5, swiat);
			zolw.wiek = 1;

			zolw.akcja();

			int krok = Math.abs(zolw.getPolozenie_x() - 5) + Math.abs(zolw.getPolozenie_y() - 5);
			assertTrue(krok == 0 || krok == 1, "krok 0 lub 1, a jest " + krok);
			assertEquals(2, zolw.getWiek());
			if (krok == 0) stal++; else ruszyl++;
		}
		assertTrue(ruszyl > 0, "zolw powinien czasem sie ruszyc");
		assertTrue(stal > ruszyl, "zolw powinien czesciej stac niz sie ruszac (stal=" + stal + ", ruszyl=" + ruszyl + ")");
	}
}
