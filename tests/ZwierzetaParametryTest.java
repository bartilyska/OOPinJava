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

/** Domyslne parametry kazdego gatunku zwierzecia oraz wstawMlode (tworzenie potomka tego samego gatunku). */
class ZwierzetaParametryTest {

	static Stream<Arguments> zwierzeta() {
		return Stream.of(
			Arguments.of(Wilk.class, "Wilk", 'W', 9, 5),
			Arguments.of(Owca.class, "Owca", 'O', 4, 4),
			Arguments.of(Lis.class, "Lis", 'L', 3, 7),
			Arguments.of(Zolw.class, "Zolw", 'Z', 2, 1),
			Arguments.of(Antylopa.class, "Antylopa", 'A', 4, 4),
			Arguments.of(Czlowiek.class, "Czlowiek", 'C', 5, 4));
	}

	static Organizm utworz(Class<?> klasa, int x, int y, Swiat swiat) {
		try {
			return (Organizm) klasa.getConstructor(int.class, int.class, Swiat.class).newInstance(x, y, swiat);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("zwierzeta")
	void parametryDomyslne(Class<?> klasa, String nazwa, char znak, int sila, int inicjatywa) {
		Organizm o = utworz(klasa, 2, 3, SwiatAtrapa.pusty(10, 10));
		assertInstanceOf(Zwierze.class, o);
		assertEquals(nazwa, o.getNazwa());
		assertEquals(znak, o.getOznacznie());
		assertEquals(sila, o.getSila());
		assertEquals(inicjatywa, o.getInicjatywa());
		assertEquals(0, o.getWiek());
		assertEquals(2, o.getPolozenie_x());
		assertEquals(3, o.getPolozenie_y());
		assertTrue(o.getZyje());
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("zwierzeta")
	void wstawMlodeDodajeDoSwiataNowyOrganizmTegoSamegoGatunku(Class<?> klasa, String nazwa, char znak, int sila,
			int inicjatywa) {
		Swiat swiat = mock(Swiat.class);
		Organizm rodzic = utworz(klasa, 1, 1, swiat);

		rodzic.wstawMlode(6, 7, swiat);

		ArgumentCaptor<Organizm> dziecko = ArgumentCaptor.forClass(Organizm.class);
		verify(swiat).dodajOrganizm(dziecko.capture());
		assertInstanceOf(klasa, dziecko.getValue());
		assertEquals(6, dziecko.getValue().getPolozenie_x());
		assertEquals(7, dziecko.getValue().getPolozenie_y());
		assertEquals(0, dziecko.getValue().getWiek());
		assertEquals(sila, dziecko.getValue().getSila());
	}
}
