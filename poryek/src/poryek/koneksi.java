package poryek;

import java.sql.*;
import javax.swing.JOptionPane;
/**
 *
 * @author azmst
 */
public class koneksi {
    private String url="jdbc:mysql://localhost:3306/restoran";
    private String username_xampp = "root";
    private String password_xampp = "";
    private Connection con;
    
    public void connect(){
        try{
            con = DriverManager.getConnection(url, username_xampp, password_xampp);
            System.out.println("Koneksi Berhasil");
        } catch (Exception e){
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    public Connection getCon() {
        return con;
    }
    
}
