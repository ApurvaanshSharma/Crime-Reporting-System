package model;

public abstract class Person {
    /** Unique login name; used for ownership and access control. */
    protected final String username;
    /** Display name; not unique, never used for access decisions. */
    protected final String name;

    public Person(String username, String name) {
        this.username = username;
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public abstract String getRole();

    @Override
    public abstract String toString();
}
