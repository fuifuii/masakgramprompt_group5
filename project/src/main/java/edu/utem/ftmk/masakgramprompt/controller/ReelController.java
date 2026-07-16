package edu.utem.ftmk.masakgramprompt.controller;

import edu.utem.ftmk.masakgramprompt.model.Reel;
import edu.utem.ftmk.masakgramprompt.repository.ReelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ReelController {

    @Autowired
    private ReelRepository reelRepository;

    // Existing query mapping to view records
    @GetMapping("/reels")
    public List<Reel> getAllReels() {
        return reelRepository.findAll();
    }

    // New mutation mapping to accept inputs and save records down to MySQL
    @PostMapping("/reels")
    public Reel ingestNewReel(@RequestBody Reel newReel) {

        return reelRepository.save(newReel);
    }
}