import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

class LisTest {

	@Test
	void nieWchodziNaPoleSilniejszego() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		when(swiat.coStoi(1, 0)).thenReturn(new Wilk(1, 0, swiat));
		when(swiat.coStoi(0, 1)).thenReturn(new Wilk(0, 1, swiat));
		Lis lis = new Lis(0, 0, swiat);
		lis.wiek = 1;

		lis.akcja();

		assertEquals(0, lis.getPolozenie_x());
		assertEquals(0, lis.getPolozenie_y());
		assertEquals(2, lis.getWiek());
		verify(swiat, never()).usunOrganizm(any());
	}

	@Test
	void atakujeSlabszego() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Trawa trawa = new Trawa(1, 0, swiat);
		when(swiat.coStoi(1, 0)).thenReturn(trawa);
		when(swiat.coStoi(0, 1)).thenReturn(new Wilk(0, 1, swiat));
		Lis lis = new Lis(0, 0, swiat);
		lis.wiek = 1;

		lis.akcja();

		assertEquals(1, lis.getPolozenie_x());
		assertEquals(0, lis.getPolozenie_y());
		verify(swiat).usunOrganizm(trawa);
	}

	@Test
	void noworodekSieNieRusza() {
		Swiat swiat = SwiatAtrapa.pusty(10, 10);
		Lis lis = new Lis(5, 5, swiat);

		lis.akcja();

		assertEquals(5, lis.getPolozenie_x());
		assertEquals(5, lis.getPolozenie_y());
		assertEquals(1, lis.getWiek());
	}
}
