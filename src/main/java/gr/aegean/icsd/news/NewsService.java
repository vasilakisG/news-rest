package gr.aegean.icsd.news;

import java.util.List;
import java.util.Locale;

public class NewsService {
    private final PersistenceManager database;
    private final NewsRepository repository = new NewsRepository();

    public NewsService(PersistenceManager database) {
        this.database = database;
    }

    // Καλείται στην εκκίνηση. Εισάγει τα παραδείγματα μόνο όταν η βάση είναι κενή.
    public boolean seedIfEmpty() {
        return database.inTransaction(em -> {
            if (repository.count(em) != 0) {
                return false;
            }
            for (News news : SampleData.createNews()) {
                repository.persist(em, news);
            }
            return true;
        });
    }

    public long count() {
        return database.inTransaction(em -> repository.count(em));
    }

    public News findById(Long id) {
        return database.inTransaction(em -> repository.findById(em, id));
    }

    // Για δημόσια ανάγνωση επιτρέπονται μόνο δημοσιευμένες ειδήσεις.
    public News getPublishedById(Long id) {
        News news = findById(id);
        if (news == null || news.getStatus() != NewsStatus.PUBLISHED) {
            throw new NewsNotFoundException("Published news not found: " + id);
        }
        return news;
    }

    // Βοηθητικό endpoint της τοπικής επίδειξης για έλεγχο δημιουργίας/ενημέρωσης.
    public News getDraftById(Long id) {
        News news = findById(id);
        if (news == null || news.getStatus() != NewsStatus.DRAFT) {
            throw new NewsNotFoundException("Draft not found: " + id);
        }
        return news;
    }

    public List<News> getPublishedNews() {
        return database.inTransaction(em -> repository.findPublished(em));
    }

    public List<News> searchPublishedByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
        return database.inTransaction(em -> repository.searchPublishedByTitle(em, normalizedKeyword));
    }

    public News createDraft(String title, String content, List<Category> categories) {
        String checkedTitle = checkTitle(title);
        String checkedContent = checkContent(content);
        List<Category> checkedCategories = checkCategories(categories);
        return database.inTransaction(em -> {
            News news = new News(checkedTitle, checkedContent, checkedCategories, NewsStatus.DRAFT);
            repository.persist(em, news);
            return news;
        });
    }

    public News updateDraftTitle(Long id, String title) {
        String checkedTitle = checkTitle(title);
        return database.inTransaction(em -> {
            News news = repository.findById(em, id);
            if (news == null) {
                throw new NewsNotFoundException("News not found: " + id);
            }
            if (news.getStatus() != NewsStatus.DRAFT) {
                throw new NewsConflictException("Only DRAFT news can be renamed in this workshop.");
            }
            news.setTitle(checkedTitle);
            // Η οντότητα (entity) είναι διαχειριζόμενη (managed). Το Hibernate ανιχνεύει την αλλαγή στο commit.
            return news;
        });
    }

    // Προαιρετική επίδειξη: η εξαίρεση (exception) ενεργοποιεί το rollback του helper.
    public boolean demonstrateRollback(Long id) {
        News before = findById(id);
        if (before == null || before.getStatus() != NewsStatus.DRAFT) {
            throw new IllegalArgumentException("Rollback demo needs an existing DRAFT news item.");
        }
        String originalTitle = before.getTitle();
        try {
            database.inTransaction(em -> {
                News news = repository.findById(em, id);
                news.setTitle("This title must be rolled back");
                em.flush(); // Ακόμη και αφού σταλεί UPDATE, η δοσοληψία μπορεί να αναιρεθεί.
                throw new IllegalStateException("DEMO_ROLLBACK");
            });
            throw new IllegalStateException("Demo transaction unexpectedly committed.");
        } catch (IllegalStateException error) {
            if (!"DEMO_ROLLBACK".equals(error.getMessage())) {
                throw error;
            }
        }
        return originalTitle.equals(findById(id).getTitle());
    }

    private static String checkTitle(String title) {
        if (title == null || title.isBlank() || title.trim().length() > 200) {
            throw new IllegalArgumentException("Title must contain 1 to 200 characters.");
        }
        return title.trim();
    }

    private static String checkContent(String content) {
        if (content == null || content.isBlank() || content.length() > 5000) {
            throw new IllegalArgumentException("Content must contain 1 to 5000 characters.");
        }
        return content.trim();
    }

    private static List<Category> checkCategories(List<Category> categories) {
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("Select at least one category.");
        }
        for (Category category : categories) {
            if (category == null) {
                throw new IllegalArgumentException("Category must not be null.");
            }
        }
        return List.copyOf(categories);
    }

}
