package ba.rezije.backend.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ba.rezije.backend.dto.AuthResponse;
import ba.rezije.backend.dto.LoginRequest;
import ba.rezije.backend.dto.RegisterRequest;
import ba.rezije.backend.model.Korisnik;
import ba.rezije.backend.repository.KorisnikRepository;
import ba.rezije.backend.security.JwtService;

@Service
public class AuthService {

    private final KorisnikRepository korisnikRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(KorisnikRepository korisnikRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.korisnikRepository = korisnikRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (korisnikRepository.findByEmail(request.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email je već registrovan.");
        }

        Korisnik korisnik = new Korisnik();
        korisnik.setEmail(request.email());
        korisnik.setLozinkaHash(passwordEncoder.encode(request.lozinka()));
        korisnik.setIme(request.ime());
        korisnik.setPrezime(request.prezime());
        korisnik.setSprat(request.sprat());
        korisnik.setCreatedAt(LocalDateTime.now());
        korisnik = korisnikRepository.save(korisnik);

        String token = jwtService.generateToken(korisnik.getId(), korisnik.getEmail());
        return new AuthResponse(token, korisnik.getId(), korisnik.getIme());
    }

    public AuthResponse login(LoginRequest request) {
        Korisnik korisnik = korisnikRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Pogrešan email ili lozinka."));

        if (!passwordEncoder.matches(request.lozinka(), korisnik.getLozinkaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Pogrešan email ili lozinka.");
        }

        String token = jwtService.generateToken(korisnik.getId(), korisnik.getEmail());
        return new AuthResponse(token, korisnik.getId(), korisnik.getIme());
    }
}
