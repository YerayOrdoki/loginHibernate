package eredua.domeinua;

import java.util.Date;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;

@NamedEntityGraph(
name = "LoginGertaera.erabiltzailearekin",
 attributeNodes = @NamedAttributeNode("erabiltzailea")
)
@Entity
public class LoginGertaera {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String deskribapena;
	private Date data;
	private boolean login;

	@ManyToOne(targetEntity = Erabiltzailea.class, cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
	private Erabiltzailea erabiltzailea;

	public LoginGertaera() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDeskribapena() {
		return deskribapena;
	}

	public void setDeskribapena(String deskribapena) {
		this.deskribapena = deskribapena;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public boolean isLogin() {
		return login;
	}

	public void setLogin(boolean login) {
		this.login = login;
		if (erabiltzailea != null) {
			if (login) {
				this.deskribapena = erabiltzailea.getIzena() + "k ongi egin du logina";
			} else {
				this.deskribapena = erabiltzailea.getIzena() + " login egiten saiatu da";
			}
		}
	}

	public Erabiltzailea getErabiltzailea() {
		return erabiltzailea;
	}

	public void setErabiltzailea(Erabiltzailea erabiltzailea) {
		this.erabiltzailea = erabiltzailea;
	}

	@Override
	public String toString() {
		return id + "/" + deskribapena + "/" + data + "/" + erabiltzailea + "/" + login;
	}
}