import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import java.util.HashSet;
import java.util.Set;

import java.util.List;

import org.junit.jupiter.api.Test;

class AntylopaTest {

	@Test
	void maZdolnoscUcieczki() {
		assertTrue(new Antylopa(0, 0, null) instanceof MozeUciec);
	}

	@Test
	void bezWolnegoPolaNigdyNieMozeUciec() {
		Swiat swiat = SwiatAtrapa.pelny(10, 10, new Owca(0, 0, null));
		Antylopa antylopa = new Antylopa(5, 5, swiat);
		for (int i = 0; i < 100; i++)
			assertFalse(antylopa.czyMozeUciec());
	}

	@Test
	void zWolnymPolemUciekaOkoloPolowyRazy() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Antylopa antylopa = new Antylopa(5, 5, swiat);
		int tak = 0;
		for (int i = 0; i < 400; i++)
			if (antylopa.czyMozeUciec()) tak++;
		assertTrue(tak > 120 && tak < 280, "oczekiwano ok. 50% ucieczek, jest " + tak + "/400");
	}

	@Test
	void ucieczkaZamieniaMiejscaZAtakujacymIIdzieNaPierwszeWolnePole() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Antylopa antylopa = new Antylopa(5, 5, swiat);
		Wilk wilk = new Wilk(4, 5, swiat);

		antylopa.ucieczka(wilk);

		assertEquals(5, wilk.getPolozenie_x());
		assertEquals(5, wilk.getPolozenie_y());
		assertEquals(6, antylopa.getPolozenie_x());
		assertEquals(5, antylopa.getPolozenie_y());
		verify(swiat).usunOznaczenie(4, 5);
		verify(swiat).ustawOznaczenie(5, 5, 'W');
		verify(swiat).ustawOznaczenie(6, 5, 'A');
		assertEquals(List.of(TypZdarzenia.UCIECZKA), SwiatAtrapa.typyZdarzen(swiat));
	}

	@Test
	void ruchToSkokO2WLiniiAlboPoPrzekatnej() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Set<String> ruchy = new HashSet<>();
		for (int i = 0; i < 300; i++) {
			Antylopa antylopa = new Antylopa(5, 5, swiat);
			antylopa.wiek = 1;

			antylopa.akcja();

			int dx = antylopa.getPolozenie_x() - 5, dy = antylopa.getPolozenie_y() - 5;
			boolean prosto = (Math.abs(dx) == 2 && dy == 0) || (dx == 0 && Math.abs(dy) == 2);
			boolean skos = Math.abs(dx) == 1 && Math.abs(dy) == 1;
			assertTrue(prosto || skos, "niedozwolony ruch (" + dx + "," + dy + ")");
			ruchy.add(dx + "," + dy);
		}
		assertEquals(8, ruchy.size(), "powinno wystapic wszystkie 8 ruchow");
	}
}
