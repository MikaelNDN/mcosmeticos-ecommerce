package com.example.catalogo.modules.catalog.controller;

import com.example.catalogo.modules.catalog.dto.PerfumeCadastroDTO;
import com.example.catalogo.modules.catalog.dto.PerfumeResponseDTO;
import com.example.catalogo.modules.catalog.service.PerfumeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/perfumes")
@CrossOrigin(origins = "http://localhost:3000")
public class PerfumeController {

    private final PerfumeService service;

    public PerfumeController(PerfumeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PerfumeResponseDTO> cadastrar(@RequestBody @Valid PerfumeCadastroDTO dto) {
        PerfumeResponseDTO perfumeCriado = service.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(perfumeCriado);
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PerfumeResponseDTO> fazerUploadImagem(
            @PathVariable UUID id,
            @RequestParam("imagem") MultipartFile file) {

        PerfumeResponseDTO perfumeAtualizado = service.atualizarImagem(id, file);
        return ResponseEntity.ok(perfumeAtualizado);
    }

    @GetMapping
    public ResponseEntity<Page<PerfumeResponseDTO>> listarCatalogo(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String marca,
            @PageableDefault(page = 0, size = 10, sort = "nome") Pageable pageable) {

        if (marca != null && !marca.isEmpty()) {
            return ResponseEntity.ok(service.buscarPorMarca(marca, pageable));
        } else if (nome != null && !nome.isEmpty()) {
            return ResponseEntity.ok(service.buscarPorNome(nome, pageable));
        }

        return ResponseEntity.ok(service.listarTodos(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerfumeResponseDTO> atualizar(
            @PathVariable UUID id,
            @RequestBody @Valid PerfumeCadastroDTO dto) {

        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PerfumeResponseDTO> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }
}