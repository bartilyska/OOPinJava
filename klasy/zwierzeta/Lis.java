
public class Lis extends Zwierze{
	public Lis(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 3;
        inicjatywa = 7;
        oznaczenie = 'L';
        nazwa = "Lis";
    }

	public static BudowniczyOrganizmu<Lis> budowniczy()
	{
		return new BudowniczyOrganizmu<>(Lis::new);
	}
	{
		setStrategiaRuchu(new RuchOstrozny());
	}
	@Override
	public void wstawMlode(int x, int y, Swiat swiat){
		swiat.dodajOrganizm(new Lis(x, y, swiat));
	}
}
