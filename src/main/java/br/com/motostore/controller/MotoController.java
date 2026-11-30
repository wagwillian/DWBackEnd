package br.com.motostore.controller;

import br.com.motostore.model.Moto;
import br.com.motostore.repository.MotoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/motos")
public class MotoController {
    private final MotoRepository repository;

    public MotoController(MotoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Moto> criar(@Valid @RequestBody Moto moto) {
        moto.setId(null);
        if (moto.getEstoque() == null) moto.setEstoque(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(moto));
    }

    @GetMapping
    public List<Moto> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Moto> buscarPorId(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Moto> atualizar(@PathVariable Long id,
                                           @Valid @RequestBody Moto dados) {
        return repository.findById(id).map(moto -> {
            moto.setMarca(dados.getMarca());
            moto.setModelo(dados.getModelo());
            moto.setAno(dados.getAno());
            moto.setCilindrada(dados.getCilindrada());
            moto.setPreco(dados.getPreco());
            moto.setEstoque(dados.getEstoque());
            return ResponseEntity.ok(repository.save(moto));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!repository.existsById(id)) return ResponseEntity.notFound().build();
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
