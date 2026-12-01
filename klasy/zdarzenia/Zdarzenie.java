public record Zdarzenie(TypZdarzenia typ, String sprawca, Pole miejsceSprawcy, String cel, Pole miejsceCelu) {

	public static Zdarzenie miedzy(TypZdarzenia typ, Organizm sprawca, Organizm cel) {
		return new Zdarzenie(typ, sprawca.getNazwa(), sprawca.getPolozenie(), cel.getNazwa(), cel.getPolozenie());
	}

	public static Zdarzenie naPole(TypZdarzenia typ, Organizm sprawca, Pole miejsce) {
		return new Zdarzenie(typ, sprawca.getNazwa(), sprawca.getPolozenie(), null, miejsce);
	}

	public static Zdarzenie wlasne(TypZdarzenia typ, Organizm sprawca) {
		return new Zdarzenie(typ, sprawca.getNazwa(), sprawca.getPolozenie(), null, null);
	}
}
