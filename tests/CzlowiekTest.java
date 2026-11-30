import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CzlowiekTest {

	@ParameterizedTest(name = "{0} -> ({1},{2})")
	@CsvSource({ "gora,5,4", "dol,5,6", "lewo,4,5", "prawo,6,5" })
	void ruszaSieZgodnieZKierunkiem(String kierunek, int oczekX, int oczekY) {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		// intern(): Czlowiek porownuje kierunek przez == (zapach kodu), wiec potrzebny jest ten sam obiekt String co literal
		when(swiat.getKierunekCzlowieka()).thenReturn(kierunek.intern());
		Czlowiek czlowiek = new Czlowiek(5, 5, swiat);

		czlowiek.akcja();

		assertEquals(oczekX, czlowiek.getPolozenie_x());
		assertEquals(oczekY, czlowiek.getPolozenie_y());
		assertEquals(1, czlowiek.getWiek());
		verify(swiat).usunOznaczenie(5, 5);
		verify(swiat).ustawOznaczenie(oczekX, oczekY, 'C');
	}

	@Test
	void bezKierunkuStoi() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Czlowiek czlowiek = new Czlowiek(5, 5, swiat);

		czlowiek.akcja();

		assertEquals(5, czlowiek.getPolozenie_x());
		assertEquals(5, czlowiek.getPolozenie_y());
		assertEquals(1, czlowiek.getWiek());
	}

	@Test
	void nieWychodziPozaPlansze() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		when(swiat.getKierunekCzlowieka()).thenReturn("lewo");
		Czlowiek czlowiek = new Czlowiek(0, 0, swiat);

		czlowiek.akcja();

		assertEquals(0, czlowiek.getPolozenie_x());
		assertEquals(0, czlowiek.getPolozenie_y());
	}

	@Test
	void wejscieNaZajetePoleToWalka() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Owca owca = new Owca(6, 5, swiat);
		when(swiat.getKierunekCzlowieka()).thenReturn("prawo");
		when(swiat.coStoi(6, 5)).thenReturn(owca);
		Czlowiek czlowiek = new Czlowiek(5, 5, swiat);

		czlowiek.akcja();

		assertEquals(6, czlowiek.getPolozenie_x());
		verify(swiat).usunOrganizm(owca);
	}

	@Test
	void mocDajeSile10ITracePoJednymPrzez5Tur() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		SwiatAtrapa.zLicznikiemMocy(swiat, 10); // 10 = moc wlasnie aktywowana przyciskiem
		Czlowiek czlowiek = new Czlowiek(5, 5, swiat);

		int[] sila = { 10, 9, 8, 7, 6, 5 };
		int[] ileMocy = { 5, 4, 3, 2, 1, 0 };
		for (int tura = 0; tura < 6; tura++) {
			czlowiek.akcja();
			assertEquals(sila[tura], czlowiek.getSila(), "sila po turze " + (tura + 1));
			assertEquals(ileMocy[tura], czlowiek.getIleJeszczeMocy(), "pozostala moc po turze " + (tura + 1));
			assertEquals(9 - tura, swiat.getCooldownMoc(), "cooldown po turze " + (tura + 1));
		}
	}

	@Test
	void bezAktywacjiMocSieNieWlacza() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		SwiatAtrapa.zLicznikiemMocy(swiat, 0);
		Czlowiek czlowiek = new Czlowiek(5, 5, swiat);

		for (int tura = 0; tura < 3; tura++)
			czlowiek.akcja();

		assertEquals(5, czlowiek.getSila());
		assertEquals(0, czlowiek.getIleJeszczeMocy());
		assertEquals(0, swiat.getCooldownMoc());
	}

	@Test
	void konstruktorWczytujacyZachowujeLicznikMocy() {
		Czlowiek czlowiek = new Czlowiek(1, 2, 8, 4, 'C', 3, "Czlowiek", null, true, 4);
		assertEquals(4, czlowiek.getIleJeszczeMocy());
		assertEquals(8, czlowiek.getSila());
	}
}
