import java.util.ArrayList;
import java.util.List;

interface Channel {
    void subscribe(Course c);
    void unsubscribe();
    void receive(String title, String message);
}

class Course {
    private final String name;
    private final List<Channel> channels = new ArrayList<>();

    Course(String name) { this.name = name; }

    void join(Channel c) { channels.add(c); }

    void leave(Channel c) { channels.remove(c); }

    void postAnnouncement(String title, String message) {
        System.out.println("[" + name + "] " + title);
        for (Channel c: channels) c.receive(title, message);
    }
}

abstract class BaseChannel implements Channel {
    protected Course course;
    public void subscribe(Course c) { this.course = c; c.join(this); }
    public void unsubscribe()    { if (course != null) course.leave(this); }
}

class EmailChannel extends BaseChannel {
    public void receive(String title, String msg) { System.out.println("Email: " + msg); }
}
class MobileAppChannel extends BaseChannel {
    public void receive(String title, String msg) { System.out.println("Mobile App: " + msg); }
}
class DashboardChannel extends BaseChannel {
    public void receive(String title, String msg) { System.out.println("Dashboard: " + msg); }
}

public class Main {
    public static void main(String[] args) {
        Course course = new Course("Software design");

        EmailChannel email = new EmailChannel();
        MobileAppChannel app = new MobileAppChannel();
        DashboardChannel dash = new DashboardChannel();
		email.subscribe(course);
		app.subscribe(course);
		dash.subscribe(course);

        course.postAnnouncement("Announcement 1", "Lab moved to sunday");
        System.out.println();

        email.unsubscribe();

        course.postAnnouncement("Announcement 2", "Exam next week");
    }
}
