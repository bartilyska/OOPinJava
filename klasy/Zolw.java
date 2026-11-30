import java.util.Random;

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
	@Override
	public void akcja()
	{
		
		int ruch_x[] = { 1,-1,0,0 };
		int ruch_y[] = { 0,0,-1,1 };
		boolean wykonano = false;
		while (wykonano == false && wiek > 0 )
		{
			Random rand = new Random();
			int losuj = rand.nextInt(4);
			int czyruch = rand.nextInt(4);
			int nowapoz_x = polozenie_x + ruch_x[losuj];
			int nowapoz_y = polozenie_y + ruch_y[losuj];
			if (czyruch < 3)
			{
				break;
			}
			else if (nowapoz_x >= 0 && nowapoz_y >= 0 && nowapoz_x < swiat.getRozmiar_x() && nowapoz_y < swiat.getRozmiar_y())
			{
				Organizm przeciwnik = swiat.coStoi(nowapoz_x, nowapoz_y);
				if (przeciwnik == null) //nic nie stoi tam
				{
					swiat.usunOznaczenie(polozenie_x, polozenie_y);
					polozenie_x = nowapoz_x;
					polozenie_y = nowapoz_y;
					swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie);
				}
				else
				{
					if (przeciwnik.getNazwa() == nazwa) //rozmnazanie
					{
						if (przeciwnik.getWiek() != 0)
							rozmnazanie();
					}
					else // walka
					{
						kolizja(przeciwnik);
					}
				}
				wykonano = true;
			}
		}
			wiek++;
	}
	@Override
	public void wstawMlode(int x, int y, Swiat swiat)
	{
		swiat.dodajOrganizm(new Zolw(x, y, swiat));
	}
}
