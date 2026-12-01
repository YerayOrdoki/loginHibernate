package nagusia;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import eredua.JPAUtil;
import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.LoginGertaera;

public class GertaerakSortu {

    public GertaerakSortu() {
    }

    private void createAndStoreLoginGertaera(Long id, String deskribapena, Date data) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            LoginGertaera gertaera = new LoginGertaera();
            gertaera.setId(id);
            gertaera.setDeskribapena(deskribapena);
            gertaera.setData(data);
            em.persist(gertaera);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private List<LoginGertaera> gertaerakZerrendatu() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            List<LoginGertaera> emaitza = em.createQuery("from LoginGertaera", LoginGertaera.class).getResultList();
            em.getTransaction().commit();
            return emaitza;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public static void main(String[] args) {
        GertaerakSortu e = new GertaerakSortu();

        // --- Aurreko instrukzioak (komentatuta) ---
        // e.createAndStoreErabiltzailea("Ane", "125", "ikaslea");
        // e.createAndStoreLoginGertaera("Ane", true, new Date());
        // e.createAndStoreLoginGertaera("Ane", false, new Date());
        // System.out.println("Gertaeren zerrenda:");
        // EntityManager em0 = JPAUtil.getEntityManager();
        // try {
        //     em0.getTransaction().begin();
        //     List<LoginGertaera> result = em0.createQuery("from LoginGertaera", LoginGertaera.class).getResultList();
        //     for (LoginGertaera ev : result) {
        //         System.out.println("Id: " + ev.getId() + " Deskribapena: " + ev.getDeskribapena()
        //                 + " Data: " + ev.getData() + " Login: " + ev.isLogin());
        //     }
        //     em0.getTransaction().commit();
        // } catch (Exception ex) {
        //     if (em0.getTransaction().isActive()) {
        //         em0.getTransaction().rollback();
        //     }
        //     throw ex;
        // } finally {
        //     em0.close();
        // }

        // --- Objektuen bizi-zikloa ---
        System.out.println("======================");
        System.out.println("Objektuen Bizi-Zikloa:");
        System.out.println("======================");

        Erabiltzailea u = new Erabiltzailea();
        u.setIzena("Nerea");
        u.setPasahitza("1234");
        u.setMota("irakaslea");
        System.out.println("new => TRANSIENT");
        e.printObjMemDB("Nerea bakarrik dago memorian eta ez DBan", u);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(u);
            System.out.println("persist => MANAGED");
            e.printObjMemDB("Nerea oraindik ez dago DBan commit egin ez delako", u);
            u.setPasahitza("1235");
            e.printObjMemDB("u.setPasahitza(\"1235\") exekutatu da, baina ez commit-a. Beraz, Nerea ez dago DBan", u);
            em.getTransaction().commit();
            System.out.println("close (commit) => DETACHED");
            e.printObjMemDB("Commit egin da, DBan ikusten dira aldaketak", u);
            u.setPasahitza("1236");
            e.printObjMemDB("u.setPasahitza(\"1236\") exekutatu da, baina objektua ez dago DBarekin konektatuta (detached)", u);
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } finally {
            em.close();
        }

        em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(u);
            em.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("persist => ERROREA: 'persist' horrekin objektu berdina berriz ere sartzen saiatzen da, eta gako-errorea sortuko da");
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            em.close();
        }

        em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(u);
            System.out.println("merge => MANAGED");
            e.printObjMemDB("orain objetua MANAGED egoeran dago, baina pasahitz berria ikusteko, lehenago commit egin behar da", u);
            em.getTransaction().commit();
            System.out.println("commit => DETACHED");
            e.printObjMemDB("\tcommit egin da, eta pasahitz berria ikusten da datu-basean", u);
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } finally {
        	
            em.close();
            e.getLoginGertaerak();
        }

        u.setPasahitza("1237");
        e.printObjMemDB("u.setPasahitza(\"1237\") ondo exekutatu da, baina objektua ez dago konektatuta datu-basearekin (detached)", u);

        em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            u = em.find(Erabiltzailea.class, u.getIzena());
            System.out.println("find => MANAGED");
            e.printObjMemDB("Berriz errekuperatu da erabiltzailea datu-basetik, baina pasahitzaren aldaketa galdu egin da", u);
            em.remove(u);
            System.out.println("remove => REMOVED");
            e.printObjMemDB("commit egin arte ez da objektua datu-basetik ezabatuko", u);
            em.getTransaction().commit();
            System.out.println("commit => DETACHED");
            e.printObjMemDB("commit egin da, objektua ez dago datu-basean baina bai memorian.", u);
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    private void createAndStoreLoginGertaera(String deskribapena, Date data) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            LoginGertaera gertaera = new LoginGertaera();
            gertaera.setDeskribapena(deskribapena);
            gertaera.setData(data);
            em.persist(gertaera);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void createAndStoreErabiltzailea(String izena, String pasahitza, String mota) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Erabiltzailea u = new Erabiltzailea();
            u.setIzena(izena);
            u.setPasahitza(pasahitza);
            u.setMota(mota);
            em.persist(u);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void createAndStoreLoginGertaera(String erabil, boolean login, Date data) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            TypedQuery<Erabiltzailea> q = em.createQuery(
                    "SELECT e FROM Erabiltzailea e WHERE e.izena = :erabiltzailea", Erabiltzailea.class);
            q.setParameter("erabiltzailea", erabil);
            List<Erabiltzailea> result = q.getResultList();
            if (!result.isEmpty()) {
                LoginGertaera lg = new LoginGertaera();
                lg.setErabiltzailea(result.get(0));
                lg.setLogin(login);
                lg.setData(data);
                em.persist(lg);
                em.getTransaction().commit();
            } else {
                System.out.println("Errorea: erabiltzailea ez da existitzen: " + erabil);
                em.getTransaction().rollback();
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void printObjMemDB(String azalpena, Erabiltzailea e) {
        System.out.print("\tMem:<" + e + "> DB:<" + GertaerakBerreskuratuJDBC.getErabiltzaileaJDBC(e) + "> =>");
        System.out.println(azalpena);
    }
    
    public List<LoginGertaera> getLoginGertaerak() {
        EntityManager em = JPAUtil.getEntityManager();
        List<LoginGertaera> result = new ArrayList<>();
        try {
            em.getTransaction().begin();
            result = em.createQuery("from LoginGertaera", LoginGertaera.class).getResultList();
            System.out.println("getLoginGertaerak() : " + result);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
        return result;
    }
    
}