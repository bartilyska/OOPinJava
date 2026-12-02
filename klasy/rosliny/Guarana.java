
public class Guarana extends Roslina implements EfektPoZjedzeniu{
	public Guarana(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 0;
        inicjatywa = 0;
        oznaczenie = 'G';
        nazwa = "Guarana";
        szansa_zasiania = 15;
    }

	public static BudowniczyOrganizmu<Guarana> budowniczy()
	{
		return new BudowniczyOrganizmu<>(Guarana::new);
	}
	@Override
	public void efektPoZjedzeniu(Organizm atakujacy)
	{
		atakujacy.setSila(atakujacy.getSila() + 3);
	}
	@Override
	public void wstawMlode(int x, int y, Swiat swiat) {
		swiat.dodajOrganizm(new Guarana(x, y, swiat));
	}
}
