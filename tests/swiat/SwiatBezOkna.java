import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

import java.lang.reflect.Field;
import java.util.ArrayList;

final class SwiatBezOkna {
	private SwiatBezOkna() {}

	static Swiat utworz(int rozmiarX, int rozmiarY) {
		Swiat swiat = mock(Swiat.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
		ArrayList<ArrayList<Character>> plansza = new ArrayList<>();
		for (int y = 0; y < rozmiarY; y++) {
			ArrayList<Character> wiersz = new ArrayList<>();
			for (int x = 0; x < rozmiarX; x++)
				wiersz.add('.');
			plansza.add(wiersz);
		}
		ustaw(swiat, "plansza", plansza);
		ustaw(swiat, "organizmy", new ArrayList<Organizm>());
		ArrayList<String> logi = new ArrayList<>();
		ZrodloZdarzen zrodlo = new ZrodloZdarzen();
		zrodlo.dodajObserwatora(new DziennikZdarzen(logi));
		ustaw(swiat, "logi", logi);
		ustaw(swiat, "zrodloZdarzen", zrodlo);
		ustaw(swiat, "rozmiar_x", rozmiarX);
		ustaw(swiat, "rozmiar_y", rozmiarY);
		ustaw(swiat, "kierunek_czlowieka", "");
		ustaw(swiat, "cooldown_mocy", 0);
		return swiat;
	}

	static <O extends Organizm> O postaw(Swiat swiat, O organizm, int wiek) {
		organizm.wiek = wiek;
		swiat.dodajOrganizm(organizm);
		swiat.dodajOrganizmNaPlansze(organizm);
		return organizm;
	}

	@SuppressWarnings("unchecked")
	static ArrayList<Organizm> organizmy(Swiat swiat) {
		return (ArrayList<Organizm>) pobierz(swiat, "organizmy");
	}

	@SuppressWarnings("unchecked")
	static ArrayList<String> logi(Swiat swiat) {
		return (ArrayList<String>) pobierz(swiat, "logi");
	}

	@SuppressWarnings("unchecked")
	static char znak(Swiat swiat, int x, int y) {
		return ((ArrayList<ArrayList<Character>>) pobierz(swiat, "plansza")).get(y).get(x);
	}

	private static void ustaw(Swiat swiat, String nazwa, Object wartosc) {
		try {
			Field pole = Swiat.class.getDeclaredField(nazwa);
			pole.setAccessible(true);
			pole.set(swiat, wartosc);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static Object pobierz(Swiat swiat, String nazwa) {
		try {
			Field pole = Swiat.class.getDeclaredField(nazwa);
			pole.setAccessible(true);
			return pole.get(swiat);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}
}
