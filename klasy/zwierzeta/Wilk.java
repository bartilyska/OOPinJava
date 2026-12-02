
public class Wilk extends Zwierze{
	public Wilk(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 9;
        inicjatywa = 5;
        oznaczenie = 'W';
        nazwa = "Wilk";
    }

	public static BudowniczyOrganizmu<Wilk> budowniczy()
	{
		return new BudowniczyOrganizmu<>(Wilk::new);
	}

	@Override
	public void wstawMlode(int x, int y, Swiat swiat) {
		swiat.dodajOrganizm(new Wilk(x, y, swiat));
	}
}
