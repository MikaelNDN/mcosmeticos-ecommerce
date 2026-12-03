package com.example.catalogo.modules.cart.service;

import com.example.catalogo.modules.account.model.Usuario;
import com.example.catalogo.modules.cart.dto.AdicionarItemCarrinhoDTO;
import com.example.catalogo.modules.cart.dto.CarrinhoResponseDTO;
import com.example.catalogo.modules.cart.model.Carrinho;
import com.example.catalogo.modules.cart.model.ItemCarrinho;
import com.example.catalogo.modules.cart.repository.CarrinhoRepository;
import com.example.catalogo.modules.catalog.model.Perfume;
import com.example.catalogo.modules.catalog.repository.PerfumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CarrinhoService {

    private final CarrinhoRepository carrinhoRepository;
    private final PerfumeRepository perfumeRepository;

    public CarrinhoService(CarrinhoRepository carrinhoRepository, PerfumeRepository perfumeRepository) {
        this.carrinhoRepository = carrinhoRepository;
        this.perfumeRepository = perfumeRepository;
    }

    @Transactional
    public Carrinho buscarOuCriarEntidade(Usuario usuario) {
        return carrinhoRepository.findByUsuarioId(usuario.getId())
                .orElseGet(() -> {
                    Carrinho novo = new Carrinho();
                    novo.setUsuario(usuario);
                    return carrinhoRepository.save(novo);
                });
    }

    @Transactional
    public CarrinhoResponseDTO buscarCarrinho(Usuario usuario) {
        return CarrinhoResponseDTO.fromEntity(buscarOuCriarEntidade(usuario));
    }

    @Transactional
    public CarrinhoResponseDTO adicionarItem(Usuario usuario, AdicionarItemCarrinhoDTO dto) {
        Carrinho carrinho = buscarOuCriarEntidade(usuario);

        Perfume perfume = perfumeRepository.findById(dto.perfumeId())
                .orElseThrow(() -> new IllegalArgumentException("Perfume não encontrado."));

        if (!perfume.isAtivo()) {
            throw new IllegalStateException("Este perfume não está disponível para venda.");
        }

        ItemCarrinho itemExistente = carrinho.getItens().stream()
                .filter(i -> i.getPerfume().getId().equals(perfume.getId()))
                .findFirst()
                .orElse(null);

        int novaQuantidade = (itemExistente != null ? itemExistente.getQuantidade() : 0) + dto.quantidade();

        if (novaQuantidade > perfume.getEstoque()) {
            throw new IllegalStateException(
                    "Estoque insuficiente. Disponível: " + perfume.getEstoque() + " unidade(s)."
            );
        }

        if (itemExistente != null) {
            itemExistente.setQuantidade(novaQuantidade);
        } else {
            ItemCarrinho novoItem = new ItemCarrinho();
            novoItem.setCarrinho(carrinho);
            novoItem.setPerfume(perfume);
            novoItem.setQuantidade(dto.quantidade());
            carrinho.getItens().add(novoItem);
        }

        carrinho.atualizarTimestamp();
        return CarrinhoResponseDTO.fromEntity(carrinhoRepository.save(carrinho));
    }

    @Transactional
    public CarrinhoResponseDTO atualizarQuantidade(Usuario usuario, UUID perfumeId, int quantidade) {
        Carrinho carrinho = buscarOuCriarEntidade(usuario);

        ItemCarrinho item = carrinho.getItens().stream()
                .filter(i -> i.getPerfume().getId().equals(perfumeId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no carrinho."));

        if (quantidade > item.getPerfume().getEstoque()) {
            throw new IllegalStateException(
                    "Estoque insuficiente. Disponível: " + item.getPerfume().getEstoque() + " unidade(s)."
            );
        }

        item.setQuantidade(quantidade);
        carrinho.atualizarTimestamp();
        return CarrinhoResponseDTO.fromEntity(carrinhoRepository.save(carrinho));
    }

    @Transactional
    public CarrinhoResponseDTO removerItem(Usuario usuario, UUID perfumeId) {
        Carrinho carrinho = buscarOuCriarEntidade(usuario);
        carrinho.getItens().removeIf(i -> i.getPerfume().getId().equals(perfumeId));
        carrinho.atualizarTimestamp();
        return CarrinhoResponseDTO.fromEntity(carrinhoRepository.save(carrinho));
    }

    @Transactional
    public void limparCarrinho(Usuario usuario) {
        Carrinho carrinho = buscarOuCriarEntidade(usuario);
        carrinho.getItens().clear();
        carrinho.atualizarTimestamp();
        carrinhoRepository.save(carrinho);
    }
}