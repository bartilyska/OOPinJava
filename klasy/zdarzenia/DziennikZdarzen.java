import java.util.List;

public class DziennikZdarzen implements ObserwatorZdarzen {
	private final List<String> wpisy;

	public DziennikZdarzen(List<String> wpisy) {
		this.wpisy = wpisy;
	}

	@Override
	public void zaszloZdarzenie(Zdarzenie zdarzenie) {
		wpisy.add(opisz(zdarzenie));
	}

	public static String opisz(Zdarzenie z) {
		String sprawca = z.sprawca();
		String gdzieSprawca = wspolrzedne(z.miejsceSprawcy());
		String cel = z.cel();
		String gdzieCel = wspolrzedne(z.miejsceCelu());
		return switch (z.typ()) {
			case ODBICIE_ATAKU -> cel + " (" + gdzieCel + ") odbija atak " + sprawca + "(" + gdzieSprawca + ")";
			case WYGRANA_WALKA -> sprawca + " (" + gdzieSprawca + ") atakuje " + cel + " (" + gdzieCel + ") i wygrywa";
			case PRZEGRANA_WALKA -> sprawca + " (" + gdzieSprawca + ") atakuje " + cel + " (" + gdzieCel + ") i od niego ginie";
			case ROZMNOZENIE -> sprawca + " (" + gdzieSprawca + ") rozmnozyl sie";
			case UCIECZKA -> sprawca + " uciekla na (" + gdzieSprawca + ") przed " + cel + " z (" + gdzieCel + ")";
			case ROZSIANIE -> sprawca + " rozsiewa sie z (" + gdzieSprawca + ") na (" + gdzieCel + ")";
			case ZABICIE -> sprawca + " (" + gdzieSprawca + ") zabija " + cel + " (" + gdzieCel + ")";
		};
	}

	private static String wspolrzedne(Pole pole) {
		return pole == null ? "" : (pole.x() + 1) + "," + (pole.y() + 1);
	}
}
