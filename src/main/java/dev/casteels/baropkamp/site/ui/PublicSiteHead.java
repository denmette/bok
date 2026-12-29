package dev.casteels.baropkamp.site.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import dev.casteels.baropkamp.Platform;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import tools.jackson.databind.json.JsonMapper;

/**
 * UC-047 BR-007: the head of every page, which search engines and social media read before any script runs: the
 * icons on every page, and on a page of the public website its title, description, preview and linked data.
 */
@org.springframework.stereotype.Component
public class PublicSiteHead implements VaadinServiceInitListener {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static final List<Page> PAGES = List.of(
            new Page(HomeView.class, "site.name", "head.description.home"),
            new Page(HowItWorksView.class, "site.menu.how", "head.description.how"),
            new Page(ForStaffUsersView.class, "site.menu.staff", "head.description.staff"),
            new Page(FrequentlyAskedQuestionsView.class, "faq.title", "head.description.faq"),
            new Page(PrivacyView.class, "privacy.title", "head.description.privacy"));

    private final I18NProvider translations;
    private final String baseUrl;
    private final Map<String, Object> publisher = new LinkedHashMap<>();

    PublicSiteHead(I18NProvider translations, @Value("${baropkamp.base-url}") String baseUrl,
            @Value("${baropkamp.site.publisher.id}") String publisherId,
            @Value("${baropkamp.site.publisher.name}") String publisherName,
            @Value("${baropkamp.site.publisher.url}") String publisherUrl,
            @Value("${baropkamp.site.publisher.same-as}") List<String> publisherSameAs) {
        this.translations = translations;
        this.baseUrl = baseUrl.replaceFirst("/$", "");
        publisher.put("@type", "Person");
        publisher.put("@id", publisherId);
        publisher.put("name", publisherName);
        publisher.put("url", publisherUrl);
        publisher.put("sameAs", publisherSameAs);
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(
                response -> addTo(response.getDocument(), response.getVaadinRequest().getPathInfo()));
    }

    /** Adds the head of the page at the path: the icons, and the rest when it is a page of the public website. */
    public void addTo(Document document, String path) {
        Element head = document.head();
        link(head, "icon", "/favicon.svg").attr("type", "image/svg+xml");
        link(head, "icon", "/favicon-96x96.png").attr("type", "image/png").attr("sizes", "96x96");
        link(head, "shortcut icon", "/favicon.ico");
        link(head, "apple-touch-icon", "/apple-touch-icon.png").attr("sizes", "180x180");
        link(head, "manifest", "/site.webmanifest");
        meta(head, "name", "theme-color", "#fff8ee");
        String route = path == null ? "" : path.replaceFirst("^/", "");
        PAGES.stream().filter(page -> page.route().equals(route)).findFirst()
            .ifPresent(page -> describe(document, page));
    }

    private void describe(Document document, Page page) {
        Element head = document.head();
        String url = baseUrl + "/" + page.route();
        String title = text(page.titleKey());
        String description = text(page.descriptionKey());
        String image = baseUrl + "/og-image.png";
        document.title(title);
        meta(head, "name", "description", description);
        link(head, "canonical", url);
        meta(head, "property", "og:type", "website");
        meta(head, "property", "og:site_name", text("site.name"));
        meta(head, "property", "og:locale", "nl_BE");
        meta(head, "property", "og:url", url);
        meta(head, "property", "og:title", title);
        meta(head, "property", "og:description", description);
        meta(head, "property", "og:image", image);
        meta(head, "property", "og:image:width", "1200");
        meta(head, "property", "og:image:height", "630");
        meta(head, "property", "og:image:alt", text("head.image.alt"));
        meta(head, "name", "twitter:card", "summary_large_image");
        meta(head, "name", "twitter:title", title);
        meta(head, "name", "twitter:description", description);
        meta(head, "name", "twitter:image", image);
        // escaped so no text of the page can close the script element
        String json = JSON.writeValueAsString(linkedData(page, url, title, description, image)).replace("</", "<\\/");
        head.appendElement("script").attr("type", "application/ld+json").appendChild(new DataNode(json));
    }

    private Map<String, Object> linkedData(Page page, String url, String title, String description, String image) {
        String websiteId = baseUrl + "/#website";
        Map<String, Object> website = node("WebSite", websiteId);
        website.put("url", baseUrl + "/");
        website.put("name", text("site.name"));
        website.put("description", text("head.description.home"));
        website.put("inLanguage", "nl-BE");
        website.put("publisher", Map.of("@id", publisher.get("@id")));

        boolean questions = page.view() == FrequentlyAskedQuestionsView.class;
        Map<String, Object> webPage = node(questions ? "FAQPage" : "WebPage", url + "#webpage");
        webPage.put("url", url);
        webPage.put("name", title);
        webPage.put("description", description);
        webPage.put("inLanguage", "nl-BE");
        webPage.put("isPartOf", Map.of("@id", websiteId));
        webPage.put("primaryImageOfPage", Map.of("@type", "ImageObject", "url", image, "width", 1200, "height", 630));
        if (questions) {
            webPage.put("mainEntity", questions());
        }
        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("@context", "https://schema.org");
        graph.put("@graph", List.of(website, publisher, webPage));
        return graph;
    }

    private List<Map<String, Object>> questions() {
        List<Map<String, Object>> questions = new ArrayList<>();
        for (int i = 1; i <= FrequentlyAskedQuestionsView.QUESTIONS; i++) {
            Map<String, Object> question = node("Question", null);
            question.put("name", text("faq." + i + ".question"));
            question.put("acceptedAnswer", Map.of("@type", "Answer", "text", text("faq." + i + ".answer")));
            questions.add(question);
        }
        return questions;
    }

    private static Map<String, Object> node(String type, String id) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("@type", type);
        if (id != null) {
            node.put("@id", id);
        }
        return node;
    }

    private static Element link(Element head, String rel, String href) {
        return head.appendElement("link").attr("rel", rel).attr("href", href);
    }

    private static void meta(Element head, String attribute, String name, String content) {
        head.appendElement("meta").attr(attribute, name).attr("content", content);
    }

    private String text(String key) {
        return translations.getTranslation(key, Platform.LOCALE);
    }

    private record Page(Class<? extends Component> view, String titleKey, String descriptionKey) {

        String route() {
            return view.getAnnotation(Route.class).value();
        }
    }
}
