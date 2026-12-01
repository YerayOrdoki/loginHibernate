package eredua.domeinua;

import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Erabiltzailea {

	@Id
	private String izena;
	private String pasahitza;
	private String mota;

	@OneToMany(targetEntity = LoginGertaera.class, mappedBy = "erabiltzailea", cascade = { CascadeType.REMOVE,
			CascadeType.PERSIST }, fetch = FetchType.EAGER)
	private List<LoginGertaera> gertaerak;

	@ManyToMany(mappedBy = "erabiltzaileak")
	private Set<Makina> makinak;

	@OneToOne(mappedBy = "erabiltzailea")
	private Pertsona pertsona;

	public Pertsona getPertsona() {
		return pertsona;
	}

	public void setPertsona(Pertsona pertsona) {
		this.pertsona = pertsona;
	}

	public Set<Makina> getMakinak() {
		return makinak;
	}

	public void setMakinak(Set<Makina> makinak) {
		this.makinak = makinak;
	}

	public Erabiltzailea() {
	}

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public String getPasahitza() {
		return pasahitza;
	}

	public void setPasahitza(String pasahitza) {
		this.pasahitza = pasahitza;
	}

	public String getMota() {
		return mota;
	}

	public void setMota(String mota) {
		this.mota = mota;
	}

	public List<LoginGertaera> getGertaerak() {
		return gertaerak;
	}

	public void setGertaerak(List<LoginGertaera> gertaerak) {
		this.gertaerak = gertaerak;
	}

	@Override
	public String toString() {
		return izena + "/" + pasahitza + "/" + mota;
	}
}