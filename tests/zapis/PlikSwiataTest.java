import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import org.junit.jupiter.api.Test;

class PlikSwiataTest {

	private static String zapisz(Swiat swiat) {
		StringWriter tekst = new StringWriter();
		PlikSwiata.zapisz(swiat, new PrintWriter(tekst));
		return tekst.toString();
	}

	private static void wczytaj(Swiat swiat, String tekst) throws IOException {
		PlikSwiata.wczytaj(swiat, new BufferedReader(new StringReader(tekst)));
	}

	@Test
	void zapisujeRozmiarCooldownIOrganizmyWDotychczasowymFormacie() {
		Swiat swiat = new Swiat(9, 8);
		swiat.setCooldownMoc(4);
		Wilk wilk = new Wilk(1, 2, swiat);
		wilk.wiek = 3;
		swiat.dodajOrganizm(wilk);
		swiat.dodajOrganizm(Czlowiek.budowniczy().ileJeszczeMocy(2).polozenie(5, 6).swiat(swiat).wiek(7).zbuduj());

		List<String> linie = zapisz(swiat).lines().toList();

		assertEquals(List.of("9 8 4", "Wilk 1 2 3 9 5 W", "Czlowiek 5 6 7 5 4 C 2"), linie);
	}

	@Test
	void wczytanieOdtwarzaZapisanySwiat() throws IOException {
		Swiat zrodlo = new Swiat(10, 9);
		zrodlo.setCooldownMoc(3);
		SwiatBezOkna.postaw(zrodlo, new Owca(2, 3, zrodlo), 5);
		SwiatBezOkna.postaw(zrodlo, new Trawa(7, 1, zrodlo), 2);
		SwiatBezOkna.postaw(zrodlo, Czlowiek.budowniczy().ileJeszczeMocy(4).polozenie(0, 8).swiat(zrodlo).zbuduj(), 1);

		Swiat cel = new Swiat(8, 8);
		wczytaj(cel, zapisz(zrodlo));

		assertEquals(10, cel.getRozmiar_x());
		assertEquals(9, cel.getRozmiar_y());
		assertEquals(3, cel.getCooldownMoc());
		assertEquals(zapisz(zrodlo), zapisz(cel));
		Organizm owca = cel.coStoi(2, 3);
		assertInstanceOf(Owca.class, owca);
		assertSame(cel, owca.swiat);
		assertEquals('T', cel.getOznaczenie(7, 1));
		assertEquals(4, ((Czlowiek) cel.coStoi(0, 8)).getIleJeszczeMocy());
	}

	@Test
	void wczytanieUsuwaPoprzednieOrganizmy() throws IOException {
		Swiat swiat = new Swiat(8, 8);
		SwiatBezOkna.postaw(swiat, new Wilk(4, 4, swiat), 1);

		wczytaj(swiat, "8 8 0\nLis 1 1 2 3 7 L\n");

		assertEquals(1, swiat.getOrganizmy().size());
		assertInstanceOf(Lis.class, swiat.getOrganizmy().get(0));
		assertEquals('.', swiat.getOznaczenie(4, 4));
	}

	@Test
	void nieznanyGatunekJestPomijany() throws IOException {
		Swiat swiat = new Swiat(8, 8);

		wczytaj(swiat, "8 8 0\nSmok 1 1 2 3 7 S\nOwca 2 2 1 4 4 O\n");

		assertEquals(1, swiat.getOrganizmy().size());
		assertTrue(swiat.coStoi(2, 2) instanceof Owca);
	}

	@Test
	void obserwatorzyZostajaPoWczytaniu() throws IOException {
		Swiat swiat = new Swiat(8, 8);
		ZrodloZdarzen zrodloPrzed = swiat.getZrodloZdarzen();

		wczytaj(swiat, "8 8 0\n");

		assertSame(zrodloPrzed, swiat.getZrodloZdarzen());
	}
}
