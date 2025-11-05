package com.example.airecipeapplication.service;

import org.springframework.stereotype.Service;
import com.example.airecipeapplication.dto.RecipeHistory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecipeHistoryService {
    private final List<RecipeHistory> historyList = new ArrayList<>();
    private static final int MAX_HISTORY_SIZE = 50;

    // memoあり　→　履歴を保存
    public synchronized RecipeHistory saveRecipe(String ingredients, String recipe, String memo) {
        String id = UUID.randomUUID().toString();
        RecipeHistory history = new RecipeHistory(id, ingredients, recipe, memo, LocalDateTime.now());
        historyList.add(0, history);

        if (historyList.size() > MAX_HISTORY_SIZE) {
            historyList.subList(MAX_HISTORY_SIZE, historyList.size()).clear();
        }

        return history;
    }
    
    // memoなし → オーバーロード
    public synchronized RecipeHistory saveRecipe(String ingredients, String recipe) {
        return saveRecipe(ingredients, recipe, "");
    }

    // 全件取得
    public synchronized List<RecipeHistory> getAll() {
        return new ArrayList<>(historyList);
    }

    // 指定数取得
    public synchronized List<RecipeHistory> getRecentHistory(int limit) {
        return historyList.stream().limit(limit).collect(Collectors.toList());
    }

    // IDで取得
    public synchronized Optional<RecipeHistory> findById(String id) {
        return historyList.stream().filter(h -> h.getId().equals(id)).findFirst();
    }

    // 削除
    public synchronized boolean deleteHistory(String id) {
        return historyList.removeIf(history -> history.getId().equals(id));
    }

    // 全削除
    public synchronized void clearAllHistory() {
        historyList.clear();
    }
    
    // 履歴検索（キーワードで材料またはレシピを検索）
    public synchronized List<RecipeHistory> search(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return new ArrayList<>(historyList);
        }

        return historyList.stream()
                .filter(h -> (h.getIngredients() != null && h.getIngredients().contains(keyword)) ||
                             (h.getRecipe() != null && h.getRecipe().contains(keyword)) ||
                             (h.getMemo() != null && h.getMemo().contains(keyword)))
                .collect(Collectors.toList());
    }
}
