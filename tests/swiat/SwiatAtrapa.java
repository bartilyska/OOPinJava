import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

final class SwiatAtrapa {
	private SwiatAtrapa() {}

	static Swiat pusty(int rozmiarX, int rozmiarY) {
		Swiat swiat = mock(Swiat.class);
		when(swiat.getRozmiar_x()).thenReturn(rozmiarX);
		when(swiat.getRozmiar_y()).thenReturn(rozmiarY);
		when(swiat.getKierunekCzlowieka()).thenReturn("");
		return swiat;
	}

	static Swiat pelny(int rozmiarX, int rozmiarY, Organizm zajmujacy) {
		Swiat swiat = pusty(rozmiarX, rozmiarY);
		when(swiat.coStoi(anyInt(), anyInt())).thenReturn(zajmujacy);
		return swiat;
	}

	static void zLicznikiemMocy(Swiat swiat, int poczatkowy) {
		int[] cooldown = { poczatkowy };
		when(swiat.getCooldownMoc()).thenAnswer(wywolanie -> cooldown[0]);
		doAnswer(wywolanie -> {
			cooldown[0] = wywolanie.getArgument(0);
			return null;
		}).when(swiat).setCooldownMoc(anyInt());
	}
}
