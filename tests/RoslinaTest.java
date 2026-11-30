import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** Roslina (na przykladzie Trawy) i Mlecz: rozsiewanie. */
class RoslinaTest {

	@Test
	void zSzansa100RozsiewaSieNaJednoSasiedniePole() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Trawa trawa = new Trawa(5, 5, swiat);
		trawa.wiek = 1;
		trawa.szansa_zasiania = 100;

		trawa.akcja();

		ArgumentCaptor<Organizm> mloda = ArgumentCaptor.forClass(Organizm.class);
		verify(swiat).dodajOrganizm(mloda.capture());
		assertInstanceOf(Trawa.class, mloda.getValue());
		int x = mloda.getValue().getPolozenie_x(), y = mloda.getValue().getPolozenie_y();
		assertEquals(1, Math.abs(x - 5) + Math.abs(y - 5), "mloda roslina na sasiednim polu");
		verify(swiat).ustawOznaczenie(x, y, 'T');
		verify(swiat).dodajLog(contains("rozsiewa sie"));
		assertEquals(2, trawa.getWiek());
	}

	@Test
	void zSzansa0NigdySieNieRozsiewa() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Trawa trawa = new Trawa(5, 5, swiat);
		trawa.wiek = 1;
		trawa.szansa_zasiania = 0;

		for (int i = 0; i < 50; i++)
			trawa.akcja();

		verify(swiat, never()).dodajOrganizm(any());
	}

	@Test
	void mlodaRoslinaSieNieRozsiewa() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Trawa trawa = new Trawa(5, 5, swiat);
		trawa.szansa_zasiania = 100;

		trawa.akcja();

		verify(swiat, never()).dodajOrganizm(any());
		assertEquals(1, trawa.getWiek());
	}

	@Test
	void bezWolnegoMiejscaNieRozsiewaSieINieZawiesza() {
		Swiat swiat = SwiatAtrapa.pelny(10, 10, new Owca(0, 0, null));
		Trawa trawa = new Trawa(5, 5, swiat);
		trawa.wiek = 1;
		trawa.szansa_zasiania = 100;

		trawa.akcja();

		verify(swiat, never()).dodajOrganizm(any());
	}

	@Test
	void mleczMaTrzyProbyRozsianiaNaTure() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Mlecz mlecz = new Mlecz(5, 5, swiat);
		mlecz.wiek = 1;
		mlecz.szansa_zasiania = 100;

		mlecz.akcja();

		ArgumentCaptor<Organizm> mlode = ArgumentCaptor.forClass(Organizm.class);
		verify(swiat, times(3)).dodajOrganizm(mlode.capture());
		for (Organizm m : mlode.getAllValues())
			assertInstanceOf(Mlecz.class, m);
		assertEquals(2, mlecz.getWiek());
	}

	@Test
	void mlodyMleczSieNieRozsiewa() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Mlecz mlecz = new Mlecz(5, 5, swiat);
		mlecz.szansa_zasiania = 100;

		mlecz.akcja();

		verify(swiat, never()).dodajOrganizm(any());
	}
}
