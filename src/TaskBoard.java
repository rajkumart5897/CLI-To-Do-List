import java.util.ArrayList;

public class TaskBoard {
    private ArrayList<Task> tasks;

    public TaskBoard(){
        tasks = new ArrayList<>();
    }

    public void addTask(Task task){
        tasks.add(task);
    }

    public void displayTasks(){
        for (Task task:tasks){
            System.out.println("Task Name: "+task.getName()+", Is Done: "+task.getIsDone());
        }
    }
}
