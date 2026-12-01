package nagusia;

import eredua.JPAUtil;
import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.LoginGertaera;
import eredua.domeinua.Makina;
import eredua.domeinua.Pertsona;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.*;

public class GertaerakDataAccess {

	public GertaerakDataAccess() {
	}

	public boolean login(String izena, String pasahitza, String mota) {
		EntityManager em = JPAUtil.getEntityManager();
		boolean result = true;
		try {
			em.getTransaction().begin();
			TypedQuery<Erabiltzailea> q = em
					.createQuery("select e from Erabiltzailea e where e.izena = :erabiltzaileaIzena "
							+ "and e.pasahitza = :pasahitza and e.mota = :mota", Erabiltzailea.class);
			q.setParameter("erabiltzaileaIzena", izena);
			q.setParameter("pasahitza", pasahitza);
			q.setParameter("mota", mota);
			q.getSingleResult();
			em.getTransaction().commit();
		} catch (NoResultException empty) {
			result = false;
		} catch (Exception e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			result = false;
			System.out.println("Errorea erabiltzailea errekuperatzean: " + e.getMessage());
		} finally {
			em.close();
		}
		return result;
	}

	public Erabiltzailea createAndStoreErabiltzailea(String izena, String pasahitza, String mota) {
		EntityManager em = JPAUtil.getEntityManager();
		Erabiltzailea e = new Erabiltzailea();
		try {
			em.getTransaction().begin();
			e.setIzena(izena);
			e.setPasahitza(pasahitza);
			e.setMota(mota);
			em.persist(e);
			em.getTransaction().commit();
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
		return e;
	}

	public LoginGertaera createAndStoreLoginGertaera(String erabiltzailea, boolean login, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		LoginGertaera e = new LoginGertaera();
		try {
			em.getTransaction().begin();
			Erabiltzailea erab = em.find(Erabiltzailea.class, erabiltzailea);
			if (erab == null) {
				throw new IllegalArgumentException(erabiltzailea);
			}
			e.setErabiltzailea(erab);
			e.setLogin(login);
			e.setData(data);
			em.persist(e);
			em.getTransaction().commit();
		} catch (Exception ex) {
			System.out.println("Errorea: erabiltzailea ez da existitzen: " + ex.toString());
			e = null;
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
		} finally {
			em.close();
		}
		return e;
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

	public List<Erabiltzailea> getErabiltzaileak() {
		EntityManager em = JPAUtil.getEntityManager();
		List<Erabiltzailea> result = new ArrayList<>();
		try {
			em.getTransaction().begin();
			result = em.createQuery("from Erabiltzailea", Erabiltzailea.class).getResultList();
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

	public List<LoginGertaera> getLoginGertaerakv1(Erabiltzailea erab) {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<>();
		try {
			em.getTransaction().begin();
			TypedQuery<LoginGertaera> q = em.createQuery(
					"SELECT lg FROM LoginGertaera lg JOIN FETCH lg.erabiltzailea e WHERE e.izena = :izena",
					LoginGertaera.class);
			q.setParameter("izena", erab.getIzena());
			result = q.getResultList();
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

	public List<LoginGertaera> getLoginGertaerakv2(Erabiltzailea erab) {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<>();
		try {
			em.getTransaction().begin();
			TypedQuery<LoginGertaera> q = em.createQuery(
					"SELECT lg FROM LoginGertaera lg JOIN FETCH lg.erabiltzailea WHERE lg.erabiltzailea.izena = :izena",
					LoginGertaera.class);
			q.setParameter("izena", erab.getIzena());
			result = q.getResultList();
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

	public List<LoginGertaera> getLoginGertaerakv3(Erabiltzailea erab) {
		EntityManager em = JPAUtil.getEntityManager();
		List<LoginGertaera> result = new ArrayList<>();
		try {
			em.getTransaction().begin();
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<LoginGertaera> cq = cb.createQuery(LoginGertaera.class);
			Root<LoginGertaera> lg = cq.from(LoginGertaera.class);
			lg.fetch("erabiltzailea");
			cq.select(lg).where(cb.equal(lg.get("erabiltzailea").get("izena"), erab.getIzena()));
			result = em.createQuery(cq).getResultList();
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

	public void deleteErabiltzailea(String izena) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Erabiltzailea erab = em.find(Erabiltzailea.class, izena);
			if (erab != null) {
				em.remove(erab);
			}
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

	// 4.3 / 4.4: erabiltzaileari ez zaio gertaerarik gehitzen memorian; lg bakarrik
	// gordetzen da
	public Erabiltzailea createAndStoreErabiltzaileaLoginGertaeraBatekin(String izena, String pasahitza, String mota,
			boolean login, Date data) {
		EntityManager em = JPAUtil.getEntityManager();
		Erabiltzailea e = new Erabiltzailea();
		try {
			em.getTransaction().begin();
			e.setIzena(izena);
			e.setPasahitza(pasahitza);
			e.setMota(mota);
			LoginGertaera lg = new LoginGertaera();
			lg.setErabiltzailea(e);
			lg.setLogin(login);
			lg.setData(data);
			// HashSet gs = new HashSet();
			// gs.add(lg);
			// e.setGertaerak(gs);
			// em.persist(e);
			em.persist(lg);
			em.getTransaction().commit();
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
		return e;
	}

	// 4.4
	public Erabiltzailea getErabiltzailea(String erabiltzaileaIzena) {
		EntityManager em = JPAUtil.getEntityManager();
		Erabiltzailea result = null;
		try {
			em.getTransaction().begin();
			TypedQuery<Erabiltzailea> q = em.createQuery(
					"select e from Erabiltzailea e where e.izena= :erabiltzaileaIzena", Erabiltzailea.class);
			q.setParameter("erabiltzaileaIzena", erabiltzaileaIzena);
			result = q.getSingleResult();
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			System.out.println("Errorea erabiltzailea errekuperatzean: " + e.getMessage());
		} finally {
			em.close();
		}
		return result;
	}

	public static void main(String[] args) {
		/*
		 * GertaerakDataAccess e = new GertaerakDataAccess();
		 * System.out.println("Gertaeren sorkuntza:");
		 * e.createAndStoreErabiltzailea("Ane", "125", "ikaslea");
		 * e.createAndStoreLoginGertaera("Ane", true, new Date());
		 * e.createAndStoreLoginGertaera("Ane", false, new Date());
		 * e.createAndStoreErabiltzailea("Kepa", "126", "ikaslea");
		 * e.createAndStoreLoginGertaera("Kepa", true, new Date());
		 * e.createAndStoreLoginGertaera("Kepa", false, new Date()); /* // 3.1
		 * List<Erabiltzailea> er = e.getErabiltzaileak();
		 * System.out.println("3.1 => Erabiltzaileak:" + er); List<LoginGertaera> lg =
		 * e.getLoginGertaerak(); System.out.println("3.1 => Login Gertaerak: " + lg);
		 * 
		 * // 3.3 Erabiltzailea erab = er.get(0); List<LoginGertaera> lg1 =
		 * e.getLoginGertaerakv1(erab); System.out.println("3.3.1 => " + erab.getIzena()
		 * + "ren Login Gertaerak: " + lg1); List<LoginGertaera> lg2 =
		 * e.getLoginGertaerakv2(erab); System.out.println("3.3.2 => " + erab.getIzena()
		 * + "ren Login Gertaerak: " + lg2); List<LoginGertaera> lg3 =
		 * e.getLoginGertaerakv3(erab); System.out.println("3.3.3 => " + erab.getIzena()
		 * + "ren Login Gertaerak: " + lg3);
		 * 
		 * // 3.4 System.out.println("3.4 => " + erab.getGertaerak());
		 * 
		 * // 4.1 LoginGertaera lgAne = e.createAndStoreLoginGertaera("Ane", true,
		 * null); System.out.println("4.1 => " + lgAne); LoginGertaera lgEzezaguna =
		 * e.createAndStoreLoginGertaera("Ezezaguna", true, new Date());
		 * System.out.println("4.1 => " + lgEzezaguna);
		 * 
		 * // 4.2 e.createAndStoreErabiltzailea("Nekane", "127", "ikaslea");
		 * e.createAndStoreLoginGertaera("Nekane", true, new Date());
		 * System.out.println("4.2.1 => " + e.getLoginGertaerak());
		 * e.deleteErabiltzailea("Nekane"); System.out.println("4.2.2 => " +
		 * e.getLoginGertaerak());
		 * 
		 * // 4.3 Erabiltzailea peru =
		 * e.createAndStoreErabiltzaileaLoginGertaeraBatekin("Peru", "128", "ikaslea",
		 * true, new Date()); System.out.println("4.3.3 => Erabiltzailea: " + peru +
		 * " Bere gertaerak: " + peru.getGertaerak()); System.out.println("4.3.3 => " +
		 * e.getLoginGertaerak());
		 * 
		 * // 4.4 erab = peru; System.out.println("4.4 => Erabiltzailea: " + erab);
		 * System.out.println("4.4.1 => " + erab.getGertaerak()); erab =
		 * e.getErabiltzailea("Peru"); System.out.println("4.4.2 => " +
		 * erab.getGertaerak());
		 * 
		 * EntityManager em = JPAUtil.getEntityManager(); LoginGertaera lg5; try {
		 * em.getTransaction().begin(); //
		 * System.out.println("5.1 => find(LoginGertaera.class,1L) => "); // lg5 =
		 * em.find(LoginGertaera.class, 1L); EntityGraph<?> graph =
		 * em.getEntityGraph("LoginGertaera.erabiltzailearekin"); Map<String, Object>
		 * propietateak = new HashMap<>();
		 * propietateak.put("javax.persistence.fetchgraph", graph); /*
		 * System.out.println("5.1 => find(LoginGertaera.class,1L,propietateak) => ");
		 * lg5 = em.find(LoginGertaera.class, 1L, propietateak);
		 * 
		 * System.out.println("5.2 => getErabiltzailea().getMota() => ");
		 * System.out.println(lg5.getErabiltzailea().getMota());
		 * 
		 * System.out.println(
		 * "5.1 => SELECT DISTINCT e FROM LoginGertaera e LEFT JOIN FETCH e.erabiltzailea u LEFT JOIN FETCH u.gertaerak WHERE e.id = :id"
		 * ); lg5 = em.createQuery("SELECT DISTINCT e FROM LoginGertaera e " +
		 * "LEFT JOIN FETCH e.erabiltzailea u " + "LEFT JOIN FETCH u.gertaerak " +
		 * "WHERE e.id = :id", LoginGertaera.class).setParameter("id", 1L)
		 * .getSingleResult();
		 * System.out.println("5.2 => getErabiltzailea().getMota() => ");
		 * System.out.println(lg5.getErabiltzailea().getMota());
		 * em.getTransaction().commit(); } catch (Exception ex) { if
		 * (em.getTransaction().isActive()) { em.getTransaction().rollback(); }
		 * System.out.println("Errorea: " + ex.getMessage()); } finally { em.close(); }
		 */
		/*
		 * GertaerakDataAccess e = new GertaerakDataAccess(); EntityManager em =
		 * JPAUtil.getEntityManager(); try { em.getTransaction().begin(); Erabiltzailea
		 * e1 = new Erabiltzailea(); e1.setIzena("Mikel"); e1.setPasahitza("125");
		 * e1.setMota("ikaslea"); Erabiltzailea e2 = new Erabiltzailea();
		 * e2.setIzena("Maider"); e2.setPasahitza("126"); e2.setMota("ikaslea");
		 * 
		 * Makina m1 = new Makina(); m1.setKodea(1); m1.setIzena("Etxea");
		 * 
		 * Makina m2 = new Makina(); m2.setKodea(2); m2.setIzena("Lana");
		 * 
		 * Set<Makina> ms = new HashSet<Makina>(); ms.add(m1); ms.add(m2);
		 * 
		 * Set<Erabiltzailea> es = new HashSet<Erabiltzailea>(); es.add(e1); es.add(e2);
		 * 
		 * e1.setMakinak(ms); e2.setMakinak(ms); m1.setErabiltzaileak(es);
		 * m2.setErabiltzaileak(es);
		 * 
		 * em.persist(e1); em.persist(e2); em.persist(m1); em.persist(m2);
		 * 
		 * em.getTransaction().commit(); System.out.println("M1:<" + m1 + "," +
		 * m1.getErabiltzaileak() + ">"); System.out.println("M2:<" + m2 + "," +
		 * m2.getErabiltzaileak() + ">"); em = JPAUtil.getEntityManager();
		 * em.getTransaction().begin(); e1 = (Erabiltzailea)
		 * em.find(Erabiltzailea.class, "Mikel"); System.out.println("E1:<" + e1 + "," +
		 * e1.getMakinak() + ">"); e2 = (Erabiltzailea) em.find(Erabiltzailea.class,
		 * "Maider"); System.out.println("E2:<" + e2 + "," + e2.getMakinak() + ">");
		 * em.getTransaction().commit(); } catch (Exception ex) { if
		 * (em.getTransaction().isActive()) { em.getTransaction().rollback(); }
		 * System.out.println("Error: " + ex.getMessage()); } finally { em.close(); }
		 */
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Erabiltzailea e3 = new Erabiltzailea();
			e3.setIzena("Koldo");
			e3.setPasahitza("125");
			e3.setMota("ikaslea");
			Pertsona p1 = new Pertsona();
			p1.setTelefonoa("943112233");
			e3.setPertsona(p1);
			p1.setErabiltzailea(e3);
			em.persist(e3);
			em.persist(p1);
			em.getTransaction().commit();
			System.out.println("P:<" + e3.getPertsona() + "> E:<" + e3.getPertsona().getErabiltzailea() + ">");
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			System.out.println("Errorea : " + ex.getMessage());
		} finally {
			em.close();
		}

	}
}