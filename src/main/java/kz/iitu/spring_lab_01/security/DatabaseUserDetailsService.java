package kz.iitu.spring_lab_01.security;

import kz.iitu.spring_lab_01.domain.AppUser;
import kz.iitu.spring_lab_01.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final AppUserRepository users;

    public DatabaseUserDetailsService(AppUserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // ТЕРМИНАЛ: Выводим попытку входа
        System.out.println(">>> ПОПЫТКА ВХОДА ДЛЯ ЮЗЕРА: [" + username + "]");

        AppUser u = users.findByUsername(username)
                .orElseThrow(() -> {
                    System.out.println(">>> ОШИБКА: Пользователь [" + username + "] НЕ НАЙДЕН в базе!");
                    return new UsernameNotFoundException(username);
                });

        System.out.println(">>> Юзер найден в базе. Хэш пароля из БД: " + u.getPasswordHash());

        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .authorities(u.getRoles().stream()
                        .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                        .toArray(String[]::new))
                .disabled(!u.isEnabled())
                .build();
    }
}
