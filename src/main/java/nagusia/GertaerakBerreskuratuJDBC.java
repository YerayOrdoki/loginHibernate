package nagusia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import eredua.domeinua.Erabiltzailea;

public class GertaerakBerreskuratuJDBC {

	public static void main(String[] args) {

		String url = "jdbc:mariadb://localhost:3306/gertaerak";
		String erabiltzailea = "root";
		String pasahitza = "admin";

		String sql = "SELECT id, deskribapena, data " + "FROM LoginGertaera ORDER BY id";

		try (Connection konexioa = DriverManager.getConnection(url, erabiltzailea, pasahitza);

				Statement sententzia = konexioa.createStatement();

				ResultSet emaitza = sententzia.executeQuery(sql)) {
			System.out.println("Gertaerak JDBC bidez:");

			while (emaitza.next()) {
				System.out.println(emaitza.getLong("id") + " / " + emaitza.getString("deskribapena") + " / "
						+ emaitza.getTimestamp("data"));
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static String getErabiltzaileaJDBC(Erabiltzailea e) {
		Connection c;
		PreparedStatement s;
		ResultSet rs;
		try {
			Class.forName("org.mariadb.jdbc.Driver");
			c = DriverManager.getConnection("jdbc:mariadb://localhost/gertaerak", "root", "admin");
			s = c.prepareStatement("SELECT * FROM Erabiltzailea WHERE izena=?");
			s.setString(1, e.getIzena());
			rs = s.executeQuery();
			if (rs.next())
				return (String) (rs.getString("izena") + "/" + rs.getString("pasahitza") + "/" + rs.getString("MOTA"));
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return "--/--/--";
	}
}