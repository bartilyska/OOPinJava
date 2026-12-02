
public class Owca extends Zwierze{
	public Owca(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 4;
        inicjatywa = 4;
        oznaczenie = 'O';
        nazwa = "Owca";
    }

	public static BudowniczyOrganizmu<Owca> budowniczy()
	{
		return new BudowniczyOrganizmu<>(Owca::new);
	}

	@Override
	public void wstawMlode(int x, int y, Swiat swiat) {
		swiat.dodajOrganizm(new Owca(x, y, swiat));
	}
}
