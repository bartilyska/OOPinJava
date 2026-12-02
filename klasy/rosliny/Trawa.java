
public class Trawa extends Roslina{
	
	public Trawa(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 0;
        inicjatywa = 0;
        oznaczenie = 'T';
        nazwa = "Trawa";
        szansa_zasiania = 15;
    }

	public static BudowniczyOrganizmu<Trawa> budowniczy()
	{
		return new BudowniczyOrganizmu<>(Trawa::new);
	}
	
	@Override
	public void wstawMlode(int x, int y, Swiat swiat) {
		swiat.dodajOrganizm(new Trawa(x, y, swiat));
	}
}
