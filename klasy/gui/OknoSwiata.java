import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public class OknoSwiata
{
	private final Swiat swiat;
	private final SterowanieSwiata sterowanie;
	private ArrayList<String> logi = new ArrayList<>();

	private JFrame frame = new JFrame("Bartosz Lyskanowski 198051");
	private JPanel mapa = new JPanel();
	private JPanel zdarzenia = new JPanel();
	private JTextArea logi_plansza = new JTextArea();
	private JPanel panel_na_sterowanie = new JPanel();
	private JButton[][] pola;
	private JButton[] guziki_sterowania;

	public OknoSwiata(Swiat swiat)
	{
		this.swiat = swiat;
		this.sterowanie = new SterowanieSwiata(swiat, this);
		swiat.getZrodloZdarzen().dodajObserwatora(new DziennikZdarzen(logi));

		int ROZMIARX=1100,ROZMIARY=800;
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(ROZMIARX,ROZMIARY);
		frame.setLayout(new BorderLayout());
		frame.setVisible(true);
		frame.setFocusable(true);
		frame.addKeyListener(sterowanie);

		logi_plansza.setBackground(Color.BLACK);
		logi_plansza.setFont(new Font(Font.SANS_SERIF, Font.BOLD,10));
		logi_plansza.setForeground(Color.WHITE);
		logi_plansza.setOpaque(true);
		logi_plansza.setFocusable(false);
		logi_plansza.setLineWrap(true);
		logi_plansza.setWrapStyleWord(true);

		panel_na_sterowanie.setLayout(new GridLayout(1, 4));
		panel_na_sterowanie.setBackground(Color.gray);
		panel_na_sterowanie.setPreferredSize(new Dimension(220,120));

		zdarzenia.setLayout(new BorderLayout());
		zdarzenia.setPreferredSize(new Dimension(300,400));

		utworzPola();
		guziki_sterowania = new JButton[3];
		panel_na_sterowanie.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
		for(int i=0;i<3; i++)
		{
			guziki_sterowania[i] = new JButton();
			guziki_sterowania[i].setPreferredSize(new Dimension(120, 50));
			panel_na_sterowanie.add(guziki_sterowania[i]);
			guziki_sterowania[i].setFont(new Font(Font.DIALOG, Font.BOLD,13));
			guziki_sterowania[i].setFocusable(false);
			guziki_sterowania[i].setBackground(Color.decode("#6441A5"));
			guziki_sterowania[i].setForeground(Color.CYAN);
		}

		guziki_sterowania[0].setText("Zapisz");
		guziki_sterowania[1].setText("Wczytaj");
		guziki_sterowania[2].setText("Moc");
		guziki_sterowania[0].addActionListener(e -> sterowanie.zapiszDoPliku());
		guziki_sterowania[1].addActionListener(e -> sterowanie.wczytZPliku());
		guziki_sterowania[2].addActionListener(e -> sterowanie.uzyjMocy());

		zdarzenia.add(logi_plansza);
		frame.add(panel_na_sterowanie,BorderLayout.SOUTH);
		frame.add(zdarzenia,BorderLayout.EAST);
		frame.add(mapa,BorderLayout.CENTER);
	}
	private void utworzPola()
	{
		int rozmiar_x = swiat.getRozmiar_x();
		int rozmiar_y = swiat.getRozmiar_y();
		mapa.removeAll();
		mapa.setLayout(new GridLayout(rozmiar_y,rozmiar_x));
		mapa.setBackground(Color.DARK_GRAY);
		mapa.setPreferredSize(new Dimension(500,500));
		pola = new JButton[rozmiar_y][];
		for(int i=0;i<rozmiar_y; i++)
		{
			pola[i] = new JButton[rozmiar_x];
			for(int j=0; j<rozmiar_x; j++)
			{
				int x = j, y = i;
				pola[i][j] = new JButton();
				mapa.add(pola[i][j]);
				pola[i][j].setFont(new Font(Font.DIALOG, Font.BOLD,13));
				pola[i][j].setFocusable(false);
				pola[i][j].setBackground(new Color(58,39,27));
				pola[i][j].addActionListener(e -> sterowanie.kliknietoPole(x, y));
				pola[i][j].setText("");
			}
		}
	}
	public void odswiez()
	{
		aktualizujFrame();
		wypiszLogiIUsun();
	}
	public void poWczytaniu()
	{
		utworzPola();
		logi.add("Wczytano z pliku");
		wypiszLogiIUsun();
		aktualizujFrame();
	}
	public void aktualizujFrame()
	{
		for (int i = 0; i < swiat.getRozmiar_y(); i++)
		{
			for (int j = 0; j < swiat.getRozmiar_x(); j++)
			{
				if(swiat.getOznaczenie(j, i)=='.')
				{
					pola[i][j].setBackground(new Color(58,39,27)); //czyszczenie po rundzie
					pola[i][j].setText("");
				}
			}
		}
		aktualizujPrzyciskMocy();
		for (Organizm org : swiat.getOrganizmy())
		{
			dodajOrganizmNaWidocznaPlansze(org);
		}
	}
	public void aktualizujPrzyciskMocy()
	{
		guziki_sterowania[2].setEnabled(swiat.getCooldownMoc()==0);
	}
	public void dodajOrganizmNaWidocznaPlansze(Organizm org)
	{
		pola[org.getPolozenie_y()][org.getPolozenie_x()].setText(org.getOznacznie()+"");
		if(org instanceof Wilk)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.LIGHT_GRAY);
		else if(org instanceof Owca)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.WHITE);
		else if(org instanceof Lis)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.ORANGE);
		else if(org instanceof Zolw)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.decode("#006400"));
		else if(org instanceof Antylopa)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.decode("#D3B683"));
		else if(org instanceof Czlowiek)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.decode("#FFE5B4"));
		else if(org instanceof Trawa)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.decode("#90ee90"));
		else if(org instanceof Mlecz)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.YELLOW);
		else if(org instanceof Guarana)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.RED);
		else if(org instanceof WilczeJagody)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.BLACK);
		else if(org instanceof BarszczSosnowskiego)
			pola[org.getPolozenie_y()][org.getPolozenie_x()].setBackground(Color.decode("#E1D9D1"));
	}
	public void dodajLog(String log)
	{
		logi.add(log);
	}
	public void wyczyscLogi()
	{
		logi.clear();
		logi_plansza.setText("");
	}
	public void wypiszLogiIUsun()
	{
		wypiszLogi();
		logi.clear();
	}
	public void wypiszLogi()
	{
		logi_plansza.setText("");
		for (int i = 0; i < logi.size(); i++)
		{
			logi_plansza.append(logi.get(i)+"\n");
		}
	}
}
