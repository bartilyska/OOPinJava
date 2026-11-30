import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** Zwierze: kolizja (walka, odbicie, ucieczka, efekt zjedzenia), rozmnazanie i domyslny ruch (na przykladzie Wilka). */
class ZwierzeTest {

	@Test
	void silniejszyAtakujacyZajmujePoleIUsuwaObronce() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(3, 3, swiat);
		Owca owca = new Owca(4, 3, swiat);

		wilk.kolizja(owca);

		assertEquals(4, wilk.getPolozenie_x());
		assertEquals(3, wilk.getPolozenie_y());
		verify(swiat).usunOznaczenie(3, 3);
		verify(swiat).ustawOznaczenie(4, 3, 'W');
		verify(swiat).usunOrganizm(owca);
		verify(swiat, never()).usunOrganizm(wilk);
	}

	@Test
	void rownaSilaWygrywaAtakujacy() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk a = new Wilk(3, 3, swiat);
		Wilk b = new Wilk(4, 3, swiat);

		a.kolizja(b);

		verify(swiat).usunOrganizm(b);
		verify(swiat, never()).usunOrganizm(a);
	}

	@Test
	void slabszyAtakujacyGinieIZostajeNaMiejscu() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Owca owca = new Owca(3, 3, swiat);
		Wilk wilk = new Wilk(4, 3, swiat);

		owca.kolizja(wilk);

		assertEquals(3, owca.getPolozenie_x());
		verify(swiat).usunOznaczenie(3, 3);
		verify(swiat).usunOrganizm(owca);
		verify(swiat, never()).usunOrganizm(wilk);
	}

	@Test
	void obroncaOdbijajacyAtakNieGinieINiktSieNieRusza() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Owca owca = new Owca(3, 3, swiat);
		Zolw zolw = new Zolw(4, 3, swiat);

		owca.kolizja(zolw);

		assertEquals(3, owca.getPolozenie_x());
		verify(swiat, never()).usunOrganizm(any());
		verify(swiat).dodajLog(contains("odbija atak"));
	}

	@Test
	void obroncaKtoryMozeUciecUciekaZamiastWalczyc() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(3, 3, swiat);
		Antylopa antylopa = mock(Antylopa.class);
		when(antylopa.czyMozeUciec()).thenReturn(true);

		wilk.kolizja(antylopa);

		verify(antylopa).ucieczka(wilk);
		verify(swiat, never()).usunOrganizm(any());
	}

	@Test
	void efektPoZjedzeniuWywolanyGdyAtakujacyWygrywa() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(3, 3, swiat);
		Guarana guarana = mock(Guarana.class);
		when(guarana.getSila()).thenReturn(0);

		wilk.kolizja(guarana);

		verify(guarana).efektPoZjedzeniu(wilk);
	}

	@Test
	void efektPoZjedzeniuWywolanyGdyAtakujacyPrzegrywa() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(3, 3, swiat);
		WilczeJagody jagody = mock(WilczeJagody.class);
		when(jagody.getSila()).thenReturn(9999);

		wilk.kolizja(jagody);

		verify(jagody).efektPoZjedzeniu(wilk);
		verify(swiat).usunOrganizm(wilk);
	}

	@Test
	void rozmnazanieStawiaDzieckoNaPierwszymWolnymPoluNaWschod() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(5, 5, swiat);

		wilk.rozmnazanie();

		ArgumentCaptor<Organizm> dziecko = ArgumentCaptor.forClass(Organizm.class);
		verify(swiat).dodajOrganizm(dziecko.capture());
		assertInstanceOf(Wilk.class, dziecko.getValue());
		assertEquals(6, dziecko.getValue().getPolozenie_x());
		assertEquals(5, dziecko.getValue().getPolozenie_y());
		verify(swiat).ustawOznaczenie(6, 5, 'W');
	}

	@Test
	void rozmnazanieBezWolnegoMiejscaNicNieTworzy() {
		Swiat swiat = SwiatAtrapa.pelny(10, 10, new Owca(0, 0, null));
		Wilk wilk = new Wilk(5, 5, swiat);

		wilk.rozmnazanie();

		verify(swiat, never()).dodajOrganizm(any());
	}

	@Test
	void noworodekNieRuszaSieAleStarzeje() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wilk = new Wilk(5, 5, swiat);

		wilk.akcja();

		assertEquals(5, wilk.getPolozenie_x());
		assertEquals(5, wilk.getPolozenie_y());
		assertEquals(1, wilk.getWiek());
	}

	@Test
	void ruchDomyslnyToDokladnieJednoPoleWPionieLubPoziomie() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		for (int i = 0; i < 50; i++) {
			Wilk wilk = new Wilk(5, 5, swiat);
			wilk.wiek = 1;

			wilk.akcja();

			int krok = Math.abs(wilk.getPolozenie_x() - 5) + Math.abs(wilk.getPolozenie_y() - 5);
			assertEquals(1, krok);
			assertEquals(2, wilk.getWiek());
		}
	}

	@Test
	void spotkanieTegoSamegoGatunkuZWiekiemZeroNieRozmnaza() {
		Wilk partner = new Wilk(0, 0, null); // wiek 0
		Swiat swiat = SwiatAtrapa.pelny(10, 10, partner);
		Wilk wilk = new Wilk(5, 5, swiat);
		wilk.wiek = 1;

		wilk.akcja();

		verify(swiat, never()).dodajOrganizm(any());
		assertEquals(5, wilk.getPolozenie_x());
		assertEquals(5, wilk.getPolozenie_y());
	}
}
