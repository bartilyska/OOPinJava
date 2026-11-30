import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

/** Guarana, WilczeJagody, BarszczSosnowskiego: efekty zjedzenia i dzialanie Barszczu. */
class EfektyRoslinTest {

	@Test
	void guaranaDodaje3SilyZjadajacemu() {
		Guarana guarana = new Guarana(0, 0, SwiatAtrapa.pusty(10, 10));
		Wilk wilk = new Wilk(1, 0, null);

		guarana.efektPoZjedzeniu(wilk);

		assertEquals(12, wilk.getSila());
	}

	@Test
	void wilczeJagodyUsuwajaSiebieZPlanszy() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		WilczeJagody jagody = new WilczeJagody(4, 3, swiat);

		jagody.efektPoZjedzeniu(new Wilk(3, 3, swiat));

		verify(swiat).usunOznaczenie(4, 3);
		verify(swiat).usunOrganizm(jagody);
	}

	@Test
	void barszczZjedzonyUsuwaSiebieZPlanszy() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		BarszczSosnowskiego barszcz = new BarszczSosnowskiego(4, 3, swiat);

		barszcz.efektPoZjedzeniu(new Wilk(3, 3, swiat));

		verify(swiat).usunOznaczenie(4, 3);
		verify(swiat).usunOrganizm(barszcz);
	}

	@Test
	void efektPoZjedzeniuMajaTylkoGuaranaJagodyIBarszcz() {
		assertTrue(new Guarana(0, 0, null) instanceof EfektPoZjedzeniu);
		assertTrue(new WilczeJagody(0, 0, null) instanceof EfektPoZjedzeniu);
		assertTrue(new BarszczSosnowskiego(0, 0, null) instanceof EfektPoZjedzeniu);
		assertFalse(new Trawa(0, 0, null) instanceof EfektPoZjedzeniu);
		assertFalse(new Mlecz(0, 0, null) instanceof EfektPoZjedzeniu);
	}

	@Test
	void barszczZabijaSasiednieZwierzetaAleNieRosliny() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(4, 5, swiat);
		Czlowiek czlowiek = new Czlowiek(5, 4, swiat);
		Trawa trawa = new Trawa(5, 6, swiat);
		when(swiat.coStoi(4, 5)).thenReturn(wilk);
		when(swiat.coStoi(5, 4)).thenReturn(czlowiek);
		when(swiat.coStoi(5, 6)).thenReturn(trawa);
		BarszczSosnowskiego barszcz = new BarszczSosnowskiego(5, 5, swiat);
		barszcz.wiek = 1;
		barszcz.szansa_zasiania = 0;

		barszcz.akcja();

		verify(swiat).usunOrganizm(wilk);
		verify(swiat).usunOznaczenie(4, 5);
		verify(swiat).usunOrganizm(czlowiek);
		verify(swiat, never()).usunOrganizm(trawa);
		verify(swiat, times(2)).dodajLog(contains("zabija")); // wilk i czlowiek
		assertEquals(2, barszcz.getWiek());
	}

	@Test
	void mlodyBarszczJeszczeNieZabija() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		when(swiat.coStoi(6, 5)).thenReturn(new Owca(6, 5, swiat));
		BarszczSosnowskiego barszcz = new BarszczSosnowskiego(5, 5, swiat);
		barszcz.szansa_zasiania = 0;

		barszcz.akcja();

		verify(swiat, never()).usunOrganizm(any());
	}
}
