import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Atrapa (mock) klasy Swiat dla testow jednostkowych.
 * Mockito tworzy obiekt bez wywolania konstruktora Swiat, wiec nie powstaje okno JFrame,
 * a testowana klasa zwierzecia jest odizolowana od reszty programu.
 */
final class SwiatAtrapa {
	private SwiatAtrapa() {}

	/** Pusty swiat o zadanym rozmiarze: coStoi(...) zwraca null (wszystkie pola wolne). */
	static Swiat pusty(int rozmiarX, int rozmiarY) {
		Swiat swiat = mock(Swiat.class);
		when(swiat.getRozmiar_x()).thenReturn(rozmiarX);
		when(swiat.getRozmiar_y()).thenReturn(rozmiarY);
		when(swiat.getKierunekCzlowieka()).thenReturn("");
		return swiat;
	}

	/** Swiat, w ktorym kazde pole jest zajete przez podany organizm. */
	static Swiat pelny(int rozmiarX, int rozmiarY, Organizm zajmujacy) {
		Swiat swiat = pusty(rozmiarX, rozmiarY);
		when(swiat.coStoi(anyInt(), anyInt())).thenReturn(zajmujacy);
		return swiat;
	}

	/** Dodaje do atrapy prawdziwy licznik cooldownu mocy (get/set dzialaja jak w Swiat). */
	static void zLicznikiemMocy(Swiat swiat, int poczatkowy) {
		int[] cooldown = { poczatkowy };
		when(swiat.getCooldownMoc()).thenAnswer(wywolanie -> cooldown[0]);
		doAnswer(wywolanie -> {
			cooldown[0] = wywolanie.getArgument(0);
			return null;
		}).when(swiat).setCooldownMoc(anyInt());
	}
}
