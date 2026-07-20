package ba.rezije.backend.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notifikacija")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notifikacija {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posiljalac_id", nullable = false)
    private Korisnik posiljalac;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "primalac_id", nullable = false)
    private Korisnik primalac;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trosak_id")
    private Trosak trosak;

    @Size(max = 500)
    private String poruka;

    @Column(nullable = false)
    private boolean procitano;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
