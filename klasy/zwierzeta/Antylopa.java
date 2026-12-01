import java.util.Random;
public class Antylopa extends Zwierze implements MozeUciec{
	public Antylopa(int polX, int polY, Swiat swiat)
	{
        super(polX, polY, swiat);
        wiek = 0;
        sila = 4;
        inicjatywa = 4;
        oznaczenie = 'A';
        nazwa = "Antylopa";
    }

	public Antylopa(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) {
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	@Override
	public boolean czyMozeUciec()
	{
		Random rand = new Random();
		int ucieczka = rand.nextInt(2);
		if (ucieczka == 0)
			return false;
		int ruch_x[] = { 1,-1,0,0 };
		int ruch_y[] = { 0,0,1,-1};
		for (int i = 0; i < 4; i++)
		{
			int nowapoz_x = polozenie_x + ruch_x[i];
			int nowapoz_y = polozenie_y + ruch_y[i];
			if (nowapoz_x >= 0 && nowapoz_y >= 0 && nowapoz_x < swiat.getRozmiar_x() && nowapoz_y < swiat.getRozmiar_y())
			{
				if (swiat.coStoi(nowapoz_x, nowapoz_y) == null) //nic nie stoi tam
					return true;
			}
		}
		return false;
	}
	@Override
	public void ucieczka(Organizm atakujacy)
	{
		int ruch_x[] = { 1,-1,0,0 };
		int ruch_y[] = { 0,0,1,-1 };//antylopa ucieka
		for (int i = 0; i < 4; i++)
		{
			int nowapoz_x = polozenie_x + ruch_x[i];
			int nowapoz_y = polozenie_y + ruch_y[i];
			if (nowapoz_x >= 0 && nowapoz_y >= 0 && nowapoz_x < swiat.getRozmiar_x() && nowapoz_y < swiat.getRozmiar_y())
			{
				if (swiat.coStoi(nowapoz_x, nowapoz_y) == null)
				{
					swiat.usunOznaczenie(atakujacy.getPolozenie_x(), atakujacy.getPolozenie_y());
					swiat.ustawOznaczenie(polozenie_x, polozenie_y, atakujacy.getOznacznie()); //ruszenie atakujacego i antylopy
					atakujacy.setPolozenie_x(polozenie_x);
					atakujacy.setPolozenie_y(polozenie_y);
					polozenie_x = nowapoz_x;
					polozenie_y = nowapoz_y;
					swiat.ustawOznaczenie(nowapoz_x, nowapoz_y, oznaczenie);
					zglos(Zdarzenie.miedzy(TypZdarzenia.UCIECZKA, this, atakujacy));
					break;
				}//musi znalezc jakies miejsce bo zostalo wczesniej sprawdzone w ifie
			}
		}
	}
	{
		setStrategiaRuchu(RuchLosowy.skokAntylopy());
	}
	public void wstawMlode(int x, int y, Swiat swiat)
	{
		swiat.dodajOrganizm(new Antylopa(x, y, swiat));
	}
}
