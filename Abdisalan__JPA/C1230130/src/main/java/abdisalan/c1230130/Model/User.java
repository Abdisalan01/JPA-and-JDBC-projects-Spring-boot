package abdisalan.c1230130.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "users") // "user" waa reserved word gudaha PostgreSQL, sidaas darteed "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Rule 2: id auto-generated
    private Long id;

    @Column(nullable = false) // Rule 3: name required
    private String name;

    @Column(nullable = false, unique = true) // Rule 4: email required + unique
    private String email;

    @Column // Rule 5: address optional
    private String address;
}
