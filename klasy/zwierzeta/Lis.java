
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

	public Lis(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) {
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	{
		setStrategiaRuchu(new RuchOstrozny());
	}
	@Override
	public void wstawMlode(int x, int y, Swiat swiat){
		swiat.dodajOrganizm(new Lis(x, y, swiat));
	}
}
