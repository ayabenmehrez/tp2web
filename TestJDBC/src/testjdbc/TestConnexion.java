package testjdbc;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
public class TestConnexion {
public static void main(String[] args) throws Exception {
String url = "jdbc:mysql://localhost:3306/";
String user = "root";
String password = "root";
Class.forName("com.mysql.cj.jdbc.Driver");
try (Connection con =
DriverManager.getConnection(url, user, password);
Statement st = con.createStatement();
ResultSet rs = st.executeQuery(
"SELECT 1 AS resultat, VERSION() AS version")) {
if (rs.next() && rs.getInt("resultat") == 1) {
System.out.println("Connexion JDBC reussie !");
System.out.println("MySQL : " + rs.getString("version"));
System.out.println("SELECT 1 : OK");
}
}
}
}