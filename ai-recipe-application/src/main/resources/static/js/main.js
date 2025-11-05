const input = document.getElementById("ingredients");
const resultDiv = document.getElementById("result");
const recipeContent = document.getElementById("recipe-content");
const loading = document.getElementById("loading");
const error = document.getElementById("error");
const charCount = document.getElementById("charCount");
const favoriteBtn = document.getElementById("favoriteBtn");

const maxLength = 500;
const minLength = 3;
const invalidPattern = /[^a-zA-Z0-9ぁ-んァ-ヶ一-龯、,，．.\s・\-]/;

let currentRecipeData = null;
let favoritesVisible = false;

// リアルタイムバリデーション
input.addEventListener("input", () => {
    const len = input.value.length;
    charCount.textContent = `${len}/${maxLength}`;
    charCount.style.color = len > 450 ? "#e67e22" : "#7f8c8d";
    if (invalidPattern.test(input.value)) error.textContent = "材料には使用できない文字が含まれています";
    else if (len > 0 && len < minLength) error.textContent = `材料は${minLength}文字以上入力してください`;
    else error.textContent = "";
});

// Recipe生成
async function generateRecipe() {
    const ingredients = input.value.trim();
    if (!ingredients || ingredients.length < minLength || ingredients.length > maxLength || invalidPattern.test(ingredients)) {
        error.textContent = "材料の入力が不正です";
        return;
    }
    error.textContent = "";
    loading.style.display = "block";
    recipeContent.innerHTML = "";

    try {
        const response = await fetch("/api/recipe/generate", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({ingredients})
        });
        const data = await response.json();
        const recipeText = data.recipe || "レシピを取得できませんでした。";
        displayRecipe(recipeText);

        const existsRes = await fetch("/api/history/exists", {
            method: "POST",
            headers: {"Content-Type":"application/json"},
            body: JSON.stringify({ingredients, recipe: recipeText})
        });
        const existsData = await existsRes.json();
        if (!existsData.exists) {
            await fetch("/api/history", {
                method: "POST",
                headers: {"Content-Type":"application/json"},
                body: JSON.stringify({ingredients, recipe: recipeText})
            });
        }

    } catch (err) {
        showError("通信エラー: " + err.message);
    } finally {
        loading.style.display = "none";
    }
}

function displayRecipe(recipe) {
    recipeContent.innerHTML = '<pre class="recipe-text">' + escapeHtml(recipe) + '</pre>';
    resultDiv.style.display = 'block';
    setTimeout(() => resultDiv.style.opacity = '1', 50);
    currentRecipeData = {ingredients: input.value.trim(), recipe};
    favoriteBtn.disabled = false;
    favoriteBtn.textContent = '⭐ お気に入りに追加';
}

// メモ付きでお気に入りに追加
async function addToFavorites() {
    if (!currentRecipeData) { alert("保存するレシピがありません"); return; }
    const memo = prompt("メモを入力してください（任意）:");
    if (memo === null) return;

    try {
        const res = await fetch("/api/history/favorites", {
            method: "POST",
            headers: {"Content-Type":"application/json"},
            body: JSON.stringify({...currentRecipeData, memo: memo || ''})
        });
        if (!res.ok) throw new Error("サーバーでお気に入り追加に失敗");

        alert("お気に入りに追加しました！");
        favoriteBtn.disabled = true;
        favoriteBtn.textContent = "✓ 追加済み";

        await loadFavorites();
    } catch (err) {
        console.error(err);
        alert("お気に入り追加に失敗しました: " + err.message);
    }
}

// お気に入りを読み込む
async function loadFavorites() {
    const container = document.getElementById("favoritesList");
    container.innerHTML = "読み込み中...";
    try {
        const res = await fetch("/api/history/favorites");
        let favorites = await res.json();
        favorites = Array.isArray(favorites) ? favorites : [];

        if (favorites.length === 0) {
            container.innerHTML = "<p class='text-muted'>お気に入りはまだありません</p>";
            return;
        }

        container.innerHTML = favorites.map(fav => `
            <div class="border p-2 mb-2">
                <strong>材料:</strong> ${escapeHtml(fav.ingredients)}<br>
                <strong>レシピ:</strong> <pre class="recipe-display-box">${escapeHtml(fav.recipe)}</pre>
                <strong>メモ:</strong> ${escapeHtml(fav.memo || '')}
            </div>
        `).join("");

    } catch (err) {
        console.error(err);
        container.innerHTML = "<p class='text-danger'>お気に入りの取得に失敗しました</p>";
    }
}

// お気に入り表示を切り替える
async function toggleFavorites() {
    const container = document.getElementById("favoritesList");
    if (!favoritesVisible) {
        container.style.display = "block";
        await loadFavorites();
        favoritesVisible = true;
    } else {
        container.style.display = "none";
        favoritesVisible = false;
    }
}

// 履歴モダール
document.addEventListener("DOMContentLoaded", () => { window.historyModal = new bootstrap.Modal(document.getElementById("historyModal")); });
async function openHistoryModal(){ await loadHistory(); window.historyModal.show(); }

async function loadHistory(){
    try {
        const res = await fetch("/api/history");
        let data = await res.json();
        data = Array.isArray(data) ? data : [];
        const container = document.getElementById("historyList");
        if(data.length===0){ container.innerHTML="<p class='text-muted'>履歴はありません。</p>"; return; }
        container.innerHTML = data.map((item,index)=>{
            const id = item.id || index;
            return `
            <div class="border-bottom py-2">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <strong>${escapeHtml(item.ingredients || '')}</strong><br>
                        <small class="text-muted">${item.createdAt ? new Date(item.createdAt).toLocaleString("ja-JP") : ''}</small>
                    </div>
                    <div>
                        <button class="btn btn-sm btn-outline-info me-1" onclick="showHistoryDetail('${id}')">詳細</button>
                        <button class="btn btn-sm btn-outline-success me-1" onclick="reuseIngredients('${escapeHtml(item.ingredients || '')}')">再利用</button>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteHistory('${id}')">削除</button>
                    </div>
                </div>
            </div>`;
        }).join("");
    } catch(err){ console.error(err); document.getElementById("historyList").innerHTML="<p class='text-danger'>履歴取得に失敗しました。</p>"; }
}

// Utility
function showError(msg){ recipeContent.innerHTML = '<div class="error">❌ ' + escapeHtml(msg) + '</div>'; resultDiv.style.display='block'; resultDiv.style.opacity='1'; }
function escapeHtml(text){ const div=document.createElement('div'); div.textContent=text; return div.innerHTML; }
function reuseIngredients(ingredients){ input.value=ingredients; historyModal.hide(); window.scrollTo({top:0,behavior:"smooth"}); }
async function deleteHistory(id){ if(!confirm("この履歴を削除しますか？")) return; await fetch(`/api/history/${id}`,{method:"DELETE"}); loadHistory();}
async function clearAllHistory(){ if(!confirm("すべての履歴を削除しますか？")) return; await fetch("/api/history/clear",{method:"DELETE"}); loadHistory(); }

// === 履歴検索機能 ===
document.getElementById("historySearchBtn").addEventListener("click", searchHistory);
document.getElementById("historyClearSearchBtn").addEventListener("click", async () => {
    document.getElementById("historySearchInput").value = "";
    await loadHistory(); // 検索クリア → 全履歴再表示
});

async function searchHistory() {
    const keyword = document.getElementById("historySearchInput").value.trim();
    const historyList = document.getElementById("historyList");

    if (!keyword) {
        await loadHistory();
        return;
    }

    try {
        historyList.innerHTML = "検索中...";
        const res = await fetch(`/api/history/search?keyword=${encodeURIComponent(keyword)}`);
        const historyData = await res.json();
        displayHistoryResults(historyData, keyword);
    } catch (err) {
        historyList.innerHTML = "<p class='text-danger'>検索に失敗しました。</p>";
        console.error(err);
    }
}

function displayHistoryResults(historyData, keyword) {
    const container = document.getElementById("historyList");
    if (!Array.isArray(historyData) || historyData.length === 0) {
        container.innerHTML = `<p class='text-muted'>「${escapeHtml(keyword)}」の検索結果はありません。</p>`;
        return;
    }

    let html = `
        <div class="mb-2 text-secondary">
            「${escapeHtml(keyword)}」の検索結果: ${historyData.length}件
        </div>
    `;

    const regex = new RegExp(`(${escapeRegExp(keyword)})`, "gi");

    html += historyData.map((item, index) => {
        const id = item.id || index;
        const ingredients = escapeHtml(item.ingredients || "").replace(regex, "<mark>$1</mark>");
        const recipePreview = escapeHtml(item.recipe || "").substring(0, 80).replace(regex, "<mark>$1</mark>");
        const date = item.createdAt ? new Date(item.createdAt).toLocaleString("ja-JP") : "";

        return `
        <div class="border-bottom py-2">
            <div class="d-flex justify-content-between align-items-center">
                <div>
                    <strong>${ingredients}</strong><br>
                    <small class="text-muted">${date}</small><br>
                    <span class="text-muted">レシピプレビュー: ${recipePreview}...</span>
                </div>
                <div>
                    <button class="btn btn-sm btn-outline-info me-1" onclick="showHistoryDetail('${id}')">詳細</button>
                    <button class="btn btn-sm btn-outline-success me-1" onclick="reuseIngredients('${escapeHtml(item.ingredients)}')">再利用</button>
                </div>
            </div>
        </div>`;
    }).join("");

    container.innerHTML = html;
}

// 🔒 特殊文字エスケープ
function escapeRegExp(string) {
    return string.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}