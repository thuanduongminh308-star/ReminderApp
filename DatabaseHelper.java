import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

//Luồng hoạt động : DriverManager (thiết lập kết nối) --> Connection (duy trì kết nối) --> Statement (thực thi câu lệnh SQL) 
// --> DATABASE (lưu trữ dữ liệu công việc) và SQL exception (xử lí ngoại lệ) nằm ở lớp này

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:reminder.db"; 
    //final : giá trị lưu vào ko thể thay đổi sau khi gán   
    // biến lưu đường dẫn; jdbc:sqlite:reminder.db : sử dụng jdbc để kết nối cơ sở dữ liệu rồi truy cập vào file remider.db
    //sql sẽ tự động tạo file "reminder.db" khi kết nối nếu file chưa tồn tại 

    public static Connection getConnection() throws SQLException    
    //throws SQLException : khai báo phương thức có thể phát sinh ngoại lệ SQL và chuyển trách nhiệm xử lý cho nơi gọi 

    {
        return DriverManager.getConnection(URL); //kết nối đến CSDL theo URL; 
    }
    public static void initializeDatabase()
    {
        String sql="CREATE TABLE IF NOT EXISTS tasks (" +   
         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
         "title TEXT not null, " +
         "description TEXT, " +
         "dueTime INTEGER NOT NULL, " +
         "remindBefore INTEGER DEFAULT 0, " +
         "priority INTEGER NOT NULL, " + 
         "completed INTEGER DEFAULT 0)";
         //try(...) : sử dụng cơ chế try-with resources để tự động đóng tài nguyên sau khi sử dụng 
         //getConnection() : gọi phương thức để kết nối với database
         //stmt : tạo đối tượng statement thông qua con để kết nối với database 
         //executeUpdate : thực thi câu lệnh sql đã khai báo trước đó để tạo bảng khi chưa tồn tại 
         //System.out.println() : in thông báo khởi tạo thành công 
         //printStackTrace : In thông tin chi tiết và vị trí phát sinh lỗi để kiểm tra 

        try (Connection conn=getConnection();   //kết nối với CSDL 
             Statement stmt=conn.createStatement())    //tạo công cụ thực thi SQL        
        {
            stmt.executeUpdate(sql); //thực thi câu lệnh SQL 
            System.out.println("Database initialized successfully");
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

}
