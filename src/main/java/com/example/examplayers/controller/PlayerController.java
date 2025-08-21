package com.example.examplayers.controller;


import com.example.examplayers.entity.Indexer;
import com.example.examplayers.entity.Player;
import com.example.examplayers.repository.IndexerRepository;
import com.example.examplayers.repository.PlayerRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/player")
public class PlayerController {

    private final PlayerRepository playerRepository;
    private final IndexerRepository indexerRepository;

    public PlayerController(PlayerRepository playerRepository, IndexerRepository indexerRepository) {
        this.playerRepository = playerRepository;
        this.indexerRepository = indexerRepository;
    }

    // 1. List all players
    @GetMapping()
    public String listPlayers(Model model) {
        model.addAttribute("players", playerRepository.findAll());
        return "player/list.html";
    }

    // 2. Show form to add new player
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("player", new Player());
        model.addAttribute("indexers", indexerRepository.findAll());
        return "player/add.html";
    }

    // 2. Save new player with validation
    @PostMapping("/add")
    public String addPlayer(@Valid @ModelAttribute Player player, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("indexers", indexerRepository.findAll());
            return "player/add.html";
        }

        Indexer indexer = indexerRepository.findById(player.getIndexerId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid indexer ID"));
        player.setIndexer(indexer);

        playerRepository.save(player);
        return "redirect:/player";
    }

    // 3. Show form to edit player
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Player player = playerRepository.findById(id).orElseThrow();
        model.addAttribute("player", player);
        model.addAttribute("indexers", indexerRepository.findAll());
        return "player/edit.html";
    }

    // 4. Update player
    @PostMapping("/edit")
    public String updatePlayer(@Valid @ModelAttribute Player player, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("indexers", indexerRepository.findAll());
            return "player/edit.html";
        }

        Indexer indexer = indexerRepository.findById(player.getIndexerId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid indexer ID"));
        player.setIndexer(indexer);

        playerRepository.save(player);
        return "redirect:/player";
    }

    // 5. Delete player
    @GetMapping("/delete/{id}")
    public String deletePlayer(@PathVariable("id") Integer id) {
        playerRepository.deleteById(id);
        return "redirect:/player";
    }
}