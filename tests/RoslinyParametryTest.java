import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

/** Domyslne parametry kazdego gatunku rosliny oraz wstawMlode. */
class RoslinyParametryTest {

	static Stream<Arguments> rosliny() {
		return Stream.of(
			Arguments.of(Trawa.class, "Trawa", 'T', 0, 15),
			Arguments.of(Mlecz.class, "Mlecz", 'M', 0, 10),
			Arguments.of(Guarana.class, "Guarana", 'G', 0, 15),
			Arguments.of(WilczeJagody.class, "WilczeJagody", 'J', 9999, 15),
			Arguments.of(BarszczSosnowskiego.class, "BarszczSosnowskiego", 'B', 9999, 10));
	}

	static Roslina utworz(Class<?> klasa, int x, int y, Swiat swiat) {
		try {
			return (Roslina) klasa.getConstructor(int.class, int.class, Swiat.class).newInstance(x, y, swiat);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("rosliny")
	void parametryDomyslne(Class<?> klasa, String nazwa, char znak, int sila, int szansaZasiania) {
		Roslina r = utworz(klasa, 2, 3, SwiatAtrapa.pusty(10, 10));
		assertEquals(nazwa, r.getNazwa());
		assertEquals(znak, r.getOznacznie());
		assertEquals(sila, r.getSila());
		assertEquals(0, r.getInicjatywa());
		assertEquals(szansaZasiania, r.szansa_zasiania);
		assertEquals(0, r.getWiek());
		assertTrue(r.getZyje());
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("rosliny")
	void konstruktorWczytujacyNieNadpisujeSzansyZasiania(Class<?> klasa, String nazwa, char znak, int sila,
			int szansaZasiania) throws ReflectiveOperationException {
		Roslina r = (Roslina) klasa.getConstructor(int.class, int.class, int.class, int.class, char.class, int.class,
				String.class, Swiat.class, boolean.class).newInstance(4, 5, 7, 0, znak, 9, nazwa, null, true);
		assertEquals(7, r.getSila());
		assertEquals(9, r.getWiek());
		assertEquals(szansaZasiania, r.szansa_zasiania);
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("rosliny")
	void wstawMlodeDodajeDoSwiataNowaRoslineTegoSamegoGatunku(Class<?> klasa, String nazwa, char znak, int sila,
			int szansaZasiania) {
		Swiat swiat = mock(Swiat.class);
		Roslina rodzic = utworz(klasa, 1, 1, swiat);

		rodzic.wstawMlode(6, 7, swiat);

		ArgumentCaptor<Organizm> mloda = ArgumentCaptor.forClass(Organizm.class);
		verify(swiat).dodajOrganizm(mloda.capture());
		assertInstanceOf(klasa, mloda.getValue());
		assertEquals(6, mloda.getValue().getPolozenie_x());
		assertEquals(7, mloda.getValue().getPolozenie_y());
		assertEquals(0, mloda.getValue().getWiek());
	}
}
