package pl.edu.studenttasks.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student extends SoftDeletableEntity {
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 254)
    private String email;

    protected Student() {}

    public Student(String firstName, String lastName, String email) {
        update(firstName, lastName, email);
    }

    public void update(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
}
