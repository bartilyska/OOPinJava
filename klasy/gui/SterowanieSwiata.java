import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import javax.swing.JOptionPane;

public class SterowanieSwiata implements KeyListener
{
	private final Swiat swiat;
	private final OknoSwiata okno;

	public SterowanieSwiata(Swiat swiat, OknoSwiata okno)
	{
		this.swiat = swiat;
		this.okno = okno;
	}
	@Override
	public void keyTyped(KeyEvent e)
	{
	}
	@Override
	public void keyPressed(KeyEvent e)
	{
		String kierunek="";
		switch(e.getKeyCode())
		{
		case KeyEvent.VK_LEFT:
			kierunek="lewo";
			break;
		case KeyEvent.VK_RIGHT:
			kierunek="prawo";
			break;
		case KeyEvent.VK_UP:
			kierunek="gora";
			break;
		case KeyEvent.VK_DOWN:
			kierunek="dol";
			break;
		}
		swiat.setKierunekCzlowieka(kierunek);
		if(!kierunek.isEmpty())
		{
			swiat.wykonajTure();
			okno.odswiez();
		}
	}
	@Override
	public void keyReleased(KeyEvent e)
	{
	}
	public void uzyjMocy()
	{
		if(swiat.getCooldownMoc()==0)
		{
			swiat.setCooldownMoc(10);
			okno.aktualizujPrzyciskMocy();
		}
	}
	public void zapiszDoPliku()
	{
		String nazwa = JOptionPane.showInputDialog("Podaj nazwe pliku do zapisu");
		try (PrintWriter zapis = new PrintWriter(nazwa))
		{
			PlikSwiata.zapisz(swiat, zapis);
			okno.dodajLog("Zapisano plansze do pliku");
			okno.wypiszLogi();
		}
		catch (IOException e)
		{
			System.err.println("Coś nie tak z plikiem " + e.getMessage());
		}
	}
	public void wczytZPliku()
	{
		String nazwapliku = JOptionPane.showInputDialog("Podaj nazwe pliku do zapisu");
		try (BufferedReader wczyt = new BufferedReader(new FileReader(nazwapliku)))
		{
			okno.wyczyscLogi();
			PlikSwiata.wczytaj(swiat, wczyt);
			okno.poWczytaniu();
		}
		catch (IOException e)
		{
			System.err.println("Cos nie tak z plikiem " + e.getMessage());
		}
	}
	public void kliknietoPole(int x, int y)
	{
		if (swiat.coStoi(x, y) != null)
			return;
		String[] wybor = {"Wilk", "Owca", "Lis", "Zolw", "Antylopa", "Trawa", "Mlecz", "Guarana", "WilczeJagody", "BarszczSosnowskiego"};
		int opcja = JOptionPane.showOptionDialog (null, "Co wstawic", "Dodaj organizm:",
				JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, wybor, wybor[0]);
		Organizm org;
		String log;
		switch(opcja)
		{
			case 0: org = new Wilk(x, y, swiat); log = "Dodano Wilka"; break;
			case 1: org = new Owca(x, y, swiat); log = "Dodano Owce"; break;
			case 2: org = new Lis(x, y, swiat); log = "Dodano Lisa"; break;
			case 3: org = new Zolw(x, y, swiat); log = "Dodano Zolwia"; break;
			case 4: org = new Antylopa(x, y, swiat); log = "Dodano Antylope"; break;
			case 5: org = new Trawa(x, y, swiat); log = "Dodano Trawe"; break;
			case 6: org = new Mlecz(x, y, swiat); log = "Dodano Mlecza"; break;
			case 7: org = new Guarana(x, y, swiat); log = "Dodano Guarane"; break;
			case 8: org = new WilczeJagody(x, y, swiat); log = "Dodano WilczeJagody"; break;
			case 9: org = new BarszczSosnowskiego(x, y, swiat); log = "Dodano BarszczSosnowskiego"; break;
			default: return;
		}
		swiat.dodajOrganizmNaPlansze(org);
		swiat.dodajOrganizm(org);
		okno.dodajOrganizmNaWidocznaPlansze(org);
		okno.dodajLog(log);
	}
}
