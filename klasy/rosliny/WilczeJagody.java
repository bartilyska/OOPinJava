
public class WilczeJagody extends Roslina implements EfektPoZjedzeniu{
	public WilczeJagody(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 9999;
        inicjatywa = 0;
        oznaczenie = 'J';
        nazwa = "WilczeJagody";
        szansa_zasiania = 15;
    }

	public static BudowniczyOrganizmu<WilczeJagody> budowniczy()
	{
		return new BudowniczyOrganizmu<>(WilczeJagody::new);
	}
	@Override
	public void efektPoZjedzeniu(Organizm atakujacy)
	{
		swiat.usunOznaczenie(polozenie_x, polozenie_y);
		swiat.usunOrganizm(this);
	}
	@Override
	public void wstawMlode(int x, int y, Swiat swiat) {
		swiat.dodajOrganizm(new WilczeJagody(x, y, swiat));
	}
}
