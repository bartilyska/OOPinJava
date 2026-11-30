import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Prawdziwy obiekt Swiat (prawdziwe metody), ale utworzony BEZ konstruktora, ktory buduje okno JFrame.
 * Pola logiki (plansza, organizmy, logi, rozmiar) ustawiamy recznie przez refleksje.
 * To obejscie jest potrzebne, bo w obecnym kodzie Swiat laczy logike symulacji z GUI (naruszenie SRP).
 * Metod GUI (aktualizujFrame, actionPerformed, zapis/odczyt z dialogiem) nie da sie tak przetestowac.
 */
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
		ustaw(swiat, "logi", new ArrayList<String>());
		ustaw(swiat, "rozmiar_x", rozmiarX);
		ustaw(swiat, "rozmiar_y", rozmiarY);
		ustaw(swiat, "kierunek_czlowieka", "");
		ustaw(swiat, "cooldown_mocy", 0);
		return swiat;
	}

	/** Stawia organizm w swiecie: dodaje do listy i zaznacza na planszy (jak dodajOrganizmPoKliku, bez GUI). */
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
