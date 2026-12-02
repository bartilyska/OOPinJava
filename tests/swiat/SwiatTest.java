import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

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
		swiat.dodajOrganizm(owca);
		assertNull(swiat.coStoi(1, 2));
	}

	@Test
	void aktualizujPlanszeOdtwarzaZnakiZListyOrganizmow() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		swiat.dodajOrganizm(new Wilk(0, 0, swiat));
		swiat.dodajOrganizm(new Trawa(4, 4, swiat));
		swiat.ustawOznaczenie(2, 2, 'X');

		swiat.aktualizujPlansze();

		assertEquals('W', SwiatBezOkna.znak(swiat, 0, 0));
		assertEquals('T', SwiatBezOkna.znak(swiat, 4, 4));
		assertEquals('.', SwiatBezOkna.znak(swiat, 2, 2));
	}

	@Test
	void porzadekWiekszaInicjatywaPierwsza() {
		Wilk wilk = new Wilk(0, 0, null);
		Owca owca = new Owca(1, 0, null);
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
		SwiatBezOkna.postaw(swiat, new Zolw(1, 1, swiat), 0);
		SwiatBezOkna.postaw(swiat, new Lis(3, 3, swiat), 0);
		SwiatBezOkna.postaw(swiat, new Owca(5, 5, swiat), 0);
		SwiatBezOkna.postaw(swiat, new Wilk(7, 7, swiat), 0);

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
		Lis lis = SwiatBezOkna.postaw(swiat, new Lis(0, 0, swiat), 1);
		Trawa trawa = SwiatBezOkna.postaw(swiat, new Trawa(1, 0, swiat), 1);
		trawa.szansa_zasiania = 100;
		SwiatBezOkna.postaw(swiat, new Wilk(0, 1, swiat), 1);

		swiat.wykonajTure();

		assertFalse(trawa.getZyje());
		assertEquals(1, lis.getPolozenie_x());
		long trawy = SwiatBezOkna.organizmy(swiat).stream().filter(o -> o instanceof Trawa).count();
		assertEquals(0, trawy, "martwa trawa nie mogla sie rozsiac");
	}

	@Test
	void zdarzeniaOrganizmowTrafiajaDoLogowWKolejnosci() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		List<String> logi = new ArrayList<>();
		swiat.getZrodloZdarzen().dodajObserwatora(new DziennikZdarzen(logi));
		Wilk wilk = SwiatBezOkna.postaw(swiat, new Wilk(1, 1, swiat), 1);
		Owca owca = SwiatBezOkna.postaw(swiat, new Owca(2, 1, swiat), 1);
		swiat.getZrodloZdarzen().powiadom(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk));
		swiat.getZrodloZdarzen().powiadom(Zdarzenie.miedzy(TypZdarzenia.WYGRANA_WALKA, wilk, owca));
		assertEquals(List.of("Wilk (2,2) rozmnozyl sie", "Wilk (2,2) atakuje Owca (3,2) i wygrywa"),
				logi);
	}

	@Test
	void zaludnijLosowoStawiaCzlowiekaIPoDziesiecOrganizmowNaKazde50Pol() {
		Swiat swiat = new Swiat(20, 10);

		swiat.zaludnijLosowo();

		assertEquals(1 + 4 * 10, swiat.getOrganizmy().size());
		assertEquals(1, swiat.getOrganizmy().stream().filter(o -> o instanceof Czlowiek).count());
		assertEquals(41, swiat.getOrganizmy().stream().map(Organizm::getPolozenie).distinct().count());
	}

	@Test
	void wyczyscUstawiaNowyRozmiarIUsuwaOrganizmy() {
		Swiat swiat = SwiatBezOkna.utworz(5, 5);
		SwiatBezOkna.postaw(swiat, new Wilk(1, 1, swiat), 1);

		swiat.wyczysc(9, 8, 6);

		assertEquals(9, swiat.getRozmiar_x());
		assertEquals(8, swiat.getRozmiar_y());
		assertEquals(6, swiat.getCooldownMoc());
		assertTrue(swiat.getOrganizmy().isEmpty());
		assertEquals('.', swiat.getOznaczenie(8, 7));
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
