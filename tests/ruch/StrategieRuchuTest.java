import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StrategieRuchuTest {

	private static Random sekwencja(int... wartosci) {
		return new Random() {
			private int i = 0;
			@Override
			public int nextInt(int zakres) {
				return wartosci[i++ % wartosci.length];
			}
		};
	}

	@Test
	void kazdyGatunekMaSwojaStrategie() {
		assertInstanceOf(RuchLosowy.class, new Wilk(0, 0, null).getStrategiaRuchu());
		assertInstanceOf(RuchLosowy.class, new Owca(0, 0, null).getStrategiaRuchu());
		assertInstanceOf(RuchLosowy.class, new Antylopa(0, 0, null).getStrategiaRuchu());
		assertInstanceOf(RuchZolwia.class, new Zolw(0, 0, null).getStrategiaRuchu());
		assertInstanceOf(RuchOstrozny.class, new Lis(0, 0, null).getStrategiaRuchu());
	}

	@Test
	void budowniczyTezUstawiaStrategie() {
		Lis lis = Lis.budowniczy().polozenie(1, 1).sila(3).wiek(2).zbuduj();
		assertInstanceOf(RuchOstrozny.class, lis.getStrategiaRuchu());
	}

	@Test
	void zwierzeIdzieTamGdzieWskazeStrategia() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		StrategiaRuchu strategia = mock(StrategiaRuchu.class);
		Wilk wilk = new Wilk(5, 5, swiat);
		wilk.wiek = 1;
		wilk.setStrategiaRuchu(strategia);
		when(strategia.wybierzCel(wilk, swiat)).thenReturn(new Pole(7, 3));

		wilk.akcja();

		assertEquals(new Pole(7, 3), wilk.getPolozenie());
		verify(swiat).usunOznaczenie(5, 5);
		verify(swiat).ustawOznaczenie(7, 3, 'W');
	}

	@Test
	void gdyStrategiaZwrociNullZwierzeStoi() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		StrategiaRuchu strategia = mock(StrategiaRuchu.class);
		Wilk wilk = new Wilk(5, 5, swiat);
		wilk.wiek = 1;
		wilk.setStrategiaRuchu(strategia);

		wilk.akcja();

		assertEquals(new Pole(5, 5), wilk.getPolozenie());
		assertEquals(2, wilk.getWiek());
		verify(swiat, never()).usunOznaczenie(5, 5);
	}

	@Test
	void noworodekNieKorzystaZeStrategii() {
		StrategiaRuchu strategia = mock(StrategiaRuchu.class);
		Wilk wilk = new Wilk(5, 5, SwiatAtrapa.pusty(10, 10));
		wilk.setStrategiaRuchu(strategia);

		wilk.akcja();

		verify(strategia, never()).wybierzCel(any(), any());
		assertEquals(1, wilk.getWiek());
	}

	@Test
	void wejscieNaPoleInnegoGatunkuToWalka() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Owca owca = new Owca(6, 5, swiat);
		when(swiat.coStoi(6, 5)).thenReturn(owca);
		Wilk wilk = new Wilk(5, 5, swiat);
		wilk.wiek = 1;
		wilk.setStrategiaRuchu((z, s) -> new Pole(6, 5));

		wilk.akcja();

		verify(swiat).usunOrganizm(owca);
		assertEquals(new Pole(6, 5), wilk.getPolozenie());
	}

	@Test
	void ruchLosowyPomijaPrzesunieciaPozaPlansze() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(0, 0, swiat);
		RuchLosowy ruch = new RuchLosowy(List.of(new Pole(1, 0), new Pole(-1, 0), new Pole(0, -1)), sekwencja(1, 2, 0));

		assertEquals(new Pole(1, 0), ruch.wybierzCel(wilk, swiat));
	}

	@Test
	void naSasiedniePoleDajeTylko4Kierunki() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(5, 5, swiat);
		StrategiaRuchu ruch = RuchLosowy.naSasiedniePole();
		Set<Pole> cele = new HashSet<>();
		for (int i = 0; i < 200; i++)
			cele.add(ruch.wybierzCel(wilk, swiat));
		assertEquals(Set.of(new Pole(6, 5), new Pole(4, 5), new Pole(5, 4), new Pole(5, 6)), cele);
	}

	@Test
	void skokAntylopyDaje8Mozliwosci() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Antylopa antylopa = new Antylopa(5, 5, swiat);
		StrategiaRuchu ruch = RuchLosowy.skokAntylopy();
		Set<Pole> cele = new HashSet<>();
		for (int i = 0; i < 400; i++)
			cele.add(ruch.wybierzCel(antylopa, swiat));
		assertEquals(Set.of(
				new Pole(7, 5), new Pole(3, 5), new Pole(5, 7), new Pole(5, 3),
				new Pole(6, 6), new Pole(6, 4), new Pole(4, 6), new Pole(4, 4)), cele);
	}

	@Test
	void zolwZostajeGdyLosowanieWypadnieNaPostoj() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Zolw zolw = new Zolw(5, 5, swiat);
		assertNull(new RuchZolwia(sekwencja(0, 1)).wybierzCel(zolw, swiat));
		assertNull(new RuchZolwia(sekwencja(0, 3)).wybierzCel(zolw, swiat));
	}

	@Test
	void zolwRuszaSieGdyLosowanieWypadnieNaRuch() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Zolw zolw = new Zolw(5, 5, swiat);
		assertEquals(new Pole(6, 5), new RuchZolwia(sekwencja(0, 0)).wybierzCel(zolw, swiat));
	}

	@Test
	void zolwRuszaSieMniejWiecejRazNa4() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Zolw zolw = new Zolw(5, 5, swiat);
		StrategiaRuchu ruch = new RuchZolwia();
		int ruchy = 0;
		for (int i = 0; i < 2000; i++)
			if (ruch.wybierzCel(zolw, swiat) != null) ruchy++;
		assertTrue(ruchy > 380 && ruchy < 620, "oczekiwano ok. 500/2000 ruchow, jest " + ruchy);
	}

	@Test
	void lisOtoczonySilniejszymiZostaje() {
		Swiat swiat = SwiatAtrapa.pelny(10, 10, new Wilk(0, 0, null));
		Lis lis = new Lis(5, 5, swiat);
		assertNull(new RuchOstrozny().wybierzCel(lis, swiat));
	}

	@Test
	void lisWybieraTylkoBezpiecznePola() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		when(swiat.coStoi(6, 5)).thenReturn(new Wilk(6, 5, swiat));
		when(swiat.coStoi(4, 5)).thenReturn(new Trawa(4, 5, swiat));
		when(swiat.coStoi(5, 4)).thenReturn(new Lis(5, 4, swiat));
		Lis lis = new Lis(5, 5, swiat);
		StrategiaRuchu ruch = new RuchOstrozny();
		Set<Pole> cele = new HashSet<>();
		for (int i = 0; i < 200; i++)
			cele.add(ruch.wybierzCel(lis, swiat));
		assertEquals(Set.of(new Pole(4, 5), new Pole(5, 4), new Pole(5, 6)), cele);
	}

	@Test
	void lisWRoguNieWychodziPozaPlansze() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Lis lis = new Lis(0, 0, swiat);
		StrategiaRuchu ruch = new RuchOstrozny();
		Set<Pole> cele = new HashSet<>();
		for (int i = 0; i < 100; i++)
			cele.add(ruch.wybierzCel(lis, swiat));
		assertEquals(Set.of(new Pole(1, 0), new Pole(0, 1)), cele);
	}
}
