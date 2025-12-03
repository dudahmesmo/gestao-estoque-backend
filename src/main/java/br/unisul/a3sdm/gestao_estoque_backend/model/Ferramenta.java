package br.unisul.a3sdm.gestao_estoque_backend.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne; 
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table; 

@Entity
@Table(name = "ferramenta")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Ferramenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String marca;
    private Double preco;
    
    @Column(name = "quantidade_estoque")
    private Integer quantidadeEstoque;
    
    @Column(name = "quantidade_minima_estoque")
    private Integer quantidadeMinimaEstoque;
    
    @Column(name = "quantidade_maxima_estoque")
    private Integer quantidadeMaximaEstoque;
    
    private Boolean disponivel = true;
    
    @ManyToOne
    @JoinColumn(name = "id_categoria", referencedColumnName = "id")
    @JsonBackReference 
    private Categoria categoria;
    
    @OneToMany(mappedBy = "ferramenta", cascade = CascadeType.ALL)
    @JsonManagedReference("emprestimos-ferramenta") 
    private List<Emprestimo> emprestimos;
    
    public Ferramenta() {}
    
    // GETTERS E SETTERS
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    
    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }
    
    @JsonProperty("quantidadeEstoque")
    public Integer getQuantidadeEstoque() { return quantidadeEstoque; }
    
    @JsonProperty("quantidadeEstoque")
    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
        // Atualiza disponibilidade automaticamente
        if (this.quantidadeEstoque != null && this.quantidadeEstoque <= 0) {
            this.disponivel = false;
        } else {
            this.disponivel = true;
        }
    }
    
    @JsonProperty("quantidadeMinimaEstoque")
    public Integer getQuantidadeMinimaEstoque() { return quantidadeMinimaEstoque; }
    
    @JsonProperty("quantidadeMinimaEstoque")
    public void setQuantidadeMinimaEstoque(Integer quantidadeMinimaEstoque) { 
        this.quantidadeMinimaEstoque = quantidadeMinimaEstoque;
    }
    
    @JsonProperty("quantidadeMaximaEstoque")
    public Integer getQuantidadeMaximaEstoque() { return quantidadeMaximaEstoque; }
    
    @JsonProperty("quantidadeMaximaEstoque")
    public void setQuantidadeMaximaEstoque(Integer quantidadeMaximaEstoque) { 
        this.quantidadeMaximaEstoque = quantidadeMaximaEstoque;
    }
    
    public Boolean getDisponivel() { 
        // Calcula disponibilidade dinamicamente
        if (quantidadeEstoque == null || quantidadeEstoque <= 0) {
            return false;
        }
        return disponivel != null ? disponivel : true; 
    }
    
    public void setDisponivel(Boolean disponivel) { this.disponivel = disponivel; }
    
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    
    public List<Emprestimo> getEmprestimos() { return emprestimos; }
    public void setEmprestimos(List<Emprestimo> emprestimos) { this.emprestimos = emprestimos; }
    
    // Método para debug
    @Override
    public String toString() {
        return "Ferramenta [id=" + id + ", nome=" + nome + ", estoque=" + quantidadeEstoque 
                + ", min=" + quantidadeMinimaEstoque + ", max=" + quantidadeMaximaEstoque 
                + ", disponivel=" + disponivel + "]";
    }
}
