package itch.tspw.config;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import itch.tspw.model.Autenticacion;
import itch.tspw.repository.AutenticacionRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private AutenticacionRepository repoAuth;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Busca el usuario en nuestra base de datos
        Autenticacion auth = repoAuth.findByUsername(username);

        if (auth == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }

        // Retorna el usuario con su rol y contraseña cifrada para que Spring Security lo valide
        return new User(
                auth.getUsername(),
                auth.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority(auth.getRol()))
        );
    }
}