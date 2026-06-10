"use client";

import { useState, useMemo, Suspense } from "react";
import { knowledgeArticles, knowledgeCategories } from "@/data/knowledge";
import { BookOpen, Search, Filter, ChevronDown, ChevronUp, Star } from "lucide-react";
import { useSearchParams } from "next/navigation";

export default function KnowledgeBasePage() {
  return (
    <Suspense fallback={<div className="text-center py-12 text-[var(--color-text-secondary)]">Ładowanie...</div>}>
      <KnowledgeBaseContent />
    </Suspense>
  );
}

function KnowledgeBaseContent() {
  const searchParams = useSearchParams();
  const initialQuery = searchParams.get("q") || "";
  const [searchQuery, setSearchQuery] = useState(initialQuery);
  const [selectedCategory, setSelectedCategory] = useState<string>("all");
  const [expandedArticle, setExpandedArticle] = useState<string | null>(null);
  const [favorites, setFavorites] = useState<string[]>([]);
  const [showFavoritesOnly, setShowFavoritesOnly] = useState(false);

  const filtered = useMemo(() => {
    let result = knowledgeArticles;
    if (showFavoritesOnly) {
      result = result.filter((a) => favorites.includes(a.id));
    }
    if (selectedCategory !== "all") {
      result = result.filter((a) => a.category === selectedCategory);
    }
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      result = result.filter(
        (a) =>
          a.title.toLowerCase().includes(q) ||
          a.content.toLowerCase().includes(q) ||
          a.tags.some((t) => t.toLowerCase().includes(q))
      );
    }
    return result;
  }, [searchQuery, selectedCategory, showFavoritesOnly, favorites]);

  const toggleFavorite = (id: string) => {
    setFavorites((prev) =>
      prev.includes(id) ? prev.filter((f) => f !== id) : [...prev, id]
    );
  };

  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-blue-600 to-indigo-700 rounded-xl flex items-center justify-center">
          <BookOpen size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Baza wiedzy i norm</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Normy elektryczne, przepisy, kategorie wiedzy</p>
        </div>
      </div>

      {/* Search and Filter */}
      <div className="flex flex-col md:flex-row gap-3 mb-6">
        <div className="relative flex-1">
          <Search size={18} className="absolute left-3 top-1/2 -translate-y-1/2 text-[var(--color-text-secondary)]" />
          <input
            type="text"
            placeholder="Szukaj po słowach kluczowych..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full pl-10 pr-4 py-2.5 rounded-lg bg-[var(--color-card)] border border-[var(--color-border)] text-sm focus:ring-2 focus:ring-[var(--color-orange)] focus:border-transparent outline-none"
          />
        </div>
        <div className="flex gap-2">
          <div className="relative">
            <Filter size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-[var(--color-text-secondary)]" />
            <select
              value={selectedCategory}
              onChange={(e) => setSelectedCategory(e.target.value)}
              className="pl-9 pr-8 py-2.5 rounded-lg bg-[var(--color-card)] border border-[var(--color-border)] text-sm appearance-none cursor-pointer focus:ring-2 focus:ring-[var(--color-orange)] outline-none"
            >
              <option value="all">Wszystkie kategorie</option>
              {knowledgeCategories.map((cat) => (
                <option key={cat} value={cat}>{cat}</option>
              ))}
            </select>
          </div>
          <button
            onClick={() => setShowFavoritesOnly(!showFavoritesOnly)}
            className={`px-4 py-2.5 rounded-lg border text-sm flex items-center gap-2 transition-colors ${
              showFavoritesOnly
                ? "bg-[var(--color-orange)] text-white border-[var(--color-orange)]"
                : "bg-[var(--color-card)] border-[var(--color-border)] text-[var(--color-text-secondary)] hover:border-[var(--color-orange)]"
            }`}
          >
            <Star size={16} />
            Ulubione
          </button>
        </div>
      </div>

      <p className="text-sm text-[var(--color-text-secondary)] mb-4">
        Znaleziono: {filtered.length} artykułów
      </p>

      {/* Articles */}
      <div className="space-y-3">
        {filtered.map((article) => (
          <div
            key={article.id}
            className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden card-hover"
          >
            <div
              className="flex items-start gap-4 p-4 cursor-pointer"
              onClick={() => setExpandedArticle(expandedArticle === article.id ? null : article.id)}
            >
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <span className="text-xs px-2 py-0.5 rounded-full bg-[var(--color-navy)]/10 text-[var(--color-navy)] dark:bg-[var(--color-orange)]/10 dark:text-[var(--color-orange)]">
                    {article.category}
                  </span>
                  {article.norm && (
                    <span className="text-xs px-2 py-0.5 rounded-full bg-[var(--color-orange)]/10 text-[var(--color-orange)]">
                      {article.norm}
                    </span>
                  )}
                </div>
                <h3 className="font-semibold text-[var(--color-text)]">{article.title}</h3>
                <div className="flex flex-wrap gap-1 mt-2">
                  {article.tags.slice(0, 5).map((tag) => (
                    <span key={tag} className="text-xs text-[var(--color-text-secondary)] bg-[var(--color-bg)] px-2 py-0.5 rounded">
                      #{tag}
                    </span>
                  ))}
                </div>
              </div>
              <div className="flex items-center gap-2 flex-shrink-0">
                <button
                  onClick={(e) => { e.stopPropagation(); toggleFavorite(article.id); }}
                  className="p-1.5 rounded-lg hover:bg-[var(--color-bg)] transition-colors"
                >
                  <Star
                    size={18}
                    className={favorites.includes(article.id) ? "fill-[var(--color-orange)] text-[var(--color-orange)]" : "text-[var(--color-text-secondary)]"}
                  />
                </button>
                {expandedArticle === article.id ? (
                  <ChevronUp size={20} className="text-[var(--color-text-secondary)]" />
                ) : (
                  <ChevronDown size={20} className="text-[var(--color-text-secondary)]" />
                )}
              </div>
            </div>
            {expandedArticle === article.id && (
              <div className="px-4 pb-4 border-t border-[var(--color-border)] pt-4 animate-fade-in">
                <div className="prose prose-sm dark:prose-invert max-w-none text-[var(--color-text)] whitespace-pre-line text-sm leading-relaxed">
                  {article.content}
                </div>
              </div>
            )}
          </div>
        ))}
        {filtered.length === 0 && (
          <div className="text-center py-12 text-[var(--color-text-secondary)]">
            <BookOpen size={48} className="mx-auto mb-4 opacity-30" />
            <p>Nie znaleziono artykułów pasujących do wyszukiwania.</p>
          </div>
        )}
      </div>
    </div>
  );
}
