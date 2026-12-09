package gr.aegean.icsd.news;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class NewsController {
    private final NewsService service;

    public NewsController(NewsService service) {
        this.service = service;
    }

    @GetMapping("/news")
    public List<News> getNews(@RequestParam(required = false) String title) {
        // BEGIN TODO 1
        // TODO 1: Συμπληρώστε σύμφωνα με το TODO 1 του οδηγού.
        throw new WorkshopIncompleteException("Complete TODO 1 in NewsController.java");
        // END TODO 1
    }

    @GetMapping("/news/{id}")
    public News getPublished(@PathVariable Long id) {
        // BEGIN TODO 2
        // TODO 2: Συμπληρώστε σύμφωνα με το TODO 2 του οδηγού.
        throw new WorkshopIncompleteException("Complete TODO 2 in NewsController.java");
        // END TODO 2
    }

    // Έτοιμο παράδειγμα GET για την τοπική δοκιμή των πρόχειρων ειδήσεων.
    @GetMapping("/drafts/{id}")
    public News getDraft(@PathVariable Long id) {
        return service.getDraftById(id);
    }

    @PostMapping("/drafts")
    public ResponseEntity<News> createDraft(@Valid @RequestBody CreateDraftRequest request) {
        // BEGIN TODO 3
        // TODO 3: Συμπληρώστε σύμφωνα με το TODO 3 του οδηγού.
        throw new WorkshopIncompleteException("Complete TODO 3 in NewsController.java");
        // END TODO 3
    }

    @PatchMapping("/drafts/{id}")
    public News updateDraftTitle(@PathVariable Long id,
                                 @Valid @RequestBody TitleRequest request) {
        // BEGIN TODO 4
        // TODO 4: Συμπληρώστε σύμφωνα με το TODO 4 του οδηγού.
        throw new WorkshopIncompleteException("Complete TODO 4 in NewsController.java");
        // END TODO 4
    }
}
