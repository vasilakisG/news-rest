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
        if (title == null || title.isBlank()) {
            return service.getPublishedNews();
        }
        return service.searchPublishedByTitle(title);
        // END TODO 1
    }

    @GetMapping("/news/{id}")
    public News getPublished(@PathVariable Long id) {
        // BEGIN TODO 2
        return service.getPublishedById(id);
        // END TODO 2
    }

    @GetMapping("/drafts/{id}")
    public News getDraft(@PathVariable Long id) {
        return service.getDraftById(id);
    }

    @PostMapping("/drafts")
    public ResponseEntity<News> createDraft(
            @Valid @RequestBody CreateDraftRequest request) {
        // BEGIN TODO 3
        News news = service.createDraft(
                request.title(),
                request.content(),
                request.categories()
        );

        URI location = URI.create("/api/drafts/" + news.getId());

        return ResponseEntity.created(location).body(news);
        // END TODO 3
    }

    @PatchMapping("/drafts/{id}")
    public News updateDraftTitle(
            @PathVariable Long id,
            @Valid @RequestBody TitleRequest request) {
        // BEGIN TODO 4
        return service.updateDraftTitle(id, request.title());
        // END TODO 4
    }
}