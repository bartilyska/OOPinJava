
public class Zolw extends Zwierze implements OdbijaAtak{
	public Zolw(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 2;
        inicjatywa = 1;
        oznaczenie = 'Z';
        nazwa = "Zolw";
    }

	public Zolw(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) {
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	@Override
	public boolean czyOdbilAtak(Organizm atakujacy)
	{
		if (atakujacy.getSila() < 5)
			return true;
		else return false;
	}
	{
		setStrategiaRuchu(new RuchZolwia());
	}
	@Override
	public void wstawMlode(int x, int y, Swiat swiat)
	{
		swiat.dodajOrganizm(new Zolw(x, y, swiat));
	}
}
