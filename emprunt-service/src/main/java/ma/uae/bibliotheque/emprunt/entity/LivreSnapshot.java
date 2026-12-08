package ma.uae.bibliotheque.emprunt.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "livres_snapshot")
public class LivreSnapshot {

    @Id
    private Long id;          // meme id que dans livre-service
    private String isbn;
    private String titre;
    private String auteur;
    private int stockDisponible;
    private boolean active;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int stockDisponible) { this.stockDisponible = stockDisponible; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}