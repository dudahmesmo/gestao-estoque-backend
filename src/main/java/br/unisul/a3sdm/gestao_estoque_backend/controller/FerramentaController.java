package br.unisul.a3sdm.gestao_estoque_backend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.unisul.a3sdm.gestao_estoque_backend.model.Categoria;
import br.unisul.a3sdm.gestao_estoque_backend.model.Ferramenta;
import br.unisul.a3sdm.gestao_estoque_backend.repository.FerramentaRepository;
import br.unisul.a3sdm.gestao_estoque_backend.service.CategoriaService;
import br.unisul.a3sdm.gestao_estoque_backend.service.FerramentaService;

@RestController
@RequestMapping("/ferramentas")
public class FerramentaController {

    private final FerramentaRepository ferramentaRepository;
    private final FerramentaService ferramentaService;
    private final CategoriaService categoriaService;

    public FerramentaController(FerramentaRepository ferramentaRepository,
                                FerramentaService ferramentaService,
                                CategoriaService categoriaService) {
        this.ferramentaRepository = ferramentaRepository;
        this.ferramentaService = ferramentaService;
        this.categoriaService = categoriaService;
    }

    // 1. CADASTRAR (POST)
    @PostMapping
    public ResponseEntity<?> createFerramenta(@RequestBody Ferramenta ferramenta) {
        try {
            // Validação do nome
            if (ferramenta.getNome() == null || ferramenta.getNome().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("O campo 'nome' é obrigatório.");
            }

            // Validação do preço
            if (ferramenta.getPreco() != null && ferramenta.getPreco() < 0) {
                return ResponseEntity.badRequest().body("ALERTA: Não é permitido preço negativo.");
            }

            // Validação da quantidade em estoque
            if (ferramenta.getQuantidadeEstoque() != null && ferramenta.getQuantidadeEstoque() < 0) {
                return ResponseEntity.badRequest().body("ALERTA: Quantidade em estoque não pode ser negativa.");
            }

            // Validação e processamento da categoria (usando ID)
            if (ferramenta.getCategoria() != null && ferramenta.getCategoria().getId() != null) {
                Optional<Categoria> categoriaExistente = categoriaService.findById(ferramenta.getCategoria().getId());
                if (categoriaExistente.isPresent()) {
                    ferramenta.setCategoria(categoriaExistente.get());
                } else {
                    return ResponseEntity.badRequest().body("Categoria não encontrada com ID: " + ferramenta.getCategoria().getId());
                }
            } else {
                ferramenta.setCategoria(null);
            }

            // Garante valores padrão
            if (ferramenta.getDisponivel() == null) {
                ferramenta.setDisponivel(true);
            }

            Ferramenta savedFerramenta = ferramentaRepository.save(ferramenta);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedFerramenta);

        } catch (Exception e) {
            System.err.println("Erro no cadastro de Ferramenta: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro no cadastro de ferramenta. Causa: " + e.getMessage());
        }
    }

    // 2. ATUALIZAR FERRAMENTA (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFerramenta(@PathVariable Long id, @RequestBody Ferramenta ferramentaAtualizada) {
        try {
            Optional<Ferramenta> ferramentaExistente = ferramentaRepository.findByIdWithCategoria(id);
            if (ferramentaExistente.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Ferramenta ferramenta = ferramentaExistente.get();

            // Atualiza os campos básicos
            if (ferramentaAtualizada.getNome() != null) {
                ferramenta.setNome(ferramentaAtualizada.getNome());
            }
            if (ferramentaAtualizada.getMarca() != null) {
                ferramenta.setMarca(ferramentaAtualizada.getMarca());
            }
            if (ferramentaAtualizada.getPreco() != null) {
                if (ferramentaAtualizada.getPreco() < 0) {
                    return ResponseEntity.badRequest().body("ALERTA: Não é permitido preço negativo.");
                }
                ferramenta.setPreco(ferramentaAtualizada.getPreco());
            }
            
            if (ferramentaAtualizada.getQuantidadeEstoque() != null) {
                if (ferramentaAtualizada.getQuantidadeEstoque() < 0) {
                    return ResponseEntity.badRequest().body("ALERTA: Quantidade em estoque não pode ser negativa.");
                }
                ferramenta.setQuantidadeEstoque(ferramentaAtualizada.getQuantidadeEstoque());
            }
            if (ferramentaAtualizada.getQuantidadeMinimaEstoque() != null) {
                ferramenta.setQuantidadeMinimaEstoque(ferramentaAtualizada.getQuantidadeMinimaEstoque());
            }
            if (ferramentaAtualizada.getQuantidadeMaximaEstoque() != null) {
                ferramenta.setQuantidadeMaximaEstoque(ferramentaAtualizada.getQuantidadeMaximaEstoque());
            }
            if (ferramentaAtualizada.getDisponivel() != null) {
                ferramenta.setDisponivel(ferramentaAtualizada.getDisponivel());
            }

            // Validação e atualização da categoria
            if (ferramentaAtualizada.getCategoria() != null && ferramentaAtualizada.getCategoria().getId() != null) {
                Optional<Categoria> categoriaExistente = categoriaService.findById(ferramentaAtualizada.getCategoria().getId());
                if (categoriaExistente.isPresent()) {
                    ferramenta.setCategoria(categoriaExistente.get());
                } else {
                    return ResponseEntity.badRequest().body("Categoria não encontrada com ID: " + ferramentaAtualizada.getCategoria().getId());
                }
            } else {
                ferramenta.setCategoria(null);
            }

            Ferramenta ferramentaSalva = ferramentaRepository.save(ferramenta);
            return ResponseEntity.ok(ferramentaSalva);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao atualizar ferramenta: " + e.getMessage());
        }
    }
    
    // 3. REGISTRAR DEVOLUÇÃO (PUT) 
    @PutMapping("/devolver/{id}")
    public ResponseEntity<?> registrarDevolucao(@PathVariable Long id) {
        try {
            ferramentaService.aumentarEstoque(id);
            Optional<Ferramenta> ferramenta = ferramentaRepository.findByIdWithCategoria(id);
            if (ferramenta.isPresent()) {
                return ResponseEntity.ok("Devolução registrada com sucesso para: " + ferramenta.get().getNome());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro ao registrar devolução: " + e.getMessage());
        }
    }

    // 4. LISTAR TODOS COM CATEGORIA (GET) - USANDO JOIN FETCH
    @GetMapping
    public ResponseEntity<List<Ferramenta>> getAllFerramentas() {
        List<Ferramenta> ferramentas = ferramentaRepository.findAllWithCategoria();
        return ResponseEntity.ok(ferramentas);
    }

    // 5. BUSCAR POR ID COM CATEGORIA (GET) - USANDO JOIN FETCH
    @GetMapping("/{id}")
    public ResponseEntity<Ferramenta> getFerramentaById(@PathVariable Long id) {
        Optional<Ferramenta> ferramenta = ferramentaRepository.findByIdWithCategoria(id);
        return ferramenta.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // 6. DELETAR (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFerramenta(@PathVariable Long id) {
        if (!ferramentaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        ferramentaRepository.deleteById(id);
        return ResponseEntity.ok("Ferramenta excluída com sucesso!");
    }

    // 7. LISTAR DISPONÍVEIS COM CATEGORIA (GET) - USANDO JOIN FETCH
    @GetMapping("/disponiveis")
    public ResponseEntity<List<Ferramenta>> getFerramentasDisponiveis() {
        List<Ferramenta> ferramentas = ferramentaRepository.findDisponiveisWithCategoria();
        return ResponseEntity.ok(ferramentas);
    }

    // 8. BUSCAR POR MARCA COM CATEGORIA (GET) - USANDO JOIN FETCH
    @GetMapping("/buscar/marca/{marca}")
    public ResponseEntity<List<Ferramenta>> getFerramentasPorMarca(@PathVariable String marca) {
        List<Ferramenta> ferramentas = ferramentaRepository.findByMarcaWithCategoria(marca);
        return ResponseEntity.ok(ferramentas);
    }

    // 9. BUSCAR POR CATEGORIA (GET)
    @GetMapping("/buscar/categoria/{categoriaId}")
    public ResponseEntity<List<Ferramenta>> getFerramentasPorCategoria(@PathVariable Long categoriaId) {
        List<Ferramenta> ferramentas = ferramentaRepository.findByCategoriaId(categoriaId);
        return ResponseEntity.ok(ferramentas);
    }

    // 10. FERRAMENTAS SEM CATEGORIA (GET)
    @GetMapping("/sem-categoria")
    public ResponseEntity<List<Ferramenta>> getFerramentasSemCategoria() {
        List<Ferramenta> ferramentas = ferramentaRepository.findByCategoriaIsNull();
        return ResponseEntity.ok(ferramentas);
    }

    // 11. REGISTRAR EMPRÉSTIMO (DIMINUIR ESTOQUE)
    @PutMapping("/emprestar/{id}")
    public ResponseEntity<?> registrarEmprestimo(@PathVariable Long id) {
        try {
            ferramentaService.diminuirEstoque(id);
            Optional<Ferramenta> ferramenta = ferramentaRepository.findByIdWithCategoria(id);
            if (ferramenta.isPresent()) {
                return ResponseEntity.ok("Empréstimo registrado com sucesso para: " + ferramenta.get().getNome());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro ao registrar empréstimo: " + e.getMessage());
        }
    }

    // 12. RELATÓRIO ALERTA DEVEDORES (GET) 
    @GetMapping("/alerta-devedores")
    public ResponseEntity<Void> getFerramentasComAlertaDevedor() {
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
                .header("Location", "/emprestimos/relatorios/devedores-em-atraso")
                .build();
    }

    // 13. RELATÓRIO CUSTO TOTAL (GET)
    @GetMapping("/relatorios/custo-total")
    public ResponseEntity<Map<String, Object>> getCustoTotalEstoque() {
        try {
            Map<String, Object> resultado = ferramentaService.calcularCustoTotalEstoque();
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            Map<String, Object> erro = new HashMap<>();
            erro.put("mensagem", "Erro ao gerar relatório de custos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erro);
        }
    }

    // 14. RELATÓRIO QUANTIDADE POR CATEGORIA (GET)
    @GetMapping("/relatorios/quantidade-por-categoria")
    public ResponseEntity<List<Object[]>> getQuantidadeProdutosPorCategoria() {
        List<Object[]> resultado = ferramentaRepository.findQuantidadeProdutosPorCategoria();
        return ResponseEntity.ok(resultado);
    }

    // 15. RELATÓRIO FERRAMENTAS COM ESTOQUE BAIXO (GET)
    @GetMapping("/relatorios/estoque-baixo")
    public ResponseEntity<List<Ferramenta>> getFerramentasComEstoqueBaixo() {
        List<Ferramenta> todasFerramentas = ferramentaRepository.findAllWithCategoria();
        List<Ferramenta> estoqueBaixo = todasFerramentas.stream()
                .filter(f -> {
                    Integer estoqueAtual = f.getQuantidadeEstoque() != null ? f.getQuantidadeEstoque() : 0;
                    Integer estoqueMinimo = f.getQuantidadeMinimaEstoque() != null ? f.getQuantidadeMinimaEstoque() : 0;
                    return estoqueAtual <= estoqueMinimo;
                })
                .toList();
        return ResponseEntity.ok(estoqueBaixo);
    }

    // 16. FERRAMENTAS COM PREÇO NEGATIVO (ALERTA)
    @GetMapping("/preco-negativo")
    public ResponseEntity<List<Ferramenta>> getFerramentasComPrecoNegativo() {
        List<Ferramenta> ferramentas = ferramentaRepository.findByPrecoLessThan(0.0);
        // Carregar categorias manualmente
        ferramentas.forEach(f -> {
            if (f.getCategoria() != null && f.getCategoria().getId() != null) {
                // Forçar carregamento da categoria
                categoriaService.findById(f.getCategoria().getId()).ifPresent(f::setCategoria);
            }
        });
        return ResponseEntity.ok(ferramentas);
    }
}