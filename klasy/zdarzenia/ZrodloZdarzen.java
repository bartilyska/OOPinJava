import java.util.ArrayList;
import java.util.List;

public class ZrodloZdarzen {
	private final List<ObserwatorZdarzen> obserwatorzy = new ArrayList<>();

	public void dodajObserwatora(ObserwatorZdarzen obserwator) {
		obserwatorzy.add(obserwator);
	}

	public void usunObserwatora(ObserwatorZdarzen obserwator) {
		obserwatorzy.remove(obserwator);
	}

	public void powiadom(Zdarzenie zdarzenie) {
		for (ObserwatorZdarzen obserwator : List.copyOf(obserwatorzy))
			obserwator.zaszloZdarzenie(zdarzenie);
	}
}
