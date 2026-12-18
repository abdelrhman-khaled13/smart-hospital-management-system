package domain.people;

import data.Entity;

/**
 * Base class for any person in the system.
 * Beginner note: shared fields are kept here to avoid duplication.
 */
public abstract class Person implements Entity {
    private String id;
    private String name;
    private String phone;

    public Person() { }

    public Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
