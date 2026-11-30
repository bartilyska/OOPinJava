import java.util.List;
import java.util.Random;

public class RuchZolwia implements StrategiaRuchu {
	private static final List<Pole> SASIEDNIE_POLA = List.of(
			new Pole(1, 0), new Pole(-1, 0), new Pole(0, -1), new Pole(0, 1));
	private static final int SZANSA_NA_RUCH_Z_4 = 1;

	private final Random los;

	public RuchZolwia() {
		this(new Random());
	}

	public RuchZolwia(Random los) {
		this.los = los;
	}

	@Override
	public Pole wybierzCel(Zwierze zwierze, Swiat swiat) {
		while (true) {
			Pole cel = zwierze.getPolozenie().przesun(SASIEDNIE_POLA.get(los.nextInt(SASIEDNIE_POLA.size())));
			if (los.nextInt(4) >= SZANSA_NA_RUCH_Z_4)
				return null;
			if (cel.wGranicach(swiat))
				return cel;
		}
	}
}
