import java.util.*;

abstract class DriveItem {

    String id;
    String name;

    DriveItem(String name) {
        id = UUID.randomUUID().toString();
        this.name = name;
    }

    abstract void display();
}

class FileItem extends DriveItem {

    double size;

    FileItem(String name, double size) {
        super(name);
        this.size = size;
    }

    @Override
    void display() {
        System.out.println("File : " + name + " (" + size + " MB)");
    }
}

class Folder extends DriveItem {

    List<DriveItem> items = new ArrayList<>();

    Folder(String name) {
        super(name);
    }

    void addItem(DriveItem item) {
        items.add(item);
    }

    void removeItem(String id) {
        items.removeIf(item -> item.id.equals(id));
    }

    @Override
    void display() {

        System.out.println("\nFolder : " + name);

        for (DriveItem item : items)
            item.display();
    }
}

interface ShareStrategy {
    void share(FileItem file, String email);
}

class ViewShareStrategy implements ShareStrategy {

    @Override
    public void share(FileItem file, String email) {
        System.out.println("Shared " + file.name +
                " with " + email + " (VIEW)");
    }
}

class EditShareStrategy implements ShareStrategy {

    @Override
    public void share(FileItem file, String email) {
        System.out.println("Shared " + file.name +
                " with " + email + " (EDIT)");
    }
}

class GoogleDrive {

    Folder root = new Folder("Root");

    void createFolder(Folder parent, Folder folder) {
        parent.addItem(folder);
    }

    void uploadFile(Folder folder, FileItem file) {
        folder.addItem(file);
    }

    void deleteItem(Folder folder, String id) {
        folder.removeItem(id);
    }

    void shareFile(FileItem file,
                   String email,
                   ShareStrategy strategy) {

        strategy.share(file, email);
    }

    void showDrive() {
        root.display();
    }
}

public class GoogleDriveSystem {

    public static void main(String[] args) {

        GoogleDrive drive = new GoogleDrive();

        Folder docs = new Folder("Documents");
        Folder images = new Folder("Images");

        drive.createFolder(drive.root, docs);
        drive.createFolder(drive.root, images);

        FileItem resume =
                new FileItem("Resume.pdf", 2.5);

        FileItem notes =
                new FileItem("LLD Notes.pdf", 5.0);

        FileItem photo =
                new FileItem("Vacation.jpg", 8.2);

        drive.uploadFile(docs, resume);
        drive.uploadFile(docs, notes);
        drive.uploadFile(images, photo);

        drive.showDrive();

        System.out.println();

        drive.shareFile(
                resume,
                "friend@gmail.com",
                new ViewShareStrategy());

        drive.shareFile(
                notes,
                "mentor@gmail.com",
                new EditShareStrategy());

        System.out.println();

        drive.deleteItem(docs, resume.id);

        drive.showDrive();
    }
}