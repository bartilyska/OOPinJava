
abstract public class Zwierze extends Organizm{
	private StrategiaRuchu strategiaRuchu = RuchLosowy.naSasiedniePole();

	public Zwierze(int polX, int polY, Swiat swiat) {
        super(polX, polY, swiat);
    }

	public Zwierze(int polx, int poly, int sila, int inicjatywa, char ozn, int wiek, String nazwa, Swiat swiat,boolean zyje) {
        super(polx, poly, sila, inicjatywa,ozn, wiek, nazwa, swiat,zyje);
    }
	public StrategiaRuchu getStrategiaRuchu()
	{
		return strategiaRuchu;
	}
	public void setStrategiaRuchu(StrategiaRuchu strategiaRuchu)
	{
		this.strategiaRuchu = strategiaRuchu;
	}
	@Override
	public void akcja()
	{
		if (wiek > 0)
		{
			Pole cel = strategiaRuchu.wybierzCel(this, swiat);
			if (cel != null)
				wejdzNaPole(cel);
		}
		wiek++;
	}
	private void wejdzNaPole(Pole cel)
	{
		Organizm przeciwnik = swiat.coStoi(cel.x(), cel.y());
		if (przeciwnik == null) //nic nie stoi tam (lub organizm trup)
		{
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			polozenie_x = cel.x();
			polozenie_y = cel.y();
			swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie);
		}
		else if (przeciwnik.getNazwa() == nazwa) //rozmnazanie zawsze tam bedzie ten zyjacy
		{
			if (przeciwnik.getWiek() != 0)
				rozmnazanie();
		}
		else // walka
		{
			kolizja(przeciwnik);
		}
	}
	public void kolizja(Organizm broniacy)
	{
		if (broniacy instanceof OdbijaAtak obronca && obronca.czyOdbilAtak(this))
		{
			zglos(Zdarzenie.miedzy(TypZdarzenia.ODBICIE_ATAKU, this, broniacy));
		}
		else if (broniacy instanceof MozeUciec uciekinier && uciekinier.czyMozeUciec())
		{
			uciekinier.ucieczka(this);
		}
		else if (sila >= broniacy.getSila()) //atakujacy zajmie pozycje broniacego broniacy umiera (atakujacy to zawsze this)
		{
			zglos(Zdarzenie.miedzy(TypZdarzenia.WYGRANA_WALKA, this, broniacy));
			wywolajEfektPoZjedzeniu(broniacy);//this to atakujacy ktoremu trzeba zwiekszyc sile jak to guarana
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			polozenie_x=broniacy.getPolozenie_x();
			polozenie_y=broniacy.getPolozenie_y();
			swiat.ustawOznaczenie(polozenie_x, polozenie_y, oznaczenie); //czyli broniacego zostanie nadpisane
			swiat.usunOrganizm(broniacy);
		}
		else //broniacy wygral broniacy zostaje na swoim
		{
			zglos(Zdarzenie.miedzy(TypZdarzenia.PRZEGRANA_WALKA, this, broniacy));
			wywolajEfektPoZjedzeniu(broniacy); //zabicie sie jagod i barszczu
			swiat.usunOznaczenie(polozenie_x, polozenie_y);
			swiat.usunOrganizm(this);
		}
	}
	private void wywolajEfektPoZjedzeniu(Organizm zjadany)
	{
		if (zjadany instanceof EfektPoZjedzeniu efekt)
			efekt.efektPoZjedzeniu(this);
	}
	public void rozmnazanie()
	{
		int kierunekx[] = { 1,-1,0,0,1,-1,-1,1 };
		int kieruneky[] = { 0,0,1,-1,-1,1,-1,1 }; //mozliwe miejsca by wstawic
		boolean czy_rozmnozono = false;
		for (int i = 0; i < 8; i++)
		{
			int dziecko_x = polozenie_x + kierunekx[i];
			int dziecko_y = polozenie_y + kieruneky[i];
			if (dziecko_x >= 0 && dziecko_y >= 0 && dziecko_x < swiat.getRozmiar_x() && dziecko_y < swiat.getRozmiar_y()
				&& swiat.coStoi(dziecko_x, dziecko_y)==null) //mozna wtedy postawic
			{
				wstawMlode(dziecko_x, dziecko_y,swiat);
				swiat.ustawOznaczenie(dziecko_x, dziecko_y, oznaczenie);
				czy_rozmnozono = true;
				zglos(Zdarzenie.wlasne(TypZdarzenia.ROZMNOZENIE, this));
				break;
			}
		}
	}
}
