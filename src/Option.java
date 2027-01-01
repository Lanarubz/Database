// One choice in a ComboBox: the id is used in SQL and the name is shown to the user
public class Option {

    private int id;
    private String name;

    public Option(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // ComboBox shows this text
    @Override
    public String toString() {
        return name;
    }
}
