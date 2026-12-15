 /*===================================================
Saya Nadzalla Diva Asmara Sutedja mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah
Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya maka saya
tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.

   + Filename : DB.java
   + Programer : Nadzalla Diva Asmara Sutedja
   + Date : 2025-12-10
   + Email : nadzallad@upi.edu
   + Deskripsi : package for data access
  ==================================================*/

package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


/**
 DB class is responsible for:
 + Establishing a connection to the MySQL database
 + Executing SELECT queries (createQuery)
 + Executing INSERT/UPDATE/DELETE queries (createUpdate)
 + Providing access to the ResultSet (getResult)
 + Closing active statements, results, and connections
 */
public class DB {
   //connection adress to MySQL database ( tbenefit)
   private String ConAddress = "jdbc:mysql://localhost:3306/tbenefit?user=root&password=";
   private Statement stmt = null;
   private ResultSet rs = null;
   private Connection conn = null;
 
   //constructor 
   public DB() throws Exception, SQLException {
      try {
         Class.forName("com.mysql.cj.jdbc.Driver");
         conn = DriverManager.getConnection(ConAddress);
         conn.setTransactionIsolation(conn.TRANSACTION_READ_UNCOMMITTED);
      } 
      catch (SQLException es) {
         throw es;
      }
   }

   //execute a select query
   public void createQuery(String Query) throws Exception, SQLException {
      try {
         stmt = conn.createStatement();
         rs = stmt.executeQuery(Query);
         if (stmt.execute(Query)) {
            rs = stmt.getResultSet();
         }

      } catch (SQLException es) {
         throw es;
      }
   }

   //execute an insert, update, or delete query
   public void createUpdate(String Query) throws Exception {
      try {
         stmt = conn.createStatement();
         stmt.executeUpdate(Query);
      } catch (SQLException es) {
         throw es;
      }
   }

   //returns the result of the previous query 
   public ResultSet getResult() throws Exception {
      ResultSet Temp = null;

      try {
         return rs;
      } catch (Exception sqlEx) {
         return Temp;
      }
   }

   //closes the current result and statement
   public void closeResult() throws SQLException, Exception {
      if (rs != null) {
         try {
            rs.close();
         } catch (SQLException sqlEx) {
            rs = null;
            throw sqlEx;
         }
      }

      if (stmt != null) {
         try {
            stmt.close();
         } catch (SQLException sqlEx) {
            stmt = null;
            throw sqlEx;
         }
      }

   }

   //closes the database connection
   public void closeConnection() throws SQLException, Exception {
      if (conn != null) {
         try {
            conn.close();
         } catch (SQLException sqlEx) {
            conn = null;
         }
      }

   }
}
  

