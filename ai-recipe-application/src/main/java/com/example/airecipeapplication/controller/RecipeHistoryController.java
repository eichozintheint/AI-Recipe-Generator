package com.example.airecipeapplication.controller;

import com.example.airecipeapplication.dto.RecipeHistory;
import com.example.airecipeapplication.service.RecipeHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class RecipeHistoryController {

    @Autowired
    private RecipeHistoryService recipeHistoryService;
    
    // 保存 (お気に入り追加)
    @PostMapping("/favorites")
    public RecipeHistory saveFavorite(@RequestBody RecipeHistory history) {
        // mark as favorite
        RecipeHistory fav = recipeHistoryService.saveRecipe(history.getIngredients(), history.getRecipe(), history.getMemo());
        fav.setFavorite(true); // <- need to add favorite field in RecipeHistory
        return fav;
    }

    // GET お気に入り一覧
    @GetMapping("/favorites")
    public List<RecipeHistory> getAllFavorites() {
        return recipeHistoryService.getAll()
                .stream()
                .filter(RecipeHistory::isFavorite) // only return favorites
                .collect(Collectors.toList());
    }

    // メモ編集
    @PutMapping("/{id}/memo")
    public ResponseEntity<?> updateMemo(@PathVariable String id, @RequestBody Map<String, String> body) {
        Optional<RecipeHistory> recipeOpt = recipeHistoryService.findById(id);
        if (recipeOpt.isPresent()) {
            recipeOpt.get().setMemo(body.get("memo"));
            return ResponseEntity.ok(recipeOpt.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public List<RecipeHistory> getAll() {
        return recipeHistoryService.getAll();
    }

    @GetMapping("/{id}")
    public RecipeHistory getById(@PathVariable String id) {
        return recipeHistoryService.findById(id)
                .orElseThrow(() -> new RuntimeException("履歴が見つかりません: " + id));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        recipeHistoryService.deleteHistory(id);
    }

    @DeleteMapping("/clear")
    public void clearAll() {
        recipeHistoryService.clearAllHistory();
    }
    
    @GetMapping("/search")
    public List<RecipeHistory> searchHistory(@RequestParam String keyword) {
        return recipeHistoryService.search(keyword);
    }
}