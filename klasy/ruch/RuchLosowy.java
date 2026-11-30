import java.util.List;
import java.util.Random;

public class RuchLosowy implements StrategiaRuchu {
	private static final List<Pole> SASIEDNIE_POLA = List.of(
			new Pole(1, 0), new Pole(-1, 0), new Pole(0, -1), new Pole(0, 1));
	private static final List<Pole> SKOK_ANTYLOPY = List.of(
			new Pole(2, 0), new Pole(-2, 0), new Pole(0, 2), new Pole(0, -2),
			new Pole(1, 1), new Pole(1, -1), new Pole(-1, 1), new Pole(-1, -1));

	private final List<Pole> przesuniecia;
	private final Random los;

	public RuchLosowy(List<Pole> przesuniecia, Random los) {
		this.przesuniecia = przesuniecia;
		this.los = los;
	}

	public static RuchLosowy naSasiedniePole() {
		return new RuchLosowy(SASIEDNIE_POLA, new Random());
	}

	public static RuchLosowy skokAntylopy() {
		return new RuchLosowy(SKOK_ANTYLOPY, new Random());
	}

	@Override
	public Pole wybierzCel(Zwierze zwierze, Swiat swiat) {
		while (true) {
			Pole cel = zwierze.getPolozenie().przesun(przesuniecia.get(los.nextInt(przesuniecia.size())));
			if (cel.wGranicach(swiat))
				return cel;
		}
	}
}
