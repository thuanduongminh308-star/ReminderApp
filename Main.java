import javafx.application.Application;
import javafx.stage.Stage; 
import javafx.scene.Scene;  
//Application : là bộ khung chính của ứng dụng. Mọi chương trình JavaFX đều phải kế thừa lớp này để khởi chạy vòng đời của ứng dụng 
//stage : tương đương với cửa cửa ứng dụng (giống như cái sân khấu) Đây là khung ngoài cùng chứa các tiêu đề và các nút phóng to, thu nhỏ , tắt. 
//scene : là khung cảnh nằm trên trong stage . (ví dụ màn hình đăng nhập, màn hình chính) chính là bố cục màn hình 
//layout.StackPane: là bố cụ (layout) dùng để sắp xếp các thành phần bên trong scene.StackPane 
//control.Label: là thành phần điều khiển (UI control) dùng để hiển thị văn bản, hoặc hình ảnh nhỏ lên giao diện 

//Tóm tắt luồng hoạt động : Bạn tạo một nhãn dán (label) --> đặt vào bố cục (stackpane) --> đưa vào khung cảnh (Scene)---> hiển thị cửa sổ (Stage) của ứng dụng (application)

public class Main extends Application 
{
    private ReminderService reminderService; 

    @Override 
    public void start (Stage stage )
    {
        DatabaseHelper.initializeDatabase();
        mainview view = new mainview();

        Scene scene = new Scene(
            view.createView(), 1000, 650
        );

        stage.setTitle("Reminder App");
        stage.setScene(scene);
        stage.show();

        //Tạo đối tượng TaskDao 
        TaskDao dao = new TaskDao(); 

        //Khởi tạo ReminderService 
        reminderService = new ReminderService(dao);

        //Bắt đầu kiểm tra thời gian nhắc việc 
        reminderService.startChecking();


    }
    //Tắt bộ đếm khi đóng cửa sổ 
    @Override
    public void stop(){
        if (reminderService!=null){
            reminderService.stopChecking();
        }
    }
    public static void main(String[] args)
    {
     
        launch(args);
    }

        
}