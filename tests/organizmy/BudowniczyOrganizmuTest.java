import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

class BudowniczyOrganizmuTest {

	static Stream<Arguments> gatunki() {
		return Stream.of(
			Arguments.of(Wilk.class, (Supplier<BudowniczyOrganizmu<?>>) Wilk::budowniczy),
			Arguments.of(Owca.class, (Supplier<BudowniczyOrganizmu<?>>) Owca::budowniczy),
			Arguments.of(Lis.class, (Supplier<BudowniczyOrganizmu<?>>) Lis::budowniczy),
			Arguments.of(Zolw.class, (Supplier<BudowniczyOrganizmu<?>>) Zolw::budowniczy),
			Arguments.of(Antylopa.class, (Supplier<BudowniczyOrganizmu<?>>) Antylopa::budowniczy),
			Arguments.of(Czlowiek.class, (Supplier<BudowniczyOrganizmu<?>>) Czlowiek::budowniczy),
			Arguments.of(Trawa.class, (Supplier<BudowniczyOrganizmu<?>>) Trawa::budowniczy),
			Arguments.of(Mlecz.class, (Supplier<BudowniczyOrganizmu<?>>) Mlecz::budowniczy),
			Arguments.of(Guarana.class, (Supplier<BudowniczyOrganizmu<?>>) Guarana::budowniczy),
			Arguments.of(WilczeJagody.class, (Supplier<BudowniczyOrganizmu<?>>) WilczeJagody::budowniczy),
			Arguments.of(BarszczSosnowskiego.class, (Supplier<BudowniczyOrganizmu<?>>) BarszczSosnowskiego::budowniczy));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("gatunki")
	void ustawiaPodanePolaWczytaneZPliku(Class<?> klasa, Supplier<BudowniczyOrganizmu<?>> budowniczy) {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);

		Organizm o = budowniczy.get().polozenie(3, 4).swiat(swiat).wiek(6).sila(12).inicjatywa(8).zbuduj();

		assertInstanceOf(klasa, o);
		assertEquals(3, o.getPolozenie_x());
		assertEquals(4, o.getPolozenie_y());
		assertEquals(6, o.getWiek());
		assertEquals(12, o.getSila());
		assertEquals(8, o.getInicjatywa());
		assertTrue(o.getZyje());
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("gatunki")
	void bezPodanychPolZostajaWartosciDomyslneGatunku(Class<?> klasa, Supplier<BudowniczyOrganizmu<?>> budowniczy)
			throws ReflectiveOperationException {
		Organizm domyslny = (Organizm) klasa.getConstructor(int.class, int.class, Swiat.class).newInstance(1, 1, null);

		Organizm o = budowniczy.get().polozenie(1, 1).zbuduj();

		assertEquals(domyslny.getSila(), o.getSila());
		assertEquals(domyslny.getInicjatywa(), o.getInicjatywa());
		assertEquals(domyslny.getWiek(), o.getWiek());
		assertEquals(domyslny.getOznacznie(), o.getOznacznie());
		assertEquals(domyslny.getNazwa(), o.getNazwa());
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("gatunki")
	void nazwaGatunkuJestTaSamaCoUNowegoOrganizmu(Class<?> klasa, Supplier<BudowniczyOrganizmu<?>> budowniczy)
			throws ReflectiveOperationException {
		Organizm nowy = (Organizm) klasa.getConstructor(int.class, int.class, Swiat.class).newInstance(0, 0, null);

		Organizm zbudowany = budowniczy.get().zbuduj();

		assertSame(nowy.getNazwa(), zbudowany.getNazwa());
	}

	@Test
	void moznaZbudowacMartwyOrganizm() {
		assertFalse(Wilk.budowniczy().zyje(false).zbuduj().getZyje());
	}

	@Test
	void budowniczyCzlowiekaUstawiaLicznikMocyIPolaWspolne() {
		Czlowiek c = Czlowiek.budowniczy().ileJeszczeMocy(3).polozenie(2, 2).sila(9).zbuduj();

		assertEquals(3, c.getIleJeszczeMocy());
		assertEquals(9, c.getSila());
		assertEquals('C', c.getOznacznie());
	}

	@Test
	void zbudowanyIWczytanyWilkRozmnazaSieZNowymWilkiem() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Wilk wczytany = Wilk.budowniczy().polozenie(5, 5).swiat(swiat).wiek(3).zbuduj();
		Wilk nowy = new Wilk(6, 5, swiat);
		nowy.wiek = 1;
		when(swiat.coStoi(6, 5)).thenReturn(nowy);
		wczytany.setStrategiaRuchu((z, s) -> new Pole(6, 5));

		wczytany.akcja();

		verify(swiat).ustawOznaczenie(4, 5, 'W');
	}
}
