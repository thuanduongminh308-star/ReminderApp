
//Danh sách có thể theo dõi sự thay đổi \
//Import thư viện tạo cột, hàng trong java 
import javafx.scene.control.*;
import javafx.scene.layout.*;  
import javafx.geometry.Insets;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections; 
import javafx.collections.ObservableList;

//giúp chuyển đơn vị thời gian milisecond thành một thời điểm xác định 
import java.time.Instant;
//thiết lập múi giờ VN 
import java.time.LocalDateTime;
import java.time.ZoneId;
//định dạng múi giờ 
import java.time.format.DateTimeFormatter;
//quản lý dánh sách đối tượng 
import java.util.List;
//cho phép giao diện javaFX theo dõi sự thay đổi của dữ liệu 
import javafx.beans.property.SimpleStringProperty;

import javafx.scene.Scene;
//tạo biểu đồ cột 
import javafx.scene.chart.BarChart;
//tạo trục chứa các mục trạng thái công việc 
import javafx.scene.chart.CategoryAxis;
//tạo trục chứa số lượng công việc 
import javafx.scene.chart.NumberAxis;
//tạo biểu đồ tròn
import javafx.scene.chart.PieChart;
//Tạo điểm giống với trục x và y VD A có tọa độ là (5,14)
import javafx.scene.chart.XYChart;
import javafx.stage.Stage; 



public class mainview
{
    public VBox createView()
    //createView() : phương thức tạo và trả về bố cục giao diện chính 
    {
        Label title = new Label("Reminder App");
        //Tạo tiêu đề hiển thị 

        TextField searchField = new TextField();
        //Tạo ô nhập từ khóa tìm kiếm (cho phép người dùng nhập) 
        searchField.setPromptText("Search tasks...");
        //Hiển thị chữ gợi ý 

        Button searchButton = new Button("Search");    
        //Tạo nút tìm kiếm 

        HBox searchBox = new HBox(10,
            searchField, searchButton);
        //Tạo bố cục ngang chứa ô nhập và nút tìm kiếm, khoảng cách giữa 2 cái là 10 pixel 

        Button addButton = new Button("Add");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Delete");
        Button toggleDoneButton = new Button("Mark Done");
        Button statsButton = new Button("Statistics");
        Button refreshButton = new Button("Refresh");
        //tạo thêm 2 nút toggleDoneButton: đánh dấu nhiệm vụ đã hoàn thành hoặc chưa hoàn thành 
        // statsButton : nút xem hiển thị thống kê 

        HBox buttonBox = new HBox(10,
            addButton, editButton,toggleDoneButton,
            statsButton,deleteButton, refreshButton);
        
        //Tạo các cột cho bảng 
        //Khai báo biến table
        TableView<Task> table = new TableView<>();

        //Tạo 1 cột tên ID, lấy dữ liệu từ các đối tượng Task và dữ liệu hiển thị là số nguyên 
        TableColumn<Task,Void> sttColumn =
            new TableColumn<>("STT");
        //TableColumn là một lớp (class) trong thư viện JavaFX , được sử dụng để tạo quản lý một cột trong bảng tableview
        //<> : cho phép java tự suy luận kiểu dữ liệu 

        
        
        //Thiết lập cách hiển thị STT 
        //setCellFactory() : là phương thức cho phép bạn tùy chỉnh cách javaFX tạo và hiển thị các ô trong 1 cột 
        //TableCell<> là lớp đại diện 1 ô trong bảng \
        //
        sttColumn.setCellFactory(column -> new TableCell<Task,Void>() {
            @Override 
            protected void updateItem(Void item, boolean empty){
                super.updateItem(item,empty);
                if (empty) {
                    setText(null);
                }
                else {
                    setText(String.valueOf(getIndex()+1));
                }
            }

        });
        //Không cho phép sắp xếp theo cột STT 
        sttColumn.setSortable(false);

        //Tạo cột Title
        TableColumn<Task,String> titleColumn =
            new TableColumn<>("Title");

        titleColumn.setCellValueFactory(
            new PropertyValueFactory<>("title")
        );

        //Tạo cột description
        TableColumn<Task,String> descriptionColumn =
            new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(
            new PropertyValueFactory<>("description")
        );

        //setCellValueFactory : thiết lập quy tắc lấy dữ liệu 
        // Quy tắc (PropertyValueFactory) : lấy từ thuộc tính nào đó của bảng 

        //Tạo thêm 1 cột column "Duetime" mới 
        TableColumn<Task,String> dueTimeColumn = new TableColumn<>("Due Time");
        
        DateTimeFormatter tableDateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        dueTimeColumn.setCellValueFactory(cellData -> {
            LocalDateTime dt = Instant.ofEpochMilli(cellData.getValue().getDueTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
            return new SimpleStringProperty(dt.format(tableDateFormat));
        });

        TableColumn<Task,String> remindColumn = new TableColumn<>("Remind");
        remindColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRemindBefore() + "min")
        );

        TableColumn<Task,String> priorityColumn = new TableColumn<>("Priority");
        priorityColumn.setCellValueFactory(cellData -> {
            int p = cellData.getValue().getPriority();
            String text = (p==1) ? "Low" : (p==3) ? "High" : "Medium";
            return new SimpleStringProperty(text);
        });
        TableColumn<Task,String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(
                cellData.getValue().getCompleted() ? "completed" : "pending"
            )
        );
        table.getColumns().add(sttColumn);
        table.getColumns().add(titleColumn);
        table.getColumns().add(descriptionColumn);
        table.getColumns().add(dueTimeColumn);
        table.getColumns().add(remindColumn);
        table.getColumns().add(priorityColumn);
        table.getColumns().add(statusColumn);

        sttColumn.setPrefWidth(50);
        titleColumn.setPrefWidth(160);
        descriptionColumn.setPrefWidth(250);
        dueTimeColumn.setPrefWidth(140);
        remindColumn.setPrefWidth(80);
        priorityColumn.setPrefWidth(80);
        statusColumn.setPrefWidth(100);
        //Lấy dữ liệu từ database 
        TaskDao dao = new TaskDao();

        ObservableList<Task> tasks =
            FXCollections.observableArrayList(dao.getAllTasks());
        //dùng để quản lý danh sách dữ liệu có khả năng theo dõi sự thay đổi 

        table.setItems(tasks);
        //đưa dữ liệu vào TableView
        

        //Xử lý sự kiện khi nhấn nút add
        addButton.setOnAction(event -> {

            //Tạo cửa sổ nhập thông tin 
            Dialog<ButtonType> dialog = new Dialog<>(); 

            //ButtonType : trả về kết quả là loại nút mà người dùng đã nhấn 
            dialog.setTitle("Add new task: ");
            //tiêu đề 

            dialog.setHeaderText("Enter task information: ");
            //mô tả hộp thoại Dialog

            ButtonType saveButton = new ButtonType(
                "Save",
                ButtonBar.ButtonData.OK_DONE
            );

            //"Save" : nội dung hiển thị trên nút 
            //"ButtonBar.ButtonData.OK_DONE: Xác định vai trò của nút là nút xác nhận/thực hiện hành động"

            dialog.getDialogPane().getButtonTypes().addAll(
                //getDialogPane(): lấy vùng nội dung của Dialog, nơi chứa các thành phần như nội dung thông báo và các nút 
                //Lấy danh sách các nút được phép xuất hiện trong Dialog 
                saveButton,
                ButtonType.CANCEL
            );

            //Tạo các ô nhập thông tin 
            TextField titleField = new TextField(); 
            titleField.setPromptText("Enter task title: ");

            TextArea descriptionField = new TextArea();
            descriptionField.setPromptText("Enter description: ");
            descriptionField.setPrefRowCount(3);

            //TextArea : nhập văn bản trên nhiều dòng
            //TextField : Nhập văn bản trên 1 dòng 

            DatePicker dueDatePicker = new DatePicker();

            TextField dueTimeField = new TextField("18:00");
            dueTimeField.setPromptText("HH:mm (e.g. 9:50)");

            //DatePicker : là 1 control có sẵn cho phép người dùng chọn ngày thông qua lịch (Calendar)
 
            ComboBox<Integer> remindBeforeBox = new ComboBox<>();

            remindBeforeBox.getItems().addAll(0,5,10,15,30,60);

            remindBeforeBox.setValue(30); 

            ComboBox<String> priorityBox = new ComboBox<>();

            priorityBox.getItems().addAll("Low","Medium","High");

            priorityBox.setValue("Medium");

            //ComboBox<data type> (Hộp danh sách thả xuống),cho phép người dùng chọn số phút nhắc trước
            //getItems() : lấy danh sách các phần tử bên trong ComboxBox 
            //addAll() ; thêm phần tử vào danh sách 
    
            
            // Sắp xếp các thành phần vào biểu mẫu form
            GridPane form = new GridPane();

            form.setHgap(10);
            form.setVgap(10);
            form.setPadding(new Insets(20));

            //Hgap = horizontal gap : thiết lập khoảng cách giữa các cột là 10 pixel
            //Vgap = Vertical gap : thiết lập khoảng cách giữa các hàng là 10 pixel 
            //setPadding(): thiết lập khoảng trống bên trong bố cục , tính từ mép GridPane đến các thành phần bên trong 
            //new Insets(20) : tạo khoảng đệm 20 pixel ở cả 4 phía 

            // Hàng 0: Title
            form.add(new Label("Title:"), 0, 0);
            form.add(titleField, 1, 0);

            // Hàng 1: Description
            form.add(new Label("Description:"), 0, 1);
            form.add(descriptionField, 1, 1);

            // Hàng 2: Due Date
            form.add(new Label("Due Date:"), 0, 2);
            form.add(dueDatePicker, 1, 2);

            // Hàng 3: Due Time
            form.add(new Label("Due Time:"), 0, 3);
            form.add(dueTimeField, 1, 3);

            // Hàng 4: Remind Before
            form.add(new Label("Remind Before:"), 0, 4);
            form.add(remindBeforeBox, 1, 4);

            // Hàng 5: Priority
            form.add(new Label("Priority:"), 0, 5);
            form.add(priorityBox, 1, 5);

            

            // Hiển thị cửa sổ
            dialog.getDialogPane().setContent(form);
            //đưa toàn bộ biểu mẫu GridPane vào cửa sổ Dialog 
            //dialogPane phần bên trong của hộp thoại dialog
            //setContent() : thiết lập nội dung hiển thị 
            //form : chính là GridPane mà chúng ta đã tạo trước đó

            dialog.setResultConverter(button -> button);
            //setResultConverter() : có nhiệm vụ chuyển đổi nút mà người dùng ấn thành kết quả trả về của Dialog 
            //button -> button : nhấn nút nào thì trả về nút đó 

            //Hiển thị cửa sổ và chờ người dùng chọn 
            dialog.showAndWait().ifPresent(response -> {

                //ifPresent : nếu có giá trị thì thực hiện hành động bên trong 
                //showAndWait() : chờ người dùng thực hiện thao tác rồi đóng nó 
                //response : biến nhận kết quả trả về 
                //-> : bắt đầu phần xử lí 

                //Chỉ xử lí khi người dùng nhấn "Save"
                if (response == saveButton) {

                    //Lấy dữ liệu từ các ô đã nhập 
                    String taskTitle = titleField.getText().trim();

                    String description = descriptionField.getText().trim();

                    java.time.LocalDate dueDate = dueDatePicker.getValue();
                    
                    String dueTimeText = dueTimeField.getText().trim();

                    Integer remindBefore = remindBeforeBox.getValue();

                    //Kiểm tra dữ liệu 
                    if (taskTitle.isEmpty()
                        || dueDate == null
                        || remindBefore == null
                        || priorityBox.getValue() == null) {

                        new Alert(
                            Alert.AlertType.WARNING,
                            "Please Enter title and due date"
                        ).showAndWait();

                        return; 
                    }

                    try {

                        //Chuyển giờ thành LocalTime 
                        java.time.LocalTime dueTime =
                            java.time.LocalTime.parse(dueTimeText);

                        //Chuyển giờ ngày và giờ thành milliseconds 
                        long dueTimeMillis =
                            java.time.LocalDateTime.of(dueDate,dueTime)
                                .atZone(java.time.ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli();

                        //Chuyển mức độ ưu tiên thành số nguyên 
                        int priority; 

                        if (priorityBox.getValue().equals("Low")) {
                            priority = 1; 
                        } else if (priorityBox.getValue().equals("High")) {
                            priority = 3; 
                        } else {
                            priority = 2; 
                        }

                        //Tạo đối tượng Task 
                        Task task = new Task(
                            0,
                            taskTitle,
                            description,
                            dueTimeMillis,
                            remindBefore,
                            priority,
                            false 
                        );

                        //Lưu vào database : 
                        if (dao.addTask(task)) {

                            //Cập nhật lại danh sách trên giao diện 
                            tasks.setAll(dao.getAllTasks());

                            new Alert(
                                Alert.AlertType.INFORMATION, 
                                "Task added successfully!"
                            ).showAndWait();

                        } else {

                            new Alert(
                                Alert.AlertType.ERROR,
                                "Failed to add task!!!"
                            ).showAndWait();
                        }

                    } catch (java.time.format.DateTimeParseException e) {

                        new Alert(
                            Alert.AlertType.ERROR,
                            "INVALID time! Please make again"
                        ).showAndWait();
                    }
                }
            });
        });


        //Xử lý sự kiện khi nhấn nút edit
        editButton.setOnAction(event -> {

            //1. Lấy Task đang được chọn trên TableView
            Task selectedTask = table.getSelectionModel().getSelectedItem();
            //getSelectionModel() : lấy bộ quản lý việc lựa chọn trên bảng --> cho javaFX biết người dùng đang chọn dòng nào 
            //getSeclectedItem() : lấy đối tượng dữ liệu nằm trong dòng mà người dùng đang chọn 
            

            //Kiểm tra người dùng đã chọn task chưa 
            if (selectedTask == null) {

                new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a task to edit!"
                ).showAndWait();

                return;
            }

            //2. Tạo bảng dialog chỉnh sửa 
            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("Edit task");
            dialog.setHeaderText("Update task information: ");

            ButtonType saveButton = new ButtonType(
                "Save",
                ButtonBar.ButtonData.OK_DONE
            );

            dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
            );

            //3. Tạo các ô nhập và điền dữ liệu 

            TextField titleField =
                new TextField(selectedTask.getTitle()); 
                //lấy tiêu đề của Task đang được chọn 

            TextArea descriptionField =
                new TextArea(selectedTask.getDescription());

            descriptionField.setPrefRowCount(3);
                
            //Chuyển milliseconds thành LocalDateTime 
            java.time.LocalDateTime oldDueDateTime =
                java.time.Instant.ofEpochMilli(selectedTask.getDueTime())
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDateTime();

            DatePicker dueDatePicker = new DatePicker();

            dueDatePicker.setValue(oldDueDateTime.toLocalDate());

            TextField dueTimeField = new TextField(
                oldDueDateTime.toLocalTime().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                )
            );

            ComboBox<Integer> remindBeforeBox = new ComboBox<>();

            remindBeforeBox.getItems().addAll(0,5,10,15,30,60);
            //getItems : lấy danh sách các phần tử bên trong comboxbox
            //addAll() : thêm nhiều phần tử cùng lúc 

            remindBeforeBox.setValue(selectedTask.getRemindBefore());
            //setValue() : thiết lập giá trị được chọn trong ComboBox 
            //selectedTask.getRemindBefore() : lấy thời gian nhắc nhở đã lưu của Task được chọn 

            ComboBox<String> priorityBox = new ComboBox<>(); 

            priorityBox.getItems().addAll("Low","Medium","High");

            //Chuyển số nguyên thành mức độ ưu tiên 
            if (selectedTask.getPriority() == 1) {
                priorityBox.setValue("Low");

            } else if (selectedTask.getPriority() == 3) {
                priorityBox.setValue("High");

            } else {
                priorityBox.setValue("Medium");
            }
            
            //Tạo ô completed khi hoàn thành edit 
            CheckBox completedBox = new CheckBox("Completed");
            completedBox.setSelected(selectedTask.getCompleted());

            //4.Tạo form 
            GridPane form = new GridPane();

            form.setHgap(10);
            form.setVgap(10);
            form.setPadding(new Insets(20));

            form.add(new Label("Title:"),0,0);
            form.add(titleField,1,0);

            form.add(new Label("Description:"),0,1);
            form.add(descriptionField,1,1);

            form.add(new Label("Due Date:"),0,2);
            form.add(dueDatePicker,1,2);

            form.add(new Label("Due Time:"),0,3);
            form.add(dueTimeField,1,3);

            form.add(new Label("Remind Before:"),0,4);
            form.add(remindBeforeBox,1,4);

            form.add(new Label("Priority:"),0,5);
            form.add(priorityBox,1,5);

            //Hàng 6 : ô hoàn thành nhiệm vụ 
            form.add(new Label("Status: "),0,6);
            form.add(completedBox,1,6);


            dialog.getDialogPane().setContent(form);

            dialog.setResultConverter(button -> button);

            //5. Nhấn nút Save 
            dialog.showAndWait().ifPresent(response -> {

                if (response == saveButton) {

                    String taskTitle = titleField.getText().trim();

                    String description = descriptionField.getText().trim();

                    java.time.LocalDate dueDate = dueDatePicker.getValue();

                    String dueTimeText = dueTimeField.getText().trim();

                    Integer remindBefore = remindBeforeBox.getValue(); 

                    //Kiểm tra dữ liệu 
                    if (taskTitle.isEmpty()|| dueDate == null|| remindBefore == null|| priorityBox.getValue() == null) {

                        new Alert( 
                            Alert.AlertType.WARNING, 
                            "Please enter all required information!"
                        ).showAndWait();

                        return; 
                    }

                    try {

                        //Chuyển giờ thành LocalTime 
                        java.time.LocalTime dueTime =
                            java.time.LocalTime.parse(dueTimeText);
                            
                        //Chuyển ngày giờ thành milliseconds 
                        long dueTimeMillis =
                            java.time.LocalDateTime.of(dueDate,dueTime)
                                .atZone(java.time.ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli();
                            
                        //Chuyển priority thành số nguyên 
                        int priority; 
                            
                        if (priorityBox.getValue().equals("Low")) {
                            priority = 1; 

                        } else if (priorityBox.getValue().equals("High")) {
                            priority = 3; 

                        } else {
                            priority = 2; 
                        }

                        //6. Tạo task mới và ID cũ 
                        Task updatedTask = new Task( 
                            selectedTask.getID(),    //giữ nguyên ID của task cũ 
                            taskTitle,    //tiêu đề mới 
                            description,  //Mô tả mới 
                            dueTimeMillis,  //thời gian đến hạn mới 
                            remindBefore,  //thời gian nhắc trước mới 
                            priority,  //mức độ ưu tiên mới 
                            completedBox.isSelected() //lưu trạng thái hoàn thành mới 
                        );

                        //7. Cập nhật database 
                        if (dao.updateTask(updatedTask)) {

                            //Cập nhật lại TableView 
                            tasks.setAll(dao.getAllTasks());

                            new Alert(
                                Alert.AlertType.INFORMATION,
                                "Task updated successfully!"
                            ).showAndWait();

                        } else {

                            new Alert(
                                Alert.AlertType.ERROR,
                                "Failed to update task!"
                            ).showAndWait();
                        }

                    } catch (java.time.format.DateTimeParseException e) {

                        new Alert(
                            Alert.AlertType.ERROR,
                            "INVALID time! Please enter HH:mm"
                        ).showAndWait();
                    }
                }
            });
        });
        //Thêm chức năng cho nút Delete 
        deleteButton.setOnAction(event ->{
            //1.Lấy công việc đang được chọn trong TableView 
            Task selectedTask = table.getSelectionModel().getSelectedItem();
            //2. Kiểm tra người dùng đã chọn công việc chưa 
            if (selectedTask == null){
                new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a task to delete!"
                ).showAndWait();
                return; 
            }
            //3.Tạo hộp thoại xác nhận xóa 
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);

            confirmDialog.setTitle("Confirm Delete");
            confirmDialog.setHeaderText("Delete selected task? ");
            confirmDialog.setContentText("Are you sure you want to delete: "+ selectedTask.getTitle()+"?");
            //4.Chờ người dùng xác nhận 
            confirmDialog.showAndWait().ifPresent(reponse -> {
                if (reponse == ButtonType.OK){
                    //5.Gọi DAO để xóa công việc theo ID 
                    if (dao.deleteTask(selectedTask.getID())){
                        //6.Cập nhật lại danh sách trên giao diện 
                        tasks.setAll(dao.getAllTasks());
                        new Alert(
                            Alert.AlertType.INFORMATION,
                            "Task deleted successfully"
                        ).showAndWait();
                    } else {
                        new Alert(
                            Alert.AlertType.ERROR,
                            "Failed to delete task!"
                        ).showAndWait();
                    }
                }
            });
        });
        //Thêm chức năng cho nút Refresh
        refreshButton.setOnAction(e -> {
            tasks.setAll(dao.getAllTasks());

        });
        //Thêm chức năng cho nút Search 
        searchButton.setOnAction(event -> {
            //Lấy từ khóa người dùng nhập 
            String keyword = searchField.getText().trim();
            //Kiểm tra từ khóa 
            if (keyword.isEmpty()){
                //Nếu trống thì hiển thị tất cả công việc 
                tasks.setAll(dao.getAllTasks());
            } else {
                //Nếu có từ khóa thì tìm kiếm trong database 
                tasks.setAll(dao.searchTasks(keyword));
            }

        });

        //Chức năng nút "Mark Done" 
        toggleDoneButton.setOnAction(event -> {
            Task selectedTask = table.getSelectionModel().getSelectedItem();
            //getSelectionModel(): truy cập bộ quản lý trạng thái chọn dòng của bảng 
            //getSelectedItem(): lấy ra đúng đối tượng task nằm ở dòng người dùng đang chọn 
            if (selectedTask==null){
                new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a task first!"
                ).showAndWait(); 
                return; 
            }
            //tạo 1 task mới giữ nguyên toàn bộ dữ liệu cũ (ID,...). Cách làm này cho phép giữ nguyên đối tượng cũ ko bị sửa trực tiếp nếu sao lưu thất bại. 
            Task updatedTask = new Task(
                selectedTask.getID(),
                selectedTask.getTitle(),
                selectedTask.getDescription(),
                selectedTask.getDueTime(),
                selectedTask.getRemindBefore(),
                selectedTask.getPriority(),
                !selectedTask.getCompleted()
            );
            if (dao.updateTask(updatedTask)){
                tasks.setAll(dao.getAllTasks());
            } else {
                new Alert(
                    Alert.AlertType.ERROR, 
                    "Failed to update task status!"
                ).showAndWait();
            }
        });

        //Chức năng nút Statistics (biểu đồ tròn và biểu đồ cột)
        statsButton.setOnAction(event ->{
            List<Task> allTasks = dao.getAllTasks();
            long now = System.currentTimeMillis();

            int completed = 0, pending=0,overdue=0;
            int low=0,medium=0,high=0; 

            for (Task t: allTasks){
                if (t.getCompleted()){
                    completed++; 
                } else if (t.getDueTime()<now){
                    overdue++; 
                } else {
                    pending++; 
                }
                if (t.getPriority()==1) low++; 
                else if (t.getPriority()==3) high++; 
                else medium++; 
                
            }
            //Khởi tạo biểu đồ hình tròn 
            PieChart statusChart= new PieChart(
                FXCollections.observableArrayList(
                    new PieChart.Data("Completed (" + completed + ")", completed),
                    new PieChart.Data("Pending (" + pending + ")", pending),
                    new PieChart.Data("Overdue (" + overdue + ")", overdue)
                )
            );
            statusChart.setTitle("Task Status");
            
            CategoryAxis xAxis=new CategoryAxis();
            NumberAxis yAxis= new NumberAxis();

            //Tắt các vạch chia nhỏ phụ nằm giữa các mốc số chính để trục tung thoáng hơn 
            yAxis.setMinorTickVisible(false);

            BarChart<String,Number> priorityChart = new BarChart<>(xAxis, yAxis);
            priorityChart.setTitle("Task by Priority");

            //Tắt phần chú thích 
            priorityChart.setLegendVisible(false);
            
            //Đổ phần dữ liệu vào cột biểu đồ 
            XYChart.Series<String,Number> series = new XYChart.Series<>();
            series.getData().add(new XYChart.Data<>("Low",low));
            series.getData().add(new XYChart.Data<>("Medium",medium));
            series.getData().add(new XYChart.Data<>("High",high));
            
            //đưa cả nhóm dữ liệu series vào biểu đồ 
            priorityChart.getData().add(series);

            Label summary = new Label(
                "Total: " + allTasks.size()
                + " | Completed: " + completed
                + " | Pending: " + pending
                + " | Overdue: " + overdue
            );
            VBox statsRoot = new VBox(15,summary,new HBox(20,statusChart,priorityChart));
            statsRoot.setPadding(new Insets(20));

            javafx.stage.Stage statsStage = new Stage();
            statsStage.setTitle("Task statistics");
            statsStage.setScene(new Scene(statsRoot,850,450));
            statsStage.show();

        });
        


        VBox root = new VBox(15,
            title, searchBox, table, buttonBox);

        root.setPadding(new Insets(20));
        //tạo khoảng đệm 20 pixel ở 4 phía của toàn màn hình 

        return root;
        //Trả về toàn bộ bố cục giao diện để lớp Main.java có thể sử dụng 
    }
}
