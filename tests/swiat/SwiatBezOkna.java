import java.util.List;

final class SwiatBezOkna {
	private SwiatBezOkna() {}

	static Swiat utworz(int rozmiarX, int rozmiarY) {
		return new Swiat(rozmiarX, rozmiarY);
	}

	static <O extends Organizm> O postaw(Swiat swiat, O organizm, int wiek) {
		organizm.wiek = wiek;
		swiat.dodajOrganizm(organizm);
		swiat.dodajOrganizmNaPlansze(organizm);
		return organizm;
	}

	static List<Organizm> organizmy(Swiat swiat) {
		return swiat.getOrganizmy();
	}

	static char znak(Swiat swiat, int x, int y) {
		return swiat.getOznaczenie(x, y);
	}
}
