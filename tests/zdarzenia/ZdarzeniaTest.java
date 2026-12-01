import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ZdarzeniaTest {

	private final Wilk wilk = new Wilk(0, 1, null);
	private final Owca owca = new Owca(1, 1, null);

	@Test
	void zrodloPowiadamiaWszystkichObserwatorowWKolejnosciDodania() {
		ZrodloZdarzen zrodlo = new ZrodloZdarzen();
		List<String> kto = new ArrayList<>();
		zrodlo.dodajObserwatora(z -> kto.add("pierwszy"));
		zrodlo.dodajObserwatora(z -> kto.add("drugi"));

		zrodlo.powiadom(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk));

		assertEquals(List.of("pierwszy", "drugi"), kto);
	}

	@Test
	void usunietyObserwatorNieDostajeZdarzen() {
		ZrodloZdarzen zrodlo = new ZrodloZdarzen();
		List<Zdarzenie> odebrane = new ArrayList<>();
		ObserwatorZdarzen obserwator = odebrane::add;
		zrodlo.dodajObserwatora(obserwator);
		zrodlo.usunObserwatora(obserwator);

		zrodlo.powiadom(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk));

		assertTrue(odebrane.isEmpty());
	}

	@Test
	void zrodloBezObserwatorowNicNieRobi() {
		new ZrodloZdarzen().powiadom(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk));
	}

	@Test
	void zdarzeniePamietaPolozenieZChwiliUtworzenia() {
		Zdarzenie z = Zdarzenie.miedzy(TypZdarzenia.WYGRANA_WALKA, wilk, owca);
		wilk.setPolozenie_x(1);

		assertEquals(new Pole(0, 1), z.miejsceSprawcy());
		assertEquals(new Pole(1, 1), z.miejsceCelu());
	}

	@Test
	void dziennikOpisujeZdarzeniaTakSamoJakDawneMetodyUtworzLog() {
		BarszczSosnowskiego barszcz = new BarszczSosnowskiego(2, 2, null);
		assertEquals("Owca (2,2) odbija atak Wilk(1,2)",
				DziennikZdarzen.opisz(Zdarzenie.miedzy(TypZdarzenia.ODBICIE_ATAKU, wilk, owca)));
		assertEquals("Wilk (1,2) atakuje Owca (2,2) i wygrywa",
				DziennikZdarzen.opisz(Zdarzenie.miedzy(TypZdarzenia.WYGRANA_WALKA, wilk, owca)));
		assertEquals("Wilk (1,2) atakuje Owca (2,2) i od niego ginie",
				DziennikZdarzen.opisz(Zdarzenie.miedzy(TypZdarzenia.PRZEGRANA_WALKA, wilk, owca)));
		assertEquals("Wilk (1,2) rozmnozyl sie",
				DziennikZdarzen.opisz(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk)));
		assertEquals("Owca uciekla na (2,2) przed Wilk z (1,2)",
				DziennikZdarzen.opisz(Zdarzenie.miedzy(TypZdarzenia.UCIECZKA, owca, wilk)));
		assertEquals("BarszczSosnowskiego rozsiewa sie z (3,3) na (4,3)",
				DziennikZdarzen.opisz(Zdarzenie.naPole(TypZdarzenia.ROZSIANIE, barszcz, new Pole(3, 2))));
		assertEquals("BarszczSosnowskiego (3,3) zabija Wilk (1,2)",
				DziennikZdarzen.opisz(Zdarzenie.miedzy(TypZdarzenia.ZABICIE, barszcz, wilk)));
	}

	@Test
	void dziennikDopisujeOpisDoListy() {
		List<String> wpisy = new ArrayList<>();
		new DziennikZdarzen(wpisy).zaszloZdarzenie(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk));
		assertEquals(List.of("Wilk (1,2) rozmnozyl sie"), wpisy);
	}

	@Test
	void konsolaWypisujeTypIOpis() {
		ByteArrayOutputStream bufor = new ByteArrayOutputStream();
		new KonsolaZdarzen(new PrintStream(bufor, true)).zaszloZdarzenie(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, wilk));
		assertEquals("[ROZMNOZENIE] Wilk (1,2) rozmnozyl sie", bufor.toString().strip());
	}

	@Test
	void walkaWObuKierunkachIdzieDoWszystkichObserwatorowSwiata() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		List<String> tekst = new ArrayList<>();
		swiat.getZrodloZdarzen().dodajObserwatora(new DziennikZdarzen(tekst));
		Wilk napastnik = new Wilk(3, 3, swiat);
		Owca ofiara = new Owca(4, 3, swiat);

		napastnik.kolizja(ofiara);

		assertEquals(List.of(TypZdarzenia.WYGRANA_WALKA), SwiatAtrapa.typyZdarzen(swiat));
		assertEquals(List.of("Wilk (4,4) atakuje Owca (5,4) i wygrywa"), tekst);
	}
}
