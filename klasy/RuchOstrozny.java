import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lis: losowe sasiednie pole, ale nigdy pole zajete przez silniejszy organizm innego gatunku.
 * Gdy takiego pola nie ma, zostaje na miejscu.
 */
public class RuchOstrozny implements StrategiaRuchu {
	private static final List<Pole> SASIEDNIE_POLA = List.of(
			new Pole(1, 0), new Pole(-1, 0), new Pole(0, -1), new Pole(0, 1));

	private final Random los;

	public RuchOstrozny() {
		this(new Random());
	}

	public RuchOstrozny(Random los) {
		this.los = los;
	}

	@Override
	public Pole wybierzCel(Zwierze zwierze, Swiat swiat) {
		List<Pole> bezpieczne = new ArrayList<>();
		for (Pole przesuniecie : SASIEDNIE_POLA) {
			Pole cel = zwierze.getPolozenie().przesun(przesuniecie);
			if (cel.wGranicach(swiat) && bezpieczne(zwierze, swiat.coStoi(cel.x(), cel.y())))
				bezpieczne.add(cel);
		}
		if (bezpieczne.isEmpty())
			return null;
		return bezpieczne.get(los.nextInt(bezpieczne.size()));
	}

	private static boolean bezpieczne(Zwierze zwierze, Organizm naPolu) {
		return naPolu == null
				|| naPolu.getNazwa() == zwierze.getNazwa()
				|| zwierze.getSila() >= naPolu.getSila();
	}
}
