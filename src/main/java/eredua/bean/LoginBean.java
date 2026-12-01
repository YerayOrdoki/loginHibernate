package eredua.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.primefaces.event.SelectEvent;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.inject.Named;

@Named("login")
@ApplicationScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String izena;
    private String pasahitza;
    private Date data;

    private ErabiltzailearenMota mota;

    private static List<ErabiltzailearenMota> motak =
            new ArrayList<>();

    public LoginBean() {
    }

    public List<ErabiltzailearenMota> getMotak() {
        motak = new ArrayList<>();

        motak.add(new ErabiltzailearenMota(1, "ikaslea"));
        motak.add(new ErabiltzailearenMota(2, "irakaslea"));

        return motak;
    }

    public void setMotak(List<ErabiltzailearenMota> motak) {
        LoginBean.motak = motak;
    }

    public ErabiltzailearenMota getMota() {
        return mota;
    }

    public void setMota(ErabiltzailearenMota mota) {
        this.mota = mota;

        if (mota != null) {
            System.out.println(
                "Erabiltzailearen mota: "
                + mota.getKodea()
                + "/"
                + mota.getErabMota()
            );
        }
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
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

    public String egiaztatu() {
        FacesContext context = FacesContext.getCurrentInstance();

        if (izena == null || izena.isBlank()
                || pasahitza == null || pasahitza.isBlank()) {

            context.addMessage(
                null,
                new FacesMessage(
                    "Errorea: izena eta pasahitza sartu behar dira."
                )
            );

            return null;
        }

        if (izena.length() != pasahitza.length()) {
            context.addMessage(
                null,
                new FacesMessage(
                    "Errorea: izenaren eta pasahitzaren "
                    + "luzera desberdinak dira."
                )
            );

            return null;
        }

        if ("pirata".equals(izena)) {
            return "error";
        }

        return "ok";
    }

    public void onDateSelect(SelectEvent<?> event) {
        FacesContext.getCurrentInstance().addMessage(
            null,
            new FacesMessage(
                "Data aukeratua: " + event.getObject()
            )
        );
    }

    public void listener(AjaxBehaviorEvent event) {
        if (mota != null) {
            FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(
                    "Erabiltzailearen mota: "
                    + mota.getKodea()
                    + "/"
                    + mota.getErabMota()
                )
            );
        }
    }

    public static ErabiltzailearenMota getObject(String mota) {
        if (mota == null || motak == null) {
            return null;
        }

        for (ErabiltzailearenMota m : motak) {
            if (mota.equals(m.getErabMota())) {
                return m;
            }
        }

        return null;
    }
}