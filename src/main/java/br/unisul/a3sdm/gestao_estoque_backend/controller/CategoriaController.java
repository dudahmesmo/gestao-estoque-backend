package br.unisul.a3sdm.gestao_estoque_backend.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.unisul.a3sdm.gestao_estoque_backend.dto.CategoriaDTO;
import br.unisul.a3sdm.gestao_estoque_backend.model.Categoria;
import br.unisul.a3sdm.gestao_estoque_backend.service.CategoriaService;

@RestController
@RequestMapping("/categorias")
@CrossOrigin(origins = "*") 
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Converter Entity para DTO
    private CategoriaDTO toDTO(Categoria categoria) {
        return new CategoriaDTO(categoria.getId(), categoria.getNome());
    }

    // Converter DTO para Entity
    private Categoria toEntity(CategoriaDTO dto) {
        Categoria categoria = new Categoria();
        categoria.setId(dto.getId());
        categoria.setNome(dto.getNome());
        return categoria;
    }

    // 1. CADASTRAR (POST)
    @PostMapping
    public ResponseEntity<CategoriaDTO> createCategoria(@RequestBody @NonNull CategoriaDTO novaCategoriaDTO) {
        System.out.println("=== RECEBENDO CADASTRO DE CATEGORIA ===");
        System.out.println("Nome: " + novaCategoriaDTO.getNome());
        
        if (novaCategoriaDTO.getNome() == null || novaCategoriaDTO.getNome().trim().isEmpty()) {
            System.out.println("ERRO: Nome da categoria é obrigatório");
            return ResponseEntity.badRequest().build();
        }
        
        Categoria categoria = toEntity(novaCategoriaDTO);
        Categoria salva = categoriaService.save(categoria);
        System.out.println("Categoria cadastrada com ID: " + salva.getId());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(salva));
    }

    // 2. LISTAR TODOS (GET)
    @GetMapping
    public ResponseEntity<List<CategoriaDTO>> getAllCategorias() {
        System.out.println("=== LISTANDO TODAS AS CATEGORIAS ===");
        List<Categoria> categorias = categoriaService.findAll();
        System.out.println("Total encontrado: " + categorias.size());
        
        List<CategoriaDTO> categoriasDTO = categorias.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(categoriasDTO);
    }

    // 3. BUSCAR POR ID (GET)
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaDTO> getCategoriaById(@PathVariable @NonNull Long id) {
        System.out.println("=== BUSCANDO CATEGORIA POR ID ===");
        System.out.println("ID solicitado: " + id);
        
        return categoriaService.findById(id)
                .map(categoria -> {
                    System.out.println("Categoria encontrada: " + categoria.getNome());
                    return ResponseEntity.ok(toDTO(categoria));
                })
                .orElseGet(() -> {
                    System.out.println("Categoria não encontrada para ID: " + id);
                    return ResponseEntity.notFound().build();
                });
    }

    // 4. BUSCAR POR NOME (GET) - NOVO ENDPOINT IMPORTANTE!
    @GetMapping("/buscar/{nome}")
    public ResponseEntity<CategoriaDTO> getCategoriaByNome(@PathVariable @NonNull String nome) {
        System.out.println("=== BUSCANDO CATEGORIA POR NOME ===");
        System.out.println("Nome solicitado: " + nome);
        
        return categoriaService.findByNome(nome)
                .map(categoria -> {
                    System.out.println("Categoria encontrada: " + categoria.getNome());
                    return ResponseEntity.ok(toDTO(categoria));
                })
                .orElseGet(() -> {
                    System.out.println("Categoria não encontrada para nome: " + nome);
                    return ResponseEntity.notFound().build();
                });
    }

    // 5. ATUALIZAR (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDTO> updateCategoria(@PathVariable @NonNull Long id, 
                                                       @RequestBody @NonNull CategoriaDTO categoriaAtualizadaDTO) {
        System.out.println("=== ATUALIZANDO CATEGORIA ===");
        System.out.println("ID: " + id);
        System.out.println("Novo nome: " + categoriaAtualizadaDTO.getNome());
        
        return categoriaService.findById(id)
                .map(categoria -> {
                    if (categoriaAtualizadaDTO.getNome() != null) {
                        categoria.setNome(categoriaAtualizadaDTO.getNome());
                    }
                    Categoria atualizada = categoriaService.save(categoria);
                    System.out.println("Categoria atualizada com sucesso");
                    return ResponseEntity.ok(toDTO(atualizada));
                })
                .orElseGet(() -> {
                    System.out.println("Categoria não encontrada para atualização");
                    return ResponseEntity.notFound().build();
                });
    }

    // 6. EXCLUIR (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoria(@PathVariable @NonNull Long id) {
        System.out.println("=== EXCLUINDO CATEGORIA ===");
        System.out.println("ID: " + id);
        
        if (categoriaService.existsById(id)) {
            categoriaService.deleteById(id);
            System.out.println("Categoria excluída com sucesso");
            return ResponseEntity.noContent().build();
        } else {
            System.out.println("Categoria não encontrada para exclusão");
            return ResponseEntity.notFound().build();
        }
    }
}