public class Task {
    
    private int id; 
    private String title; 
    private String description; 
    private long dueTime; 
    private int remindBefore; 
    private int priority; 
    private boolean completed; 

    public Task(int id,String title,String description, long dueTime, int remindBefore,int priority,boolean completed)
    {
        this.id=id; 
        this.title=title; 
        this.description=description;
        this.dueTime=dueTime;
        this.remindBefore=remindBefore;
        this.priority=priority;
        this.completed=completed; 
    }
    public int getID()
    {
        return id; 
    }
    public String getTitle()
    {
        return title; 
    }
    public String getDescription()
    {
        return description;
    }
    public long getDueTime()
    {
        return dueTime; 
    }
    public int getRemindBefore()
    {
        return remindBefore;
    }
    public int getPriority()
    {
        return priority;
    }
    public boolean getCompleted()
    {
        return completed; 
    }
    public long getReminderTime()
    {
        return dueTime-remindBefore*60000L; 
    }
    public int getId()
    {
        return id; 
    }
}

