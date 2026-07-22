package abdisalan.c1230130.Model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.function.UnaryOperator;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "employee")

public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id ;
    @Column(name = "e_name", nullable = false)
    private String name ;
    @Column(unique = true ,nullable = false)
    private String email ;
}
