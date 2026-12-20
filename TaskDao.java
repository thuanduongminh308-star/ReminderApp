
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class TaskDao
{
    // 1. Thêm công việc
    public boolean addTask(Task task)
    {
        String sql = "INSERT INTO tasks " +
            "(title, description, dueTime, remindBefore, priority, completed) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setLong(3, task.getDueTime());
            stmt.setInt(4, task.getRemindBefore());
            stmt.setInt(5, task.getPriority());
            stmt.setInt(6, task.getCompleted() ? 1 : 0);

            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Lấy danh sách công việc
    public List<Task> getAllTasks()
    {
        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks ORDER BY duetime ASC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery())
        {
            while (rs.next())
            {
                Task task = new Task(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getLong("dueTime"),
                    rs.getInt("remindBefore"),
                    rs.getInt("priority"),
                    rs.getInt("completed") == 1
                );
                

                tasks.add(task);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return tasks;
    }

    // 3. Cập nhật công việc
    public boolean updateTask(Task task)
    {
        String sql = "UPDATE tasks SET " +
            "title = ?, description = ?, dueTime = ?, " +
            "remindBefore = ?, priority = ?, completed = ? " +
            "WHERE id = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setLong(3, task.getDueTime());
            stmt.setInt(4, task.getRemindBefore());
            stmt.setInt(5, task.getPriority());
            stmt.setInt(6, task.getCompleted() ? 1 : 0);
            stmt.setInt(7, task.getID());

            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Xóa công việc
    public boolean deleteTask(int id)
    {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Tìm kiếm công việc
    public List<Task> searchTasks(String keyword)
    {
        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks " +
            "WHERE title LIKE ? OR description LIKE ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, "%" + keyword + "%");
            stmt.setString(2, "%" + keyword + "%");

            try (ResultSet rs = stmt.executeQuery())
            {
                while (rs.next())
                {
                    Task task = new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getLong("dueTime"),
                        rs.getInt("remindBefore"),
                        rs.getInt("priority"),
                        rs.getInt("completed") == 1
                    );

                    tasks.add(task);
                }
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return tasks;
    }
}
