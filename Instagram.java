import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import com.mysql.cj.xdevapi.Statement;

class Instagram {
	public static void main(String[] args) {
		Connection con = null;
		PreparedStatement stm = null;
		String url = "jdbc:mysql://localhost:3306/instagram";
		String un = "root";
		String pw = "Somu@2003";
		String query = "SELECT * FROM users WHERE username = ? AND password = ?";
		try {
		Class.forName("com.mysql.cj.jdbc.Driver");
		System.out.println("Loaded Successfully");
		
		con = DriverManager.getConnection(url,un,pw);
		System.out.println("Connection Established");
		stm = con.prepareStatement(query);
		while (true) {
		 Scanner sc = new Scanner(System.in);
         System.out.print("Enter your username: ");
 
         String inputUsername = sc.nextLine();
         System.out.print("Enter your password: ");
	     
         String inputPassword = sc.nextLine();
         stm.setString(1, inputUsername);
         stm.setString(2, inputPassword);

         ResultSet rs = stm.executeQuery();
		
         if (rs.next()) {
             System.out.println("Logged in successfully!");
         } else {
             System.out.println("Entered username or password is wrong..!");
         }
		}
		}
		
		catch(Exception e){
			e.printStackTrace();
		}
		finally {
			try {
				con.close();
			}
			catch(SQLException e) {
				e.printStackTrace();
			}
			try {
				stm.close();
			}
			catch(SQLException e) {
				e.printStackTrace();
			}
		}
	}
}
