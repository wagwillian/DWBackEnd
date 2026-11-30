package br.com.motostore.controller;

import br.com.motostore.model.Moto;
import br.com.motostore.model.Venda;
import br.com.motostore.repository.ClienteRepository;
import br.com.motostore.repository.MotoRepository;
import br.com.motostore.repository.VendaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {
    private final VendaRepository vendaRepository;
    private final ClienteRepository clienteRepository;
    private final MotoRepository motoRepository;

    public VendaController(VendaRepository vendaRepository,
                           ClienteRepository clienteRepository,
                           MotoRepository motoRepository) {
        this.vendaRepository = vendaRepository;
        this.clienteRepository = clienteRepository;
        this.motoRepository = motoRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> criar(@Valid @RequestBody Venda venda) {
        if (!clienteRepository.existsById(venda.getClienteId())) {
            return ResponseEntity.badRequest().body("Cliente não encontrado.");
        }
        Moto moto = motoRepository.findById(venda.getMotoId()).orElse(null);
        if (moto == null) return ResponseEntity.badRequest().body("Motocicleta não encontrada.");
        if (!Boolean.TRUE.equals(moto.getEstoque())) {
            return ResponseEntity.badRequest().body("Motocicleta indisponível para venda.");
        }
        if (venda.getQuantidade() != 1) {
            return ResponseEntity.badRequest().body("Cada venda deve registrar uma motocicleta (quantidade = 1).");
        }

        moto.setEstoque(false);
        motoRepository.save(moto);
        venda.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaRepository.save(venda));
    }

    @GetMapping
    public List<Venda> listar() {
        return vendaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venda> buscarPorId(@PathVariable Long id) {
        return vendaRepository.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody Venda dados) {
        Venda venda = vendaRepository.findById(id).orElse(null);
        if (venda == null) return ResponseEntity.notFound().build();
        if (!clienteRepository.existsById(dados.getClienteId())) {
            return ResponseEntity.badRequest().body("Cliente não encontrado.");
        }
        if (!motoRepository.existsById(dados.getMotoId())) {
            return ResponseEntity.badRequest().body("Motocicleta não encontrada.");
        }
        if (dados.getQuantidade() != 1) {
            return ResponseEntity.badRequest().body("Cada venda deve registrar uma motocicleta (quantidade = 1).");
        }
        // A atualização altera os dados da venda; o controle de estoque é feito no cadastro.
        venda.setClienteId(dados.getClienteId());
        venda.setMotoId(dados.getMotoId());
        venda.setQuantidade(dados.getQuantidade());
        return ResponseEntity.ok(vendaRepository.save(venda));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Venda venda = vendaRepository.findById(id).orElse(null);
        if (venda == null) return ResponseEntity.notFound().build();

        // Ao cancelar/excluir uma venda, a moto volta a ficar disponível.
        motoRepository.findById(venda.getMotoId()).ifPresent(moto -> {
            moto.setEstoque(true);
            motoRepository.save(moto);
        });
        vendaRepository.delete(venda);
        return ResponseEntity.noContent().build();
    }
}
