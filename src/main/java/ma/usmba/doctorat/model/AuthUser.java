package ma.usmba.doctorat.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;                    // ⬅️ JDID
import org.springframework.security.core.authority.SimpleGrantedAuthority;   // ⬅️ JDID
import org.springframework.security.core.userdetails.UserDetails;            // ⬅️ JDID

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "auth_user")
@JsonIgnoreProperties({"authorities", "userPermissions", "groups", "hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonIgnore // ne jamais envoyer le mot de passe au frontend
    private String password;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "is_superuser")
    private boolean isSuperuser;

    private String username;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String email;

    @Column(name = "is_staff")
    private boolean isStaff;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "date_joined")
    private LocalDateTime dateJoined;

    @Column(name = "message")
    private String message;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "auth_user_groups",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id"))
    private List<AuthGroup> groups = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "auth_user_user_permissions",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private List<AuthPermission> userPermissions = new ArrayList<>();

    public AuthUser(String username, String password) {
        this.username = username;
        this.password = password;
        this.isActive = true;
        this.dateJoined = LocalDateTime.now();
    }

    @Override
    public boolean isEnabled() { return isActive; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        for (AuthGroup group : groups) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + group.getName()));
        }
        return authorities;
    }
}