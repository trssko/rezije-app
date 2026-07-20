package ba.rezije.backend.model;

import java.math.BigDecimal;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "trosak")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Trosak {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kategorija_id", nullable = false)
    private Kategorija kategorija;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kreirao_korisnik_id", nullable = false)
    private Korisnik kreiraoKorisnik;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "duguje_korisnik_id", nullable = false)
    private Korisnik dugujeKorisnik;

    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal iznos;

    @Min(1)
    @Max(12)
    @Column(nullable = false)
    private Short mjesec;

    @Column(nullable = false)
    private Short godina;

    @Column(nullable = false)
    private boolean placeno;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
