package vn.ptithcm.e22.myauction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id", nullable = false, unique = true)
    private Long id;

    @Column(name = "role_name", nullable = false, unique = true)
    private String name;

    // @OneToMany(mappedBy = "account_role_id", cascade = CascadeType.ALL)
    // private Account account;

    // @ManyToMany(mappedBy = "roles")
    // private List<Account> accounts;
}
