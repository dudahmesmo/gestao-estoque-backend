package br.unisul.a3sdm.gestao_estoque_backend.dto;

public class FerramentaDTO {
    private Long id;
    private String nome;
    private String marca;
    private Double preco;
    private Integer quantidadeEstoque;
    private Integer quantidadeMinimaEstoque;
    private Integer quantidadeMaximaEstoque;
    private Boolean disponivel;
    private CategoriaDTO categoria;

    // Construtores
    public FerramentaDTO() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public Integer getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(Integer quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    public Integer getQuantidadeMinimaEstoque() { return quantidadeMinimaEstoque; }
    public void setQuantidadeMinimaEstoque(Integer quantidadeMinimaEstoque) { this.quantidadeMinimaEstoque = quantidadeMinimaEstoque; }

    public Integer getQuantidadeMaximaEstoque() { return quantidadeMaximaEstoque; }
    public void setQuantidadeMaximaEstoque(Integer quantidadeMaximaEstoque) { this.quantidadeMaximaEstoque = quantidadeMaximaEstoque; }

    public Boolean getDisponivel() { return disponivel; }
    public void setDisponivel(Boolean disponivel) { this.disponivel = disponivel; }

    public CategoriaDTO getCategoria() { return categoria; }
    public void setCategoria(CategoriaDTO categoria) { this.categoria = categoria; }

    @Override
    public String toString() {
        return "FerramentaDTO{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", marca='" + marca + '\'' +
                ", preco=" + preco +
                ", quantidadeEstoque=" + quantidadeEstoque +
                ", disponivel=" + disponivel +
                ", categoria=" + (categoria != null ? categoria.getNome() : "null") +
                '}';
    }
}