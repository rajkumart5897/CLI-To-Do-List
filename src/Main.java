public class Main{
    public static void main(String[] args) {
        TaskBoard taskboard = new TaskBoard();

        Task task1 = new Task("Washing Laundry", false);
        Task task2 = new Task("Working on Final Year Project", false);

        taskboard.addTask(task1);
        taskboard.addTask(task2);

        taskboard.displayTasks();
    }
}