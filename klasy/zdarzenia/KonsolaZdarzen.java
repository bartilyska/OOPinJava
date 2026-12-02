import java.io.PrintStream;

public class KonsolaZdarzen implements ObserwatorZdarzen {
	private final PrintStream wyjscie;

	public KonsolaZdarzen() {
		this(System.out);
	}

	public KonsolaZdarzen(PrintStream wyjscie) {
		this.wyjscie = wyjscie;
	}

	@Override
	public void zaszloZdarzenie(Zdarzenie zdarzenie) {
		wyjscie.println("[" + zdarzenie.typ() + "] " + DziennikZdarzen.opisz(zdarzenie));
	}
}
