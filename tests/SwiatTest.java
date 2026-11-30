import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Logika klasy Swiat bez GUI: plansza, coStoi, kolejnosc i przebieg tury, usuwanie martwych, logi, stan czlowieka. */
class SwiatTest {

	@Test
	void nowaPlanszaJestPusta() {
		Swiat swiat = SwiatBezOkna.utworz(4, 3);
		assertEquals(4, swiat.getRozmiar_x());
		assertEquals(3, swiat.getRozmiar_y());
		for (int y = 0; y < 3; y++)
			for (int x = 0; x < 4; x++)
				assertNull(swiat.coStoi(x, y));
	}

	@Test
	void ustawIUsunOznaczenieZmieniaPlansze() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		swiat.ustawOznaczenie(2, 3, 'W');
		assertEquals('W', SwiatBezOkna.znak(swiat, 2, 3));
		swiat.usunOznaczenie(2, 3);
		assertEquals('.', SwiatBezOkna.znak(swiat, 2, 3));
	}

	@Test
	void coStoiZwracaZywyOrganizmZPola() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		Owca owca = SwiatBezOkna.postaw(swiat, new Owca(1, 2, swiat), 0);
		assertSame(owca, swiat.coStoi(1, 2));
		assertNull(swiat.coStoi(2, 1));
	}

	@Test
	void coStoiPomijaMartwyOrganizm() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		Owca owca = SwiatBezOkna.postaw(swiat, new Owca(1, 2, swiat), 0);
		swiat.usunOrganizm(owca);
		assertFalse(owca.getZyje(), "usunOrganizm tylko oznacza organizm jako martwy");
		assertNull(swiat.coStoi(1, 2));
	}

	@Test
	void coStoiPatrzyNajpierwNaPlansze() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		Owca owca = new Owca(1, 2, swiat);
		swiat.dodajOrganizm(owca); // na liscie, ale bez oznaczenia na planszy
		assertNull(swiat.coStoi(1, 2));
	}

	@Test
	void aktualizujPlanszeOdtwarzaZnakiZListyOrganizmow() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		swiat.dodajOrganizm(new Wilk(0, 0, swiat));
		swiat.dodajOrganizm(new Trawa(4, 4, swiat));
		swiat.ustawOznaczenie(2, 2, 'X'); // smiec, ktory ma zniknac

		swiat.aktualizujPlansze();

		assertEquals('W', SwiatBezOkna.znak(swiat, 0, 0));
		assertEquals('T', SwiatBezOkna.znak(swiat, 4, 4));
		assertEquals('.', SwiatBezOkna.znak(swiat, 2, 2));
	}

	@Test
	void porzadekWiekszaInicjatywaPierwsza() {
		Wilk wilk = new Wilk(0, 0, null); // inicjatywa 5
		Owca owca = new Owca(1, 0, null); // inicjatywa 4
		assertTrue(Swiat.PORZADEK.compare(wilk, owca) < 0);
		assertTrue(Swiat.PORZADEK.compare(owca, wilk) > 0);
	}

	@Test
	void porzadekPrzyRownejInicjatywieStarszyPierwszy() {
		Owca stara = new Owca(0, 0, null);
		stara.wiek = 5;
		Owca mloda = new Owca(1, 0, null);
		mloda.wiek = 2;
		assertTrue(Swiat.PORZADEK.compare(stara, mloda) < 0);
		assertTrue(Swiat.PORZADEK.compare(mloda, stara) > 0);
		assertEquals(0, Swiat.PORZADEK.compare(new Owca(0, 0, null), new Owca(1, 1, null)));
	}

	@Test
	void wykonajTureSortujeOrganizmyWedlugInicjatywy() {
		Swiat swiat = SwiatBezOkna.utworz(10, 10);
		SwiatBezOkna.postaw(swiat, new Zolw(1, 1, swiat), 0);  // inicjatywa 1
		SwiatBezOkna.postaw(swiat, new Lis(3, 3, swiat), 0);   // 7
		SwiatBezOkna.postaw(swiat, new Owca(5, 5, swiat), 0);  // 4
		SwiatBezOkna.postaw(swiat, new Wilk(7, 7, swiat), 0);  // 5

		swiat.wykonajTure();

		List<Organizm> kolejnosc = SwiatBezOkna.organizmy(swiat);
		assertEquals("Lis", kolejnosc.get(0).getNazwa());
		assertEquals("Wilk", kolejnosc.get(1).getNazwa());
		assertEquals("Owca", kolejnosc.get(2).getNazwa());
		assertEquals("Zolw", kolejnosc.get(3).getNazwa());
	}

	@Test
	void wykonajTureStarzejeWszystkieOrganizmy() {
		Swiat swiat = SwiatBezOkna.utworz(10, 10);
		Wilk wilk = SwiatBezOkna.postaw(swiat, new Wilk(2, 2, swiat), 0);
		Trawa trawa = SwiatBezOkna.postaw(swiat, new Trawa(7, 7, swiat), 0);

		swiat.wykonajTure();

		assertEquals(1, wilk.getWiek());
		assertEquals(1, trawa.getWiek());
	}

	@Test
	void wykonajTureUsuwaMartweZListy() {
		Swiat swiat = SwiatBezOkna.utworz(10, 10);
		BarszczSosnowskiego barszcz = SwiatBezOkna.postaw(swiat, new BarszczSosnowskiego(5, 5, swiat), 1);
		barszcz.szansa_zasiania = 0;
		Owca owca = SwiatBezOkna.postaw(swiat, new Owca(6, 5, swiat), 0);

		swiat.wykonajTure();

		assertFalse(owca.getZyje());
		assertEquals(List.of(barszcz), SwiatBezOkna.organizmy(swiat));
		assertEquals('.', SwiatBezOkna.znak(swiat, 6, 5));
	}

	@Test
	void organizmZabityWczesniejWTurzeNieWykonujeAkcji() {
		Swiat swiat = SwiatBezOkna.utworz(10, 10);
		Lis lis = SwiatBezOkna.postaw(swiat, new Lis(0, 0, swiat), 1);       // inicjatywa 7: rusza pierwszy
		Trawa trawa = SwiatBezOkna.postaw(swiat, new Trawa(1, 0, swiat), 1); // inicjatywa 0
		trawa.szansa_zasiania = 100;                                         // gdyby zyla, na pewno by sie rozsiala
		SwiatBezOkna.postaw(swiat, new Wilk(0, 1, swiat), 1);                // lis omija silniejszego wilka

		swiat.wykonajTure();

		assertFalse(trawa.getZyje());
		assertEquals(1, lis.getPolozenie_x());
		long trawy = SwiatBezOkna.organizmy(swiat).stream().filter(o -> o instanceof Trawa).count();
		assertEquals(0, trawy, "martwa trawa nie mogla sie rozsiac");
	}

	@Test
	void dodajLogZapamietujeKomunikatyWKolejnosci() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		swiat.dodajLog("pierwszy");
		swiat.dodajLog("drugi");
		assertEquals(List.of("pierwszy", "drugi"), SwiatBezOkna.logi(swiat));
	}

	@Test
	void stanCzlowiekaKierunekICooldown() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		swiat.setKierunekCzlowieka("gora");
		swiat.setCooldownMoc(7);
		assertEquals("gora", swiat.getKierunekCzlowieka());
		assertEquals(7, swiat.getCooldownMoc());
	}
}
